package com.sihati.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global filter for request/response logging.
 * Logs request method, path, correlation ID, response status, and duration.
 * Does NOT log any PII (tokens, passwords, emails).
 */
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final String START_TIME_ATTR = "requestStartTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String method = request.getMethod().name();
        String path = request.getPath().value();
        String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);

        // Record start time
        long startTime = System.currentTimeMillis();
        exchange.getAttributes().put(START_TIME_ATTR, startTime);

        logger.info("Request: {} {} [correlationId={}]", method, path, correlationId);

        return chain.filter(exchange)
                .doFinally(signalType -> {
                    Long start = exchange.getAttribute(START_TIME_ATTR);
                    long duration = start != null ? System.currentTimeMillis() - start : 0;
                    int statusCode = exchange.getResponse().getStatusCode() != null 
                            ? exchange.getResponse().getStatusCode().value() 
                            : 0;
                    
                    logger.info("Response: {} {} [status={}, duration={}ms, correlationId={}]",
                            method, path, statusCode, duration, correlationId);
                });
    }

    @Override
    public int getOrder() {
        // Run after correlation ID filter but before JWT filter
        return Ordered.HIGHEST_PRECEDENCE + 5;
    }
}
