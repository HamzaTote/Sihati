package com.sihati.gateway.dto;

import java.time.Instant;

/**
 * Standard error response DTO for gateway errors.
 */
public record GatewayErrorResponse(
        String code,
        String message,
        Instant timestamp,
        String path
) {
    public static GatewayErrorResponse of(String code, String message, String path) {
        return new GatewayErrorResponse(code, message, Instant.now(), path);
    }
}
