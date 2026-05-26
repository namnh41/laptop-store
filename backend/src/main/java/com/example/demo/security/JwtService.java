package com.example.demo.security;

import com.example.demo.module.user.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public String generateAccessToken(User user) {
        return buildToken(user, accessTokenExpiration, "access");
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, refreshTokenExpiration, "refresh");
    }

    private String buildToken(User user, long expiration, String type) {
        try {
            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", String.valueOf(user.getId()));
            payload.put("email", user.getEmail());
            payload.put("role", user.getRole().getName().name());
            payload.put("type", type);
            payload.put("iat", System.currentTimeMillis() / 1000);
            payload.put("exp", (System.currentTimeMillis() + expiration) / 1000);

            String headerEncoded  = base64url(MAPPER.writeValueAsBytes(header));
            String payloadEncoded = base64url(MAPPER.writeValueAsBytes(payload));
            String signingInput   = headerEncoded + "." + payloadEncoded;

            return signingInput + "." + sign(signingInput);
        } catch (Exception e) {
            throw new RuntimeException("JWT generation failed", e);
        }
    }

    public boolean isValid(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            String signingInput = parts[0] + "." + parts[1];
            if (!sign(signingInput).equals(parts[2])) return false;

            Map<?, ?> payload = MAPPER.readValue(
                    Base64.getUrlDecoder().decode(addPadding(parts[1])), Map.class);
            long exp = ((Number) payload.get("exp")).longValue();
            return exp > System.currentTimeMillis() / 1000;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAccessToken(String token) {
        return "access".equals(extractClaim(token, "type"));
    }

    public Long extractUserId(String token) {
        return Long.valueOf((String) extractClaim(token, "sub"));
    }

    public String extractEmail(String token) {
        return (String) extractClaim(token, "email");
    }

    public String extractRole(String token) {
        return (String) extractClaim(token, "role");
    }

    private Object extractClaim(String token, String claim) {
        try {
            String[] parts = token.split("\\.");
            Map<?, ?> payload = MAPPER.readValue(
                    Base64.getUrlDecoder().decode(addPadding(parts[1])), Map.class);
            return payload.get(claim);
        } catch (Exception e) {
            throw new RuntimeException("JWT parse failed", e);
        }
    }

    private String sign(String input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return base64url(mac.doFinal(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException("JWT signing failed", e);
        }
    }

    private String base64url(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private String addPadding(String base64url) {
        int pad = base64url.length() % 4;
        if (pad == 2) return base64url + "==";
        if (pad == 3) return base64url + "=";
        return base64url;
    }
}
