package com.sihati.gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Integration tests for API Gateway.
 * Tests JWT validation, routing, and correlation ID handling.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayIT {

    @LocalServerPort
    private int port;

    @Autowired
    private WebTestClient webTestClient;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Test
    void unauthenticatedRequestToAuthLoginSucceeds() {
        webTestClient
                .mutate()
                .responseTimeout(Duration.ofSeconds(10))
                .build()
                .post()
                .uri("/api/auth/login")
                .exchange()
                .expectStatus().is5xxServerError(); // 503 because auth-service is not running
        // The key point is it's NOT 401 - JWT validation was bypassed
    }

    @Test
    void unauthenticatedRequestToProtectedEndpointReturns401() {
        webTestClient
                .get()
                .uri("/api/users/profile")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.code").isEqualTo("AUTH_FAILED");
    }

    @Test
    void authenticatedRequestToProtectedEndpointRoutes() {
        String userId = UUID.randomUUID().toString();
        String token = generateValidToken(userId);

        webTestClient
                .mutate()
                .responseTimeout(Duration.ofSeconds(10))
                .build()
                .get()
                .uri("/api/users/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().is5xxServerError(); // 503 because user-service is not running
        // The key point is it's NOT 401 - JWT validation passed
    }

    @Test
    void correlationIdIsPresentInResponse() {
        webTestClient
                .get()
                .uri("/api/users/profile")
                .exchange()
                .expectHeader().exists("X-Correlation-Id");
    }

    @Test
    void providedCorrelationIdIsPreserved() {
        String correlationId = UUID.randomUUID().toString();

        webTestClient
                .get()
                .uri("/api/users/profile")
                .header("X-Correlation-Id", correlationId)
                .exchange()
                .expectHeader().valueEquals("X-Correlation-Id", correlationId);
    }

    @Test
    void expiredTokenReturns401() {
        String userId = UUID.randomUUID().toString();
        String token = generateExpiredToken(userId);

        webTestClient
                .get()
                .uri("/api/users/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.code").isEqualTo("AUTH_FAILED")
                .jsonPath("$.message").isEqualTo("Token has expired");
    }

    @Test
    void invalidTokenReturns401() {
        webTestClient
                .get()
                .uri("/api/users/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.here")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.code").isEqualTo("AUTH_FAILED");
    }

    @Test
    void rateLimitHeadersArePresent() {
        String userId = UUID.randomUUID().toString();
        String token = generateValidToken(userId);

        webTestClient
                .mutate()
                .responseTimeout(Duration.ofSeconds(10))
                .build()
                .get()
                .uri("/api/users/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectHeader().exists("X-RateLimit-Remaining")
                .expectHeader().exists("X-RateLimit-Limit");
    }

    private String generateValidToken(String userId) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId)
                .claim("email", "test@example.com")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(900)))
                .signWith(key)
                .compact();
    }

    private String generateExpiredToken(String userId) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant past = Instant.now().minusSeconds(3600);
        return Jwts.builder()
                .subject(userId)
                .claim("email", "test@example.com")
                .issuedAt(Date.from(past))
                .expiration(Date.from(past.plusSeconds(900)))
                .signWith(key)
                .compact();
    }
}
