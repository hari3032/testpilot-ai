package com.hari.testpilot.security;

import com.hari.testpilot.entity.Role;
import com.hari.testpilot.exception.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;

/** Small helper to read the authenticated user (set by JwtAuthFilter) and check roles. */
public final class AuthContext {

    private AuthContext() {}

    public static String email(HttpServletRequest request) {
        Object value = request.getAttribute("userEmail");
        return value == null ? "system" : value.toString();
    }

    public static String role(HttpServletRequest request) {
        Object value = request.getAttribute("userRole");
        return value == null ? "" : value.toString();
    }

    /** Throws 403 unless the caller has one of the allowed roles. */
    public static void requireRole(HttpServletRequest request, Role... allowed) {
        String current = role(request);
        for (Role role : allowed) {
            if (role.name().equals(current)) return;
        }
        throw new ForbiddenException(
                "Role " + (current.isBlank() ? "UNKNOWN" : current)
                        + " is not allowed to perform this action. Required: "
                        + java.util.Arrays.toString(allowed));
    }
}
