package com.sihati.document.controller;

import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.entity.OcrResult;
import com.sihati.document.repository.DocumentRepository;
import com.sihati.document.repository.OcrResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DocumentControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private OcrResultRepository ocrResultRepository;

    private UUID userId;
    private UUID otherUserId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should return document by ID")
    void shouldReturnDocumentById() throws Exception {
        Document document = createDocument(userId, "test.pdf", DocumentStatus.COMPLETED);
        document = documentRepository.save(document);

        OcrResult ocrResult = new OcrResult();
        ocrResult.setDocumentId(document.getId());
        ocrResult.setExtractedText("Extracted OCR text");
        ocrResultRepository.save(ocrResult);

        mockMvc.perform(get("/api/documents/{id}", document.getId())
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(document.getId().toString()))
                .andExpect(jsonPath("$.data.filename").value("test.pdf"))
                .andExpect(jsonPath("$.data.ocrText").value("Extracted OCR text"));
    }

    @Test
    @DisplayName("Should return 404 when document not found")
    void shouldReturn404WhenDocumentNotFound() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/api/documents/{id}", nonExistentId)
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should not allow access to other user's document")
    void shouldNotAllowAccessToOtherUsersDocument() throws Exception {
        Document document = createDocument(otherUserId, "other-user-doc.pdf", DocumentStatus.COMPLETED);
        document = documentRepository.save(document);

        mockMvc.perform(get("/api/documents/{id}", document.getId())
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return paginated document list")
    void shouldReturnPaginatedDocumentList() throws Exception {
        documentRepository.save(createDocument(userId, "doc1.pdf", DocumentStatus.COMPLETED));
        documentRepository.save(createDocument(userId, "doc2.pdf", DocumentStatus.PROCESSING));
        documentRepository.save(createDocument(userId, "doc3.pdf", DocumentStatus.UPLOADED));

        mockMvc.perform(get("/api/documents")
                        .header("X-User-Id", userId.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content.length()").value(3))
                .andExpect(jsonPath("$.data.totalElements").value(3));
    }

    @Test
    @DisplayName("Should return only current user's documents")
    void shouldReturnOnlyCurrentUsersDocuments() throws Exception {
        documentRepository.save(createDocument(userId, "my-doc.pdf", DocumentStatus.COMPLETED));
        documentRepository.save(createDocument(otherUserId, "other-doc.pdf", DocumentStatus.COMPLETED));

        mockMvc.perform(get("/api/documents")
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].filename").value("my-doc.pdf"));
    }

    @Test
    @DisplayName("Should respect pagination parameters")
    void shouldRespectPaginationParameters() throws Exception {
        for (int i = 1; i <= 15; i++) {
            documentRepository.save(createDocument(userId, "doc" + i + ".pdf", DocumentStatus.COMPLETED));
        }

        mockMvc.perform(get("/api/documents")
                        .header("X-User-Id", userId.toString())
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(5))
                .andExpect(jsonPath("$.data.totalElements").value(15))
                .andExpect(jsonPath("$.data.totalPages").value(3));
    }

    @Test
    @DisplayName("Should return document status")
    void shouldReturnDocumentStatus() throws Exception {
        Document document = createDocument(userId, "processing.pdf", DocumentStatus.PROCESSING);
        document = documentRepository.save(document);

        mockMvc.perform(get("/api/documents/{id}/status", document.getId())
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(document.getId().toString()))
                .andExpect(jsonPath("$.data.status").value("PROCESSING"));
    }

    @Test
    @DisplayName("Should return 404 for status of non-existent document")
    void shouldReturn404ForStatusOfNonExistentDocument() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/api/documents/{id}/status", nonExistentId)
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isNotFound());
    }

    private Document createDocument(UUID userId, String filename, DocumentStatus status) {
        Document document = new Document();
        document.setId(UUID.randomUUID());
        document.setUserId(userId);
        document.setFilename(filename);
        document.setStoragePath("storage/" + filename);
        document.setContentType("application/pdf");
        document.setFileSize(1024L);
        document.setStatus(status);
        return document;
    }
}
