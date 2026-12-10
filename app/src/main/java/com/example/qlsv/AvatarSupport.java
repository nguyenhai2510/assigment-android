package com.example.qlsv;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.example.qlsv.api.ApiClient;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Locale;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

/** Displays API image paths and prepares a bounded JPEG/PNG picker result for multipart upload. */
public final class AvatarSupport {
    private AvatarSupport() { }

    public static void show(ImageView view, String path) {
        String url = resolveAvatarUrl(path);
        if (url == null) {
            Glide.with(view).clear(view);
            view.setImageResource(R.drawable.ic_person_placeholder);
            return;
        }
        Glide.with(view).load(url)
                .placeholder(R.drawable.ic_person_placeholder)
                .error(R.drawable.ic_person_placeholder)
                .into(view);
    }

    public static String resolveAvatarUrl(String path) {
        if (path == null) return null;
        String trimmed = path.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return ApiClient.BASE_URL + trimmed.replaceFirst("^/+", "");
    }

    static String normalizeMime(String mime) {
        if (mime == null) return null;
        String lower = mime.trim().toLowerCase(Locale.ROOT);
        if ("image/jpg".equals(lower)) return "image/jpeg";
        if ("image/jpeg".equals(lower) || "image/png".equals(lower)) return lower;
        return null;
    }

    public static MultipartBody.Part part(Context context, Uri uri) throws Exception {
        String mime = normalizeMime(context.getContentResolver().getType(uri));
        byte[] data;
        try (InputStream input = context.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) throw new IllegalArgumentException("Không đọc được ảnh.");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > 5 * 1024 * 1024) {
                    throw new IllegalArgumentException("Ảnh phải nhỏ hơn 5 MB.");
                }
                output.write(buffer, 0, count);
            }
            data = output.toByteArray();
        }
        if (data.length == 0) throw new IllegalArgumentException("Ảnh rỗng.");
        if (mime == null) {
            mime = detectMime(data);
        }
        if (mime == null) {
            throw new IllegalArgumentException("Chỉ chọn ảnh JPEG hoặc PNG.");
        }
        String extension = "image/png".equals(mime) ? "png" : "jpg";
        RequestBody body = RequestBody.create(MediaType.get(mime), data);
        return MultipartBody.Part.createFormData("file", "avatar." + extension, body);
    }

    static String detectMime(byte[] data) {
        if (data == null || data.length < 8) return null;
        // PNG header: 89 50 4E 47 0D 0A 1A 0A
        if (data[0] == (byte) 0x89 && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47
                && data[4] == 0x0D && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A) {
            return "image/png";
        }
        // JPEG header: FF D8 FF
        if (data[0] == (byte) 0xFF && data[1] == (byte) 0xD8 && data[2] == (byte) 0xFF) {
            return "image/jpeg";
        }
        return null;
    }
}
