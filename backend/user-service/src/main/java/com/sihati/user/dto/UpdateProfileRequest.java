package com.sihati.user.dto;

import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO for updating health profile. All fields are optional.
 */
public record UpdateProfileRequest(
        LocalDate dateOfBirth,
        
        @Pattern(regexp = "^(male|female|other)?$", message = "Sex must be male, female, or other")
        String sex,
        
        List<String> knownConditions,
        
        List<String> currentMedications
) {
}
