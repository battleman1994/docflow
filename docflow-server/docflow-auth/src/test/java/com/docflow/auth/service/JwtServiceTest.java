package com.docflow.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        String secret = "test-secret-key-that-is-at-least-256-bits-long-for-hs256-algorithm-requirement";
        jwtService = new JwtService(secret, 60000, 120000);
    }

    @Test
    void generateAndValidateAccessToken() {
        String token = jwtService.generateAccessToken(1L, "13800138000");
        var claims = jwtService.validateAccessToken(token);
        assertThat(claims.get("userId")).isEqualTo(1L);
        assertThat(claims.get("phone")).isEqualTo("13800138000");
    }

    @Test
    void generateAndExtractRefreshToken() {
        String token = jwtService.generateRefreshToken(1L);
        Long userId = jwtService.extractUserIdFromRefreshToken(token);
        assertThat(userId).isEqualTo(1L);
    }
}
