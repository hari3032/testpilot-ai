package com.hari.testpilot.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hari.testpilot.entity.Role;
import com.hari.testpilot.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

/**
 * Hand-rolled JSON Web Token (JWT) support using JDK crypto - HMAC-SHA256 (HS256).
 * Implemented manually (instead of a library) to show core/advanced Java:
 * Base64URL encoding, Mac signing and constant-time signature comparison.
 *
 * Claims: sub = email, name, role, iat (issued at), exp (expiry, default 24h).
 * Secret comes from the JWT_SECRET environment variable; the default in
 * application.properties is a clearly labelled DEV-ONLY value.
 */
@Component
public class JwtUtil {

    private final byte[] secret;
    private final long expirationMs;
    private final ObjectMapper mapper = new ObjectMapper();

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration-ms:86400000}") long expirationMs) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMs = expirationMs;
    }

    public record Claims(String email, String name, Role role, long issuedAt, long expiresAt) {}

    public String generateToken(User user) {
        long nowSeconds = Instant.now().getEpochSecond();
        long expSeconds = nowSeconds + expirationMs / 1000;
        try {
            ObjectNode header = mapper.createObjectNode();
            header.put("alg", "HS256");
            header.put("typ", "JWT");

            ObjectNode payload = mapper.createObjectNode();
            payload.put("sub", user.getEmail());
            payload.put("name", user.getName());
            payload.put("role", user.getRole().name());
            payload.put("iat", nowSeconds);
            payload.put("exp", expSeconds);

            String headerPart = base64Url(mapper.writeValueAsBytes(header));
            String payloadPart = base64Url(mapper.writeValueAsBytes(payload));
            String signingInput = headerPart + "." + payloadPart;
            return signingInput + "." + base64Url(sign(signingInput));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not generate token", ex);
        }
    }

    /** Returns the claims if the signature is valid and the token has not expired, else null. */
    public Claims validateAndParse(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;

            byte[] expectedSignature = sign(parts[0] + "." + parts[1]);
            byte[] actualSignature = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSignature, actualSignature)) return null;

            JsonNode payload = mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            long exp = payload.path("exp").asLong(0);
            if (exp < Instant.now().getEpochSecond()) return null; // expired

            return new Claims(
                    payload.path("sub").asText(),
                    payload.path("name").asText(),
                    Role.valueOf(payload.path("role").asText()),
                    payload.path("iat").asLong(),
                    exp);
        } catch (Exception ex) {
            return null;
        }
    }

    private byte[] sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
