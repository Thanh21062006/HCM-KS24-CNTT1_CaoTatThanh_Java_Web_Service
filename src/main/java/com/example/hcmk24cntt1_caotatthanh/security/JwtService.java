package com.example.hcmk24cntt1_caotatthanh.security;

import com.example.hcmk24cntt1_caotatthanh.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessTokenSeconds;
    private final long refreshTokenSeconds;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-seconds:1800}") long accessTokenSeconds,
            @Value("${app.jwt.refresh-token-seconds:604800}") long refreshTokenSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenSeconds = accessTokenSeconds;
        this.refreshTokenSeconds = refreshTokenSeconds;
    }

    public String generateAccessToken(User user) {
        return generate(user, accessTokenSeconds, Map.of("role", user.getRole().name(), "type", "ACCESS"));
    }

    public String generateRefreshToken(User user) {
        return generate(user, refreshTokenSeconds, Map.of("role", user.getRole().name(), "type", "REFRESH"));
    }

    public String extractUsername(String token) {
        return claims(token).getSubject();
    }

    public Instant extractExpiration(String token) {
        return claims(token).getExpiration().toInstant();
    }

    public boolean isAccessToken(String token) {
        return "ACCESS".equals(claims(token).get("type", String.class));
    }

    public long getAccessTokenSeconds() {
        return accessTokenSeconds;
    }

    private String generate(User user, long ttlSeconds, Map<String, Object> claims) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key)
                .compact();
    }

    private Claims claims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
