package com.sihati.document;

import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.repository.DocumentRepository;
import com.sihati.document.service.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class DocumentUploadIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("sihati_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("init-test-db.sql");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentRepository documentRepository;

    @MockBean
    private StorageService storageService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        documentRepository.deleteAll();
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should upload document and persist to database")
    void shouldUploadDocumentAndPersist() throws Exception {
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn("storage/path/test.pdf");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test-document.pdf",
                "application/pdf",
                "PDF content here".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.filename").value("test-document.pdf"))
                .andExpect(jsonPath("$.data.status").value("UPLOADED"));

        List<Document> documents = documentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        assertEquals(1, documents.size());

        Document savedDocument = documents.get(0);
        assertEquals("test-document.pdf", savedDocument.getFilename());
        assertEquals("application/pdf", savedDocument.getContentType());
        assertEquals(DocumentStatus.UPLOADED, savedDocument.getStatus());
        assertEquals(userId, savedDocument.getUserId());
        assertNotNull(savedDocument.getStoragePath());
    }

    @Test
    @DisplayName("Should reject invalid file type")
    void shouldRejectInvalidFileType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "text content".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        List<Document> documents = documentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        assertTrue(documents.isEmpty());
    }

    @Test
    @DisplayName("Should reject oversized file")
    void shouldRejectOversizedFile() throws Exception {
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.pdf",
                "application/pdf",
                largeContent
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.success").value(false));

        List<Document> documents = documentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        assertTrue(documents.isEmpty());
    }

    @Test
    @DisplayName("Should accept JPEG image")
    void shouldAcceptJpegImage() throws Exception {
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn("storage/path/image.jpg");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "medical-scan.jpg",
                "image/jpeg",
                "JPEG content".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.filename").value("medical-scan.jpg"));
    }

    @Test
    @DisplayName("Should accept PNG image")
    void shouldAcceptPngImage() throws Exception {
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn("storage/path/image.png");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lab-result.png",
                "image/png",
                "PNG content".getBytes()
        );

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(file)
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.filename").value("lab-result.png"));
    }
}
