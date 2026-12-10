package com.example.qlsv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.qlsv.api.ApiClient;
import org.junit.Test;

public class AvatarSupportTest {
    @Test
    public void resolvesRelativeAndAbsoluteAvatarUrls() {
        assertNull(AvatarSupport.resolveAvatarUrl(null));
        assertNull(AvatarSupport.resolveAvatarUrl("   "));
        assertEquals(ApiClient.BASE_URL + "uploads/sv1.jpg",
                AvatarSupport.resolveAvatarUrl("/uploads/sv1.jpg"));
        assertEquals(ApiClient.BASE_URL + "uploads/sv1.jpg",
                AvatarSupport.resolveAvatarUrl("uploads/sv1.jpg"));
        assertEquals("https://cdn.example.com/a.png",
                AvatarSupport.resolveAvatarUrl("https://cdn.example.com/a.png"));
    }

    @Test
    public void normalizesAndDetectsSupportedImageTypes() {
        assertEquals("image/jpeg", AvatarSupport.normalizeMime("IMAGE/JPG"));
        assertEquals("image/jpeg", AvatarSupport.normalizeMime("image/jpeg"));
        assertEquals("image/png", AvatarSupport.normalizeMime("image/png"));
        assertNull(AvatarSupport.normalizeMime("image/webp"));

        assertEquals("image/png", AvatarSupport.detectMime(new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        }));
        assertEquals("image/jpeg", AvatarSupport.detectMime(new byte[] {
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0
        }));
        assertNull(AvatarSupport.detectMime(new byte[] {1, 2, 3, 4, 5, 6, 7, 8}));
    }
}
