package com.sihati.user.repository;

import com.sihati.user.entity.HealthProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for HealthProfile entity operations.
 */
@Repository
public interface HealthProfileRepository extends JpaRepository<HealthProfile, UUID> {

    /**
     * Find a health profile by user ID.
     *
     * @param userId the user's ID
     * @return the health profile if found
     */
    Optional<HealthProfile> findByUserId(UUID userId);

    /**
     * Check if a health profile exists for a user.
     *
     * @param userId the user's ID
     * @return true if profile exists
     */
    boolean existsByUserId(UUID userId);
}
