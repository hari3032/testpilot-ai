package com.hari.testpilot.controller;

import com.hari.testpilot.dto.AuthDto;
import com.hari.testpilot.security.AuthContext;
import com.hari.testpilot.security.JwtUtil;
import com.hari.testpilot.exception.UnauthorizedException;
import com.hari.testpilot.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoints. /api/auth/** is public (see JwtAuthFilter);
 * /api/auth/me validates the Bearer token itself.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService service, JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDto.AuthResponse> register(
            @Valid @RequestBody AuthDto.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @PostMapping("/login")
    public AuthDto.AuthResponse login(@Valid @RequestBody AuthDto.LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    public AuthDto.UserDto me(HttpServletRequest request) {
        // Filter skips /api/auth/**, so validate the token here.
        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer "))
                ? header.substring(7).trim() : null;
        JwtUtil.Claims claims = jwtUtil.validateAndParse(token);
        if (claims == null) {
            throw new UnauthorizedException("Missing, invalid or expired token");
        }
        request.setAttribute("userEmail", claims.email());
        request.setAttribute("userRole", claims.role().name());
        return service.me(AuthContext.email(request));
    }
}
