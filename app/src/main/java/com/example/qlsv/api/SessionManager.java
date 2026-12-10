package com.example.qlsv.api;

/** In-memory JWT holder. Never persists or logs the token. */
public final class SessionManager {
    private String token;
    private AuthClaims claims;

    public synchronized String getToken() {
        return token;
    }

    public synchronized void setToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token must not be blank");
        }
        this.token = token;
        this.claims = null;
    }

    public synchronized AuthClaims getClaims() {
        return claims;
    }

    public synchronized void setClaims(AuthClaims claims) {
        if (token == null || claims == null) {
            throw new IllegalStateException("An authenticated token and role are required");
        }
        this.claims = claims;
    }

    public synchronized void clear() {
        token = null;
        claims = null;
    }

    /** Prevent an old 401 response from clearing a newer login session. */
    public synchronized void clearIfCurrent(String expectedToken) {
        if (token != null && token.equals(expectedToken)) {
            token = null;
            claims = null;
        }
    }
}
