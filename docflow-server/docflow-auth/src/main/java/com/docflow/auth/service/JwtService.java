package com.docflow.auth.service;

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
    private final long accessExpiration;
    private final long refreshExpiration;

    public JwtService(
            @Value("${docflow.jwt.secret}") String secret,
            @Value("${docflow.jwt.access-expiration-ms}") long accessExpiration,
            @Value("${docflow.jwt.refresh-expiration-ms}") long refreshExpiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateAccessToken(Long userId, String phone) {
        return Jwts.builder()
                .claims(Map.of("userId", userId, "phone", phone))
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusMillis(accessExpiration)))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(Long userId) {
        return Jwts.builder()
                .claims(Map.of("userId", userId, "type", "refresh", "nonce", java.util.UUID.randomUUID().toString()))
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusMillis(refreshExpiration)))
                .signWith(key)
                .compact();
    }

    public Map<String, Object> validateAccessToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Map.of("userId", claims.get("userId", Long.class),
                      "phone", claims.get("phone", String.class));
    }

    public Long extractUserIdFromRefreshToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (!"refresh".equals(claims.get("type", String.class))) {
            throw new IllegalArgumentException("Not a refresh token");
        }
        return claims.get("userId", Long.class);
    }
}
