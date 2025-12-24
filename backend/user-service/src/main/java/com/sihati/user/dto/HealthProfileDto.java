package com.sihati.user.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for health profile data returned to clients.
 */
public record HealthProfileDto(
        LocalDate dateOfBirth,
        String sex,
        List<String> knownConditions,
        List<String> currentMedications
) {
    public static HealthProfileDto empty() {
        return new HealthProfileDto(null, null, List.of(), List.of());
    }
}
