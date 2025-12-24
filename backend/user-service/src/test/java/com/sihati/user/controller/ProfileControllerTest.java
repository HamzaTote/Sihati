package com.sihati.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sihati.user.dto.HealthProfileDto;
import com.sihati.user.dto.UpdateProfileRequest;
import com.sihati.user.service.HealthProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HealthProfileService healthProfileService;

    @Test
    void getProfile_returnsProfile() throws Exception {
        UUID userId = UUID.randomUUID();
        HealthProfileDto profile = new HealthProfileDto(
                LocalDate.of(1990, 5, 15),
                "male",
                List.of("Diabetes"),
                List.of("Metformin")
        );

        when(healthProfileService.getProfile(userId)).thenReturn(profile);

        mockMvc.perform(get("/api/users/profile")
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.dateOfBirth").value("1990-05-15"))
                .andExpect(jsonPath("$.data.sex").value("male"))
                .andExpect(jsonPath("$.data.knownConditions[0]").value("Diabetes"))
                .andExpect(jsonPath("$.data.currentMedications[0]").value("Metformin"));
    }

    @Test
    void getProfile_emptyProfile_returnsEmptyData() throws Exception {
        UUID userId = UUID.randomUUID();
        HealthProfileDto emptyProfile = HealthProfileDto.empty();

        when(healthProfileService.getProfile(userId)).thenReturn(emptyProfile);

        mockMvc.perform(get("/api/users/profile")
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.dateOfBirth").doesNotExist())
                .andExpect(jsonPath("$.data.sex").doesNotExist())
                .andExpect(jsonPath("$.data.knownConditions").isEmpty())
                .andExpect(jsonPath("$.data.currentMedications").isEmpty());
    }

    @Test
    void getProfile_missingHeader_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_validRequest_returnsUpdatedProfile() throws Exception {
        UUID userId = UUID.randomUUID();
        UpdateProfileRequest request = new UpdateProfileRequest(
                LocalDate.of(1985, 3, 20),
                "female",
                List.of("Asthma"),
                List.of("Albuterol")
        );
        HealthProfileDto updatedProfile = new HealthProfileDto(
                LocalDate.of(1985, 3, 20),
                "female",
                List.of("Asthma"),
                List.of("Albuterol")
        );

        when(healthProfileService.updateProfile(eq(userId), any(UpdateProfileRequest.class)))
                .thenReturn(updatedProfile);

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Profile updated successfully"))
                .andExpect(jsonPath("$.data.sex").value("female"));
    }

    @Test
    void updateProfile_invalidSex_returnsBadRequest() throws Exception {
        UUID userId = UUID.randomUUID();
        String invalidRequest = """
                {
                    "sex": "invalid_value"
                }
                """;

        mockMvc.perform(put("/api/users/profile")
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
}
