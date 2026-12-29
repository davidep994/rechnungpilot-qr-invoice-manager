package com.davidepinna.rechnungpilot.auth;

import org.springframework.security.oauth2.jwt.Jwt;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long companyId(Jwt jwt) {
        return jwt.getClaim("companyId");
    }

    public static Long userId(Jwt jwt) {
        return jwt.getClaim("userId");
    }

    public static String role(Jwt jwt) {
        return jwt.getClaimAsString("role");
    }
}