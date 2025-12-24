package com.sihati.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.time.Instant;

/**
 * Global filter for JWT authentication.
 * Validates JWT tokens on all requests except /api/auth/** endpoints.
 * Extracts user ID from token and forwards as X-User-Id header.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTH_PATH_PREFIX = "/api/auth";
    private static final String USER_ID_HEADER = "X-User-Id";

    private final SecretKey secretKey;

    public JwtAuthenticationFilter(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // Skip JWT validation for CORS preflight requests
        if (request.getMethod() == HttpMethod.OPTIONS) {
            logger.debug("Skipping JWT validation for CORS preflight request: {}", path);
            return chain.filter(exchange);
        }

        // Skip JWT validation for auth endpoints
        if (path.startsWith(AUTH_PATH_PREFIX)) {
            logger.debug("Skipping JWT validation for auth endpoint: {}", path);
            return chain.filter(exchange);
        }

        // Get Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            logger.debug("Missing or invalid Authorization header for path: {}", path);
            return onUnauthorized(exchange, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            // Validate and parse JWT
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userId = claims.getSubject();

            if (userId == null || userId.isEmpty()) {
                logger.debug("JWT token missing subject claim");
                return onUnauthorized(exchange, "Invalid token: missing user ID");
            }

            // Add user ID header to downstream request
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header(USER_ID_HEADER, userId)
                    .build();

            logger.debug("JWT validated successfully for user: {}", userId);
            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (ExpiredJwtException e) {
            logger.debug("JWT token is expired");
            return onUnauthorized(exchange, "Token has expired");
        } catch (MalformedJwtException e) {
            logger.debug("Invalid JWT token format");
            return onUnauthorized(exchange, "Invalid token format");
        } catch (UnsupportedJwtException e) {
            logger.debug("Unsupported JWT token");
            return onUnauthorized(exchange, "Unsupported token");
        } catch (SignatureException e) {
            logger.debug("Invalid JWT signature");
            return onUnauthorized(exchange, "Invalid token signature");
        } catch (IllegalArgumentException e) {
            logger.debug("JWT claims string is empty");
            return onUnauthorized(exchange, "Invalid token");
        }
    }

    private Mono<Void> onUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String errorBody = String.format(
                "{\"code\":\"AUTH_FAILED\",\"message\":\"%s\",\"timestamp\":\"%s\",\"path\":\"%s\"}",
                message,
                Instant.now().toString(),
                exchange.getRequest().getPath().value()
        );

        return response.writeWith(Mono.just(response.bufferFactory().wrap(errorBody.getBytes())));
    }

    @Override
    public int getOrder() {
        // Run early but after correlation ID filter
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
