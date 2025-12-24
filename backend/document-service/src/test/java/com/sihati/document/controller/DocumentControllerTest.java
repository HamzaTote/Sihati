package com.sihati.document.controller;

import com.sihati.document.dto.DocumentDetailResponse;
import com.sihati.document.dto.DocumentListResponse;
import com.sihati.document.dto.DocumentStatusResponse;
import com.sihati.document.dto.DocumentUploadResponse;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.exception.DocumentNotFoundException;
import com.sihati.document.exception.FileSizeExceededException;
import com.sihati.document.exception.GlobalExceptionHandler;
import com.sihati.document.exception.InvalidFileTypeException;
import com.sihati.document.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DocumentService documentService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        DocumentController controller = new DocumentController(documentService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should return 201 when document uploaded successfully")
    void shouldReturn201WhenDocumentUploaded() throws Exception {
        UUID documentId = UUID.randomUUID();
        DocumentUploadResponse response = new DocumentUploadResponse(
                documentId,
                "test.pdf",
                DocumentStatus.UPLOADED,
                Instant.now()
        );

        when(documentService.uploadDocument(any(UUID.class), any())).thenReturn(response);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(documentId.toString()))
                .andExpect(jsonPath("$.data.filename").value("test.pdf"))
                .andExpect(jsonPath("$.data.status").value("UPLOADED"));
    }

    @Test
    @DisplayName("Should return 400 for invalid file type")
    void shouldReturn400ForInvalidFileType() throws Exception {
        when(documentService.uploadDocument(any(UUID.class), any()))
                .thenThrow(new InvalidFileTypeException("Unsupported file type"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Unsupported file type"));
    }

    @Test
    @DisplayName("Should return 413 for oversized file")
    void shouldReturn413ForOversizedFile() throws Exception {
        when(documentService.uploadDocument(any(UUID.class), any()))
                .thenThrow(new FileSizeExceededException("File size exceeds maximum allowed size of 10 MB"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should require X-User-Id header")
    void shouldRequireUserIdHeader() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        // Missing required header results in 400 Bad Request
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should return document by ID")
    void shouldReturnDocumentById() throws Exception {
        UUID documentId = UUID.randomUUID();
        Instant now = Instant.now();
        DocumentDetailResponse response = new DocumentDetailResponse(
                documentId,
                "test.pdf",
                "application/pdf",
                1024L,
                DocumentStatus.COMPLETED,
                now,
                now,
                "Extracted OCR text",
                null
        );

        when(documentService.getDocumentById(eq(userId), eq(documentId))).thenReturn(response);

        mockMvc.perform(get("/api/documents/{id}", documentId)
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(documentId.toString()))
                .andExpect(jsonPath("$.data.filename").value("test.pdf"))
                .andExpect(jsonPath("$.data.ocrText").value("Extracted OCR text"));
    }

    @Test
    @DisplayName("Should return 404 when document not found")
    void shouldReturn404WhenDocumentNotFound() throws Exception {
        UUID documentId = UUID.randomUUID();

        when(documentService.getDocumentById(eq(userId), eq(documentId)))
                .thenThrow(new DocumentNotFoundException("Document not found: " + documentId));

        mockMvc.perform(get("/api/documents/{id}", documentId)
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Should return paginated document list")
    void shouldReturnPaginatedDocumentList() throws Exception {
        UUID docId1 = UUID.randomUUID();
        UUID docId2 = UUID.randomUUID();
        Instant now = Instant.now();

        List<DocumentListResponse> docs = List.of(
                new DocumentListResponse(docId1, "doc1.pdf", "application/pdf", 1024L, DocumentStatus.COMPLETED, now),
                new DocumentListResponse(docId2, "doc2.pdf", "application/pdf", 2048L, DocumentStatus.PROCESSING, now)
        );

        when(documentService.getDocumentsByUserId(eq(userId), any()))
                .thenReturn(new PageImpl<>(docs, PageRequest.of(0, 10), 2));

        mockMvc.perform(get("/api/documents")
                        .header("X-User-Id", userId.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    @DisplayName("Should return document status")
    void shouldReturnDocumentStatus() throws Exception {
        UUID documentId = UUID.randomUUID();
        DocumentStatusResponse response = new DocumentStatusResponse(documentId, DocumentStatus.PROCESSING);

        when(documentService.getDocumentStatus(eq(userId), eq(documentId))).thenReturn(response);

        mockMvc.perform(get("/api/documents/{id}/status", documentId)
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(documentId.toString()))
                .andExpect(jsonPath("$.data.status").value("PROCESSING"));
    }
}
