package com.sihati.user.service;

import com.sihati.user.dto.HealthProfileDto;
import com.sihati.user.dto.UpdateProfileRequest;
import com.sihati.user.entity.HealthProfile;
import com.sihati.user.repository.HealthProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing health profiles.
 */
@Service
public class HealthProfileService {

    private static final Logger logger = LoggerFactory.getLogger(HealthProfileService.class);

    private final HealthProfileRepository healthProfileRepository;

    public HealthProfileService(HealthProfileRepository healthProfileRepository) {
        this.healthProfileRepository = healthProfileRepository;
    }

    /**
     * Get the health profile for a user. Creates an empty profile if none exists.
     *
     * @param userId the user's ID
     * @return the health profile DTO
     */
    @Transactional(readOnly = true)
    public HealthProfileDto getProfile(UUID userId) {
        logger.debug("Getting profile for user: {}", userId);
        
        return healthProfileRepository.findByUserId(userId)
                .map(this::toDto)
                .orElse(HealthProfileDto.empty());
    }

    /**
     * Update the health profile for a user. Creates a new profile if none exists.
     *
     * @param userId the user's ID
     * @param request the update request
     * @return the updated health profile DTO
     */
    @Transactional
    public HealthProfileDto updateProfile(UUID userId, UpdateProfileRequest request) {
        logger.debug("Updating profile for user: {}", userId);
        
        HealthProfile profile = healthProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    logger.debug("Creating new profile for user: {}", userId);
                    return new HealthProfile(userId);
                });

        // Update fields if provided
        if (request.dateOfBirth() != null) {
            profile.setDateOfBirth(request.dateOfBirth());
        }
        if (request.sex() != null) {
            profile.setSex(request.sex());
        }
        if (request.knownConditions() != null) {
            profile.setKnownConditions(listToString(request.knownConditions()));
        }
        if (request.currentMedications() != null) {
            profile.setCurrentMedications(listToString(request.currentMedications()));
        }

        HealthProfile saved = healthProfileRepository.save(profile);
        logger.info("Profile updated for user: {}", userId);
        
        return toDto(saved);
    }

    /**
     * Convert entity to DTO.
     */
    private HealthProfileDto toDto(HealthProfile entity) {
        return new HealthProfileDto(
                entity.getDateOfBirth(),
                entity.getSex(),
                stringToList(entity.getKnownConditions()),
                stringToList(entity.getCurrentMedications())
        );
    }

    /**
     * Convert comma-separated string to list.
     */
    private List<String> stringToList(String value) {
        if (value == null || value.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /**
     * Convert list to comma-separated string.
     */
    private String listToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(",", list);
    }
}
