package com.example.qlsv.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.Test;

public class AuthClaimsTest {
    @Test
    public void readsServerRoleClaimForEachRole() {
        assertEquals(AuthClaims.Role.ADMIN, AuthClaims.fromJwt(jwt("admin", 4102444800L)).role);
        assertEquals(AuthClaims.Role.MANAGER, AuthClaims.fromJwt(jwt("manager", 4102444800L)).role);
        assertEquals(AuthClaims.Role.USER, AuthClaims.fromJwt(jwt("user", 4102444800L)).role);
    }

    @Test
    public void rejectsExpiredAndUnknownRoles() {
        assertNull(AuthClaims.fromJwt(jwt("manager", 1)));
        assertNull(AuthClaims.fromJwt(jwt("superuser", 4102444800L)));
        assertNull(AuthClaims.fromJwt("not-a-jwt"));
    }

    private static String jwt(String role, long expiration) {
        String json = "{\"http://schemas.microsoft.com/ws/2008/06/identity/claims/role\":\""
                + role + "\",\"exp\":" + expiration + "}";
        return "header." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8)) + ".signature";
    }
}
