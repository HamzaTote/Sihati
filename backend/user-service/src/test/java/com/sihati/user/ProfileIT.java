package com.sihati.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sihati.user.dto.UpdateProfileRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for profile endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfileIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullProfileFlow_getUpdateGet() throws Exception {
        UUID userId = UUID.randomUUID();

        // Step 1: GET profile - should return empty profile
        mockMvc.perform(get("/api/users/profile")
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.knownConditions").isEmpty());

        // Step 2: PUT profile - update with data
        UpdateProfileRequest updateRequest = new UpdateProfileRequest(
                LocalDate.of(1990, 5, 15),
                "male",
                List.of("Diabetes", "Hypertension"),
                List.of("Metformin", "Lisinopril")
        );

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.dateOfBirth").value("1990-05-15"))
                .andExpect(jsonPath("$.data.sex").value("male"))
                .andExpect(jsonPath("$.data.knownConditions[0]").value("Diabetes"))
                .andExpect(jsonPath("$.data.knownConditions[1]").value("Hypertension"))
                .andExpect(jsonPath("$.data.currentMedications[0]").value("Metformin"));

        // Step 3: GET profile - should return updated data
        mockMvc.perform(get("/api/users/profile")
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.dateOfBirth").value("1990-05-15"))
                .andExpect(jsonPath("$.data.sex").value("male"))
                .andExpect(jsonPath("$.data.knownConditions").isArray())
                .andExpect(jsonPath("$.data.currentMedications").isArray());
    }

    @Test
    void partialUpdate_preservesExistingData() throws Exception {
        UUID userId = UUID.randomUUID();

        // First update with full data
        UpdateProfileRequest fullRequest = new UpdateProfileRequest(
                LocalDate.of(1990, 5, 15),
                "male",
                List.of("Diabetes"),
                List.of("Metformin")
        );

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fullRequest)))
                .andExpect(status().isOk());

        // Partial update - only change sex
        UpdateProfileRequest partialRequest = new UpdateProfileRequest(
                null,
                "other",
                null,
                null
        );

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(partialRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.dateOfBirth").value("1990-05-15")) // preserved
                .andExpect(jsonPath("$.data.sex").value("other")) // updated
                .andExpect(jsonPath("$.data.knownConditions[0]").value("Diabetes")); // preserved
    }

    @Test
    void differentUsers_haveSeparateProfiles() throws Exception {
        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();

        // Update user1's profile
        UpdateProfileRequest user1Request = new UpdateProfileRequest(
                LocalDate.of(1990, 1, 1),
                "male",
                List.of("Condition1"),
                List.of()
        );

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", user1.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user1Request)))
                .andExpect(status().isOk());

        // Update user2's profile
        UpdateProfileRequest user2Request = new UpdateProfileRequest(
                LocalDate.of(2000, 12, 31),
                "female",
                List.of("Condition2"),
                List.of()
        );

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", user2.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user2Request)))
                .andExpect(status().isOk());

        // Verify user1's profile is unchanged
        mockMvc.perform(get("/api/users/profile")
                        .header("X-User-Id", user1.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sex").value("male"))
                .andExpect(jsonPath("$.data.knownConditions[0]").value("Condition1"));

        // Verify user2's profile
        mockMvc.perform(get("/api/users/profile")
                        .header("X-User-Id", user2.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sex").value("female"))
                .andExpect(jsonPath("$.data.knownConditions[0]").value("Condition2"));
    }
}
