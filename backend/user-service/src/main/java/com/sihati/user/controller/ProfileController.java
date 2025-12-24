package com.sihati.user.controller;

import com.sihati.common.dto.ApiResponse;
import com.sihati.user.dto.HealthProfileDto;
import com.sihati.user.dto.UpdateProfileRequest;
import com.sihati.user.service.HealthProfileService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for health profile operations.
 */
@RestController
@RequestMapping("/api/users")
public class ProfileController {

    private static final Logger logger = LoggerFactory.getLogger(ProfileController.class);

    private final HealthProfileService healthProfileService;

    public ProfileController(HealthProfileService healthProfileService) {
        this.healthProfileService = healthProfileService;
    }

    /**
     * Get the current user's health profile.
     *
     * @param userId the user ID from gateway header
     * @return the health profile
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<HealthProfileDto>> getProfile(
            @RequestHeader("X-User-Id") UUID userId) {
        logger.debug("GET /profile for user: {}", userId);
        
        HealthProfileDto profile = healthProfileService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * Update the current user's health profile.
     *
     * @param userId the user ID from gateway header
     * @param request the update request
     * @return the updated health profile
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<HealthProfileDto>> updateProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody UpdateProfileRequest request) {
        logger.debug("PUT /profile for user: {}", userId);
        
        HealthProfileDto profile = healthProfileService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", profile));
    }
}
