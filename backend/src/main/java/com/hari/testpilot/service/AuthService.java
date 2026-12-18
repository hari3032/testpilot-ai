package com.hari.testpilot.service;

import com.hari.testpilot.dto.AuthDto;
import com.hari.testpilot.entity.Role;
import com.hari.testpilot.entity.User;
import com.hari.testpilot.exception.ConflictException;
import com.hari.testpilot.exception.UnauthorizedException;
import com.hari.testpilot.repository.UserRepository;
import com.hari.testpilot.security.JwtUtil;
import com.hari.testpilot.security.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class AuthService {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository users, PasswordHasher passwordHasher, JwtUtil jwtUtil) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.jwtUtil = jwtUtil;
    }

    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with email " + email + " already exists");
        }
        Role role = parseRole(request.role());
        User user = new User(request.name().trim(), email,
                passwordHasher.hash(request.password()), role);
        users.save(user);
        return new AuthDto.AuthResponse(jwtUtil.generateToken(user), AuthDto.UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        User user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordHasher.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        return new AuthDto.AuthResponse(jwtUtil.generateToken(user), AuthDto.UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthDto.UserDto me(String email) {
        User user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("User not found for this token"));
        return AuthDto.UserDto.from(user);
    }

    private Role parseRole(String role) {
        if (role == null || role.isBlank()) return Role.TESTER;
        try {
            return Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid role '" + role + "'. Allowed: ADMIN, QA_LEAD, TESTER, DEVELOPER");
        }
    }
}
