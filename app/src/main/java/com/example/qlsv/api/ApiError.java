package com.example.qlsv.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import okhttp3.ResponseBody;

/** A safe, user-facing interpretation of HTTP and network failures. */
public final class ApiError {
    public enum Kind { NETWORK, BAD_REQUEST, UNAUTHORIZED, FORBIDDEN, NOT_FOUND, SERVER, UNKNOWN }

    public final Kind kind;
    public final int httpStatus;
    public final String message;

    private ApiError(Kind kind, int httpStatus, String message) {
        this.kind = kind;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public static ApiError fromHttp(int status, ResponseBody body) {
        switch (status) {
            case 400:
                return new ApiError(Kind.BAD_REQUEST, status,
                        readErrorMessage(body, "Dữ liệu không hợp lệ."));
            case 401:
                return new ApiError(Kind.UNAUTHORIZED, status,
                        "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
            case 403:
                return new ApiError(Kind.FORBIDDEN, status,
                        "Bạn không có quyền thực hiện thao tác này.");
            case 404:
                return new ApiError(Kind.NOT_FOUND, status,
                        readErrorMessage(body, "Không tìm thấy dữ liệu."));
            case 409:
                return new ApiError(Kind.BAD_REQUEST, status,
                        readErrorMessage(body, "Dữ liệu đã tồn tại hoặc đang được sử dụng."));
            default:
                if (status >= 500) {
                    return new ApiError(Kind.SERVER, status, "Máy chủ đang gặp lỗi. Vui lòng thử lại.");
                }
                return new ApiError(Kind.UNKNOWN, status, "Thao tác không thành công.");
        }
    }

    public static ApiError fromFailure(Throwable failure) {
        if (failure instanceof IOException) {
            return new ApiError(Kind.NETWORK, 0, "Không thể kết nối máy chủ. Kiểm tra mạng và thử lại.");
        }
        return new ApiError(Kind.UNKNOWN, 0, "Có lỗi xảy ra. Vui lòng thử lại.");
    }

    public static ApiError invalidResponse() {
        return new ApiError(Kind.UNKNOWN, 0, "Phản hồi máy chủ không hợp lệ.");
    }

    private static String readErrorMessage(ResponseBody body, String fallback) {
        if (body == null) return fallback;
        try {
            String raw = body.string();
            if (raw == null || raw.trim().isEmpty()) return fallback;
            JsonElement parsed = JsonParser.parseString(raw);
            if (parsed.isJsonPrimitive()) {
                String msg = parsed.getAsString().trim();
                return msg.isEmpty() ? fallback : msg;
            }
            if (!parsed.isJsonObject()) return fallback;
            JsonObject json = parsed.getAsJsonObject();
            String direct = firstString(json, "error", "message");
            if (direct != null) return direct;
            if (json.has("errors") && json.get("errors").isJsonObject()) {
                List<String> details = new ArrayList<>();
                for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("errors").entrySet()) {
                    JsonElement value = entry.getValue();
                    if (value.isJsonArray()) {
                        JsonArray array = value.getAsJsonArray();
                        for (JsonElement item : array) {
                            if (item.isJsonPrimitive()) {
                                String text = item.getAsString().trim();
                                if (!text.isEmpty()) details.add(text);
                            }
                        }
                    } else if (value.isJsonPrimitive()) {
                        String text = value.getAsString().trim();
                        if (!text.isEmpty()) details.add(text);
                    }
                }
                if (!details.isEmpty()) return String.join("\n", details);
            }
            String title = firstString(json, "title");
            return title != null ? title : fallback;
        } catch (RuntimeException | IOException ignored) {
            return fallback;
        }
    }

    private static String firstString(JsonObject json, String... keys) {
        for (String key : keys) {
            JsonElement value = json.get(key);
            if (value != null && value.isJsonPrimitive()) {
                String text = value.getAsString().trim();
                if (!text.isEmpty()) return text;
            }
        }
        return null;
    }
}
