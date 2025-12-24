package com.sihati.user.service;

import com.sihati.user.dto.HealthProfileDto;
import com.sihati.user.dto.UpdateProfileRequest;
import com.sihati.user.entity.HealthProfile;
import com.sihati.user.repository.HealthProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HealthProfileServiceTest {

    @Mock
    private HealthProfileRepository healthProfileRepository;

    @InjectMocks
    private HealthProfileService healthProfileService;

    private UUID userId;
    private HealthProfile existingProfile;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        existingProfile = new HealthProfile(userId);
        existingProfile.setId(UUID.randomUUID());
        existingProfile.setDateOfBirth(LocalDate.of(1990, 5, 15));
        existingProfile.setSex("male");
        existingProfile.setKnownConditions("Diabetes,Hypertension");
        existingProfile.setCurrentMedications("Metformin,Lisinopril");
    }

    @Test
    void getProfile_existingProfile_returnsProfile() {
        when(healthProfileRepository.findByUserId(userId))
                .thenReturn(Optional.of(existingProfile));

        HealthProfileDto result = healthProfileService.getProfile(userId);

        assertNotNull(result);
        assertEquals(LocalDate.of(1990, 5, 15), result.dateOfBirth());
        assertEquals("male", result.sex());
        assertEquals(List.of("Diabetes", "Hypertension"), result.knownConditions());
        assertEquals(List.of("Metformin", "Lisinopril"), result.currentMedications());
    }

    @Test
    void getProfile_noProfile_returnsEmptyProfile() {
        when(healthProfileRepository.findByUserId(userId))
                .thenReturn(Optional.empty());

        HealthProfileDto result = healthProfileService.getProfile(userId);

        assertNotNull(result);
        assertNull(result.dateOfBirth());
        assertNull(result.sex());
        assertTrue(result.knownConditions().isEmpty());
        assertTrue(result.currentMedications().isEmpty());
    }

    @Test
    void updateProfile_allFields_updatesProfile() {
        when(healthProfileRepository.findByUserId(userId))
                .thenReturn(Optional.of(existingProfile));
        when(healthProfileRepository.save(any(HealthProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest(
                LocalDate.of(1985, 3, 20),
                "female",
                List.of("Asthma"),
                List.of("Albuterol")
        );

        HealthProfileDto result = healthProfileService.updateProfile(userId, request);

        assertNotNull(result);
        assertEquals(LocalDate.of(1985, 3, 20), result.dateOfBirth());
        assertEquals("female", result.sex());
        assertEquals(List.of("Asthma"), result.knownConditions());
        assertEquals(List.of("Albuterol"), result.currentMedications());
        verify(healthProfileRepository).save(any(HealthProfile.class));
    }

    @Test
    void updateProfile_partialFields_updatesOnlyProvidedFields() {
        when(healthProfileRepository.findByUserId(userId))
                .thenReturn(Optional.of(existingProfile));
        when(healthProfileRepository.save(any(HealthProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Only update sex, leave other fields null
        UpdateProfileRequest request = new UpdateProfileRequest(
                null,
                "other",
                null,
                null
        );

        HealthProfileDto result = healthProfileService.updateProfile(userId, request);

        assertNotNull(result);
        // Original date of birth should be preserved
        assertEquals(LocalDate.of(1990, 5, 15), result.dateOfBirth());
        // Sex should be updated
        assertEquals("other", result.sex());
        // Original conditions should be preserved
        assertEquals(List.of("Diabetes", "Hypertension"), result.knownConditions());
        assertEquals(List.of("Metformin", "Lisinopril"), result.currentMedications());
    }

    @Test
    void updateProfile_newUser_createsProfile() {
        when(healthProfileRepository.findByUserId(userId))
                .thenReturn(Optional.empty());
        when(healthProfileRepository.save(any(HealthProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest(
                LocalDate.of(2000, 1, 1),
                "male",
                List.of("None"),
                List.of()
        );

        HealthProfileDto result = healthProfileService.updateProfile(userId, request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2000, 1, 1), result.dateOfBirth());
        assertEquals("male", result.sex());
        verify(healthProfileRepository).save(any(HealthProfile.class));
    }

    @Test
    void updateProfile_emptyLists_clearsArrayFields() {
        when(healthProfileRepository.findByUserId(userId))
                .thenReturn(Optional.of(existingProfile));
        when(healthProfileRepository.save(any(HealthProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest(
                null,
                null,
                List.of(),
                List.of()
        );

        HealthProfileDto result = healthProfileService.updateProfile(userId, request);

        assertTrue(result.knownConditions().isEmpty());
        assertTrue(result.currentMedications().isEmpty());
    }
}
