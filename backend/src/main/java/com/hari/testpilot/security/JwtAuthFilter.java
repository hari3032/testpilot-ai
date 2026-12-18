package com.hari.testpilot.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Protects every /api/** endpoint except /api/auth/** (register/login).
 * Expects header: Authorization: Bearer &lt;token&gt;
 * On success the caller's identity is stored as request attributes
 * "userEmail" and "userRole" for controllers/services to use.
 * Missing/invalid/expired token -> 401 JSON.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Auth endpoints are public; CORS pre-flight (OPTIONS) carries no token.
        return !path.startsWith("/api/")
                || path.startsWith("/api/auth/")
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer "))
                ? header.substring(7).trim() : null;
        JwtUtil.Claims claims = jwtUtil.validateAndParse(token);

        if (claims == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\","
                    + "\"message\":\"Missing, invalid or expired token. Please log in again.\"}");
            return;
        }
        request.setAttribute("userEmail", claims.email());
        request.setAttribute("userRole", claims.role().name());
        request.setAttribute("userName", claims.name());
        filterChain.doFilter(request, response);
    }
}
