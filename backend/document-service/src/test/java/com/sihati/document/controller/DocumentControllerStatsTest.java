package com.sihati.document.controller;

import com.sihati.document.dto.DocumentStatsResponse;
import com.sihati.document.service.DocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
class DocumentControllerStatsTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentService documentService;

    @Test
    void getDocumentStats_shouldReturnStats() throws Exception {
        UUID userId = UUID.randomUUID();
        DocumentStatsResponse stats = new DocumentStatsResponse(
            10L,
            3L,
            Map.of("COMPLETED", 5L, "PROCESSING", 2L, "FAILED", 1L, "UPLOADED", 2L)
        );

        when(documentService.getDocumentStats(userId)).thenReturn(stats);

        mockMvc.perform(get("/api/documents/stats")
                .header("X-User-Id", userId.toString())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.totalDocuments").value(10))
            .andExpect(jsonPath("$.data.documentsThisMonth").value(3));
    }

    @Test
    void getDocumentStats_shouldRequireUserId() throws Exception {
        mockMvc.perform(get("/api/documents/stats")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
    }
}
