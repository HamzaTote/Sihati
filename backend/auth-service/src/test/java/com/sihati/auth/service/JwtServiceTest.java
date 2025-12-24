package com.sihati.auth.service;

import com.sihati.auth.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JwtService.
 */
class JwtServiceTest {

    private JwtService jwtService;
    private User testUser;

    // Test secret must be at least 32 characters for HS256
    private static final String TEST_SECRET = "test-secret-key-minimum-32-characters-long";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET);
        
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
    }

    @Test
    @DisplayName("generateAccessToken should create valid JWT")
    void generateAccessToken_shouldCreateValidJwt() {
        String token = jwtService.generateAccessToken(testUser);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts
    }

    @Test
    @DisplayName("validateToken should return true for valid token")
    void validateToken_shouldReturnTrueForValidToken() {
        String token = jwtService.generateAccessToken(testUser);

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    @DisplayName("validateToken should return false for invalid token")
    void validateToken_shouldReturnFalseForInvalidToken() {
        assertFalse(jwtService.validateToken("invalid.token.here"));
    }

    @Test
    @DisplayName("validateToken should return false for tampered token")
    void validateToken_shouldReturnFalseForTamperedToken() {
        String token = jwtService.generateAccessToken(testUser);
        String tamperedToken = token.substring(0, token.length() - 5) + "xxxxx";

        assertFalse(jwtService.validateToken(tamperedToken));
    }

    @Test
    @DisplayName("extractUserId should return correct user ID")
    void extractUserId_shouldReturnCorrectUserId() {
        String token = jwtService.generateAccessToken(testUser);

        UUID extractedId = jwtService.extractUserId(token);

        assertEquals(testUser.getId(), extractedId);
    }

    @Test
    @DisplayName("extractEmail should return correct email")
    void extractEmail_shouldReturnCorrectEmail() {
        String token = jwtService.generateAccessToken(testUser);

        String extractedEmail = jwtService.extractEmail(token);

        assertEquals(testUser.getEmail(), extractedEmail);
    }

    @Test
    @DisplayName("generateRefreshToken should create unique tokens")
    void generateRefreshToken_shouldCreateUniqueTokens() {
        String token1 = jwtService.generateRefreshToken();
        String token2 = jwtService.generateRefreshToken();

        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("generateRefreshToken should create non-empty token")
    void generateRefreshToken_shouldCreateNonEmptyToken() {
        String token = jwtService.generateRefreshToken();

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.length() > 20); // Base64 encoded 32 bytes
    }

    @Test
    @DisplayName("hashRefreshToken should create consistent hash")
    void hashRefreshToken_shouldCreateConsistentHash() {
        String token = "test-refresh-token";

        String hash1 = jwtService.hashRefreshToken(token);
        String hash2 = jwtService.hashRefreshToken(token);

        assertEquals(hash1, hash2);
    }

    @Test
    @DisplayName("hashRefreshToken should create different hashes for different tokens")
    void hashRefreshToken_shouldCreateDifferentHashesForDifferentTokens() {
        String hash1 = jwtService.hashRefreshToken("token1");
        String hash2 = jwtService.hashRefreshToken("token2");

        assertNotEquals(hash1, hash2);
    }

    @Test
    @DisplayName("getAccessTokenExpirySeconds should return 15 minutes")
    void getAccessTokenExpirySeconds_shouldReturn15Minutes() {
        assertEquals(15 * 60, jwtService.getAccessTokenExpirySeconds());
    }

    @Test
    @DisplayName("getRefreshTokenExpirySeconds should return 7 days")
    void getRefreshTokenExpirySeconds_shouldReturn7Days() {
        assertEquals(7 * 24 * 60 * 60, jwtService.getRefreshTokenExpirySeconds());
    }

    @Test
    @DisplayName("getRefreshTokenExpiry should return future instant")
    void getRefreshTokenExpiry_shouldReturnFutureInstant() {
        var expiry = jwtService.getRefreshTokenExpiry();

        assertNotNull(expiry);
        assertTrue(expiry.isAfter(java.time.Instant.now()));
    }
}
