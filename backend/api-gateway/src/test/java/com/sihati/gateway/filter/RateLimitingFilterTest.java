package com.sihati.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RateLimitingFilterTest {

    private RateLimitingFilter filter;
    private GatewayFilterChain chain;

    @BeforeEach
    void setUp() {
        filter = new RateLimitingFilter();
        chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());
    }

    @Test
    void requestsUnderLimitPassThrough() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/users/profile")
                .header("X-User-Id", "user-123")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain).filter(any());
        assertNotEquals(HttpStatus.TOO_MANY_REQUESTS, exchange.getResponse().getStatusCode());
        assertNotNull(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining"));
    }

    @Test
    void requestsOverLimitReturn429() {
        String userId = "rate-limit-test-user-" + System.currentTimeMillis();
        
        // Make 100 requests (the limit)
        for (int i = 0; i < 100; i++) {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/users/profile")
                    .header("X-User-Id", userId)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);
            filter.filter(exchange, chain).block();
        }

        // The 101st request should be rate limited
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/users/profile")
                .header("X-User-Id", userId)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        filter.filter(exchange, chain).block();

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, exchange.getResponse().getStatusCode());
        assertEquals("0", exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining"));
        assertNotNull(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Reset"));
    }

    @Test
    void rateLimitHeadersArePresent() {
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/users/profile")
                .header("X-User-Id", "header-test-user")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        assertNotNull(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining"));
        assertNotNull(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Limit"));
    }

    @Test
    void differentUsersHaveSeparateLimits() {
        String user1 = "user-separate-1-" + System.currentTimeMillis();
        String user2 = "user-separate-2-" + System.currentTimeMillis();

        // Exhaust user1's limit
        for (int i = 0; i < 100; i++) {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/users/profile")
                    .header("X-User-Id", user1)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);
            filter.filter(exchange, chain).block();
        }

        // User2 should still be able to make requests
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/users/profile")
                .header("X-User-Id", user2)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        
        filter.filter(exchange, chain).block();

        assertNotEquals(HttpStatus.TOO_MANY_REQUESTS, exchange.getResponse().getStatusCode());
    }

    @Test
    void unauthenticatedRequestsUsesIpForRateLimit() {
        // Request without X-User-Id header should use IP
        MockServerHttpRequest request = MockServerHttpRequest
                .get("/api/auth/login")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, chain).block();

        verify(chain).filter(any());
        assertNotNull(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining"));
    }
}
