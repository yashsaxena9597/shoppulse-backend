package com.shoppulse.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(
                "test-secret-key-that-is-at-least-256-bits-long-for-hmac-sha-algorithm",
                86400000,
                604800000);
    }

    @Test
    void shouldGenerateAndValidateToken() {
        String token = tokenProvider.generateToken("user-123", "test@example.com");

        assertThat(token).isNotBlank();
        assertThat(tokenProvider.validateToken(token)).isTrue();
    }

    @Test
    void shouldExtractUserIdFromToken() {
        String token = tokenProvider.generateToken("user-123", "test@example.com");

        String userId = tokenProvider.getUserIdFromToken(token);

        assertThat(userId).isEqualTo("user-123");
    }

    @Test
    void shouldRejectInvalidToken() {
        assertThat(tokenProvider.validateToken("invalid-token")).isFalse();
    }

    @Test
    void shouldRejectEmptyToken() {
        assertThat(tokenProvider.validateToken("")).isFalse();
    }

    @Test
    void shouldGenerateRefreshToken() {
        String refreshToken = tokenProvider.generateRefreshToken("user-123", "test@example.com");

        assertThat(refreshToken).isNotBlank();
        assertThat(tokenProvider.validateToken(refreshToken)).isTrue();
        assertThat(tokenProvider.getUserIdFromToken(refreshToken)).isEqualTo("user-123");
    }

    @Test
    void shouldGenerateDifferentAccessAndRefreshTokens() {
        String accessToken = tokenProvider.generateToken("user-123", "test@example.com");
        String refreshToken = tokenProvider.generateRefreshToken("user-123", "test@example.com");

        assertThat(accessToken).isNotEqualTo(refreshToken);
    }
}
