package com.sihati.gateway.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Global filter for rate limiting.
 * Implements token bucket algorithm with 100 requests per minute per user.
 * Uses user ID from X-User-Id header or client IP for unauthenticated requests.
 */
@Component
public class RateLimitingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingFilter.class);
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final int REQUESTS_PER_MINUTE = 100;
    private static final Duration REFILL_DURATION = Duration.ofMinutes(1);

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Get rate limit key: user ID or client IP
        String rateLimitKey = getRateLimitKey(request);
        
        Bucket bucket = buckets.computeIfAbsent(rateLimitKey, this::createBucket);
        
        if (bucket.tryConsume(1)) {
            // Add rate limit headers
            long remainingTokens = bucket.getAvailableTokens();
            ServerHttpResponse response = exchange.getResponse();
            response.getHeaders().add("X-RateLimit-Remaining", String.valueOf(remainingTokens));
            response.getHeaders().add("X-RateLimit-Limit", String.valueOf(REQUESTS_PER_MINUTE));
            
            return chain.filter(exchange);
        } else {
            logger.warn("Rate limit exceeded for key: {}", rateLimitKey);
            return onRateLimitExceeded(exchange);
        }
    }

    private String getRateLimitKey(ServerHttpRequest request) {
        // Try to get user ID from header (set by JWT filter)
        String userId = request.getHeaders().getFirst(USER_ID_HEADER);
        if (userId != null && !userId.isEmpty()) {
            return "user:" + userId;
        }
        
        // Fall back to client IP for unauthenticated requests
        String clientIp = getClientIp(request);
        return "ip:" + clientIp;
    }

    private String getClientIp(ServerHttpRequest request) {
        // Check X-Forwarded-For header first (for proxied requests)
        String forwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isEmpty()) {
            // Take the first IP in the chain
            return forwardedFor.split(",")[0].trim();
        }
        
        // Fall back to remote address
        if (request.getRemoteAddress() != null) {
            return request.getRemoteAddress().getAddress().getHostAddress();
        }
        
        return "unknown";
    }

    private Bucket createBucket(String key) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(REQUESTS_PER_MINUTE)
                .refillGreedy(REQUESTS_PER_MINUTE, REFILL_DURATION)
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private Mono<Void> onRateLimitExceeded(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().add("X-RateLimit-Remaining", "0");
        response.getHeaders().add("X-RateLimit-Limit", String.valueOf(REQUESTS_PER_MINUTE));
        response.getHeaders().add("X-RateLimit-Reset", String.valueOf(
                Instant.now().plus(REFILL_DURATION).getEpochSecond()));

        String errorBody = String.format(
                "{\"code\":\"RATE_LIMITED\",\"message\":\"Too many requests. Please try again later.\",\"timestamp\":\"%s\",\"path\":\"%s\"}",
                Instant.now().toString(),
                exchange.getRequest().getPath().value()
        );

        return response.writeWith(Mono.just(response.bufferFactory().wrap(errorBody.getBytes())));
    }

    @Override
    public int getOrder() {
        // Run after JWT filter to have access to user ID
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}
