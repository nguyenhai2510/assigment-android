package com.example.qlsv.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Reads display claims from a server-issued JWT; the server remains the permission authority. */
public final class AuthClaims {
    private static final String ROLE_CLAIM =
            "http://schemas.microsoft.com/ws/2008/06/identity/claims/role";

    public enum Role { ADMIN, MANAGER, USER }

    public final Role role;
    public final String fullName;
    public final String avatar;

    private AuthClaims(Role role, String fullName, String avatar) {
        this.role = role;
        this.fullName = fullName;
        this.avatar = avatar;
    }

    public static AuthClaims fromJwt(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) return null;
            String json = new String(Base64.getUrlDecoder().decode(parts[1]),
                    StandardCharsets.UTF_8);
            JsonObject claims = JsonParser.parseString(json).getAsJsonObject();
            String rawRole = string(claims, ROLE_CLAIM);
            if (rawRole == null) rawRole = string(claims, "role");
            if (rawRole == null) return null;
            Role role = Role.valueOf(rawRole.toUpperCase(java.util.Locale.ROOT));
            if (claims.has("exp") && !claims.get("exp").isJsonNull()
                    && claims.get("exp").getAsLong() <= System.currentTimeMillis() / 1000L) {
                return null;
            }
            return new AuthClaims(role, string(claims, "FullName"),
                    string(claims, "Avatar"));
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull()
                ? object.get(key).getAsString() : null;
    }
}
