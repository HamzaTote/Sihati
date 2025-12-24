package com.sihati.document.service;

import com.sihati.document.dto.DocumentDetailResponse;
import com.sihati.document.dto.DocumentListResponse;
import com.sihati.document.dto.DocumentStatusResponse;
import com.sihati.document.dto.DocumentUploadResponse;
import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.entity.OcrResult;
import com.sihati.document.exception.DocumentNotFoundException;
import com.sihati.document.publisher.DocumentEventPublisher;
import com.sihati.document.repository.AiAnalysisRepository;
import com.sihati.document.repository.DocumentRepository;
import com.sihati.document.repository.OcrResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private OcrResultRepository ocrResultRepository;

    @Mock
    private AiAnalysisRepository aiAnalysisRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private FileValidationService fileValidationService;

    @Mock
    private DocumentEventPublisher documentEventPublisher;

    private DocumentService documentService;

    private UUID userId;
    private MockMultipartFile validFile;

    @BeforeEach
    void setUp() {
        documentService = new DocumentService(documentRepository, ocrResultRepository, aiAnalysisRepository, storageService, fileValidationService, documentEventPublisher);
        userId = UUID.randomUUID();
        validFile = new MockMultipartFile(
                "file",
                "test-document.pdf",
                "application/pdf",
                "test content".getBytes()
        );
    }

    @Test
    @DisplayName("Should upload document successfully")
    void shouldUploadDocumentSuccessfully() {
        String expectedStoragePath = userId + "/doc-id/test-document.pdf";
        
        doNothing().when(fileValidationService).validate(any());
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn(expectedStoragePath);
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> {
            Document doc = invocation.getArgument(0);
            doc.setCreatedAt(java.time.Instant.now());
            return doc;
        });

        DocumentUploadResponse response = documentService.uploadDocument(userId, validFile);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("test-document.pdf", response.getFilename());
        assertEquals(DocumentStatus.UPLOADED, response.getStatus());
        assertNotNull(response.getCreatedAt());

        verify(fileValidationService).validate(validFile);
        verify(storageService).uploadFile(eq(userId), any(UUID.class), eq("test-document.pdf"), any(), eq("application/pdf"));
        verify(documentRepository).save(any(Document.class));
    }

    @Test
    @DisplayName("Should create document with correct status")
    void shouldCreateDocumentWithUploadedStatus() {
        doNothing().when(fileValidationService).validate(any());
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn("storage/path");
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> {
            Document doc = invocation.getArgument(0);
            doc.setCreatedAt(java.time.Instant.now());
            return doc;
        });

        documentService.uploadDocument(userId, validFile);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());

        Document savedDocument = documentCaptor.getValue();
        assertEquals(DocumentStatus.UPLOADED, savedDocument.getStatus());
        assertEquals(userId, savedDocument.getUserId());
        assertEquals("test-document.pdf", savedDocument.getFilename());
        assertEquals("application/pdf", savedDocument.getContentType());
    }

    @Test
    @DisplayName("Should store correct file size")
    void shouldStoreCorrectFileSize() {
        doNothing().when(fileValidationService).validate(any());
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn("storage/path");
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> {
            Document doc = invocation.getArgument(0);
            doc.setCreatedAt(java.time.Instant.now());
            return doc;
        });

        documentService.uploadDocument(userId, validFile);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());

        Document savedDocument = documentCaptor.getValue();
        assertEquals(validFile.getSize(), savedDocument.getFileSize());
    }

    @Test
    @DisplayName("Should generate storage path correctly")
    void shouldGenerateStoragePathCorrectly() {
        doNothing().when(fileValidationService).validate(any());
        when(storageService.uploadFile(any(), any(), anyString(), any(), anyString()))
                .thenReturn("user-id/doc-id/test-document.pdf");
        when(documentRepository.save(any(Document.class))).thenAnswer(invocation -> {
            Document doc = invocation.getArgument(0);
            doc.setCreatedAt(java.time.Instant.now());
            return doc;
        });

        documentService.uploadDocument(userId, validFile);

        verify(storageService).uploadFile(
                eq(userId),
                any(UUID.class),
                eq("test-document.pdf"),
                any(byte[].class),
                eq("application/pdf")
        );
    }

    @Test
    @DisplayName("Should get document by ID with OCR text")
    void shouldGetDocumentByIdWithOcrText() {
        UUID documentId = UUID.randomUUID();
        Instant now = Instant.now();

        Document document = new Document();
        document.setId(documentId);
        document.setUserId(userId);
        document.setFilename("test.pdf");
        document.setContentType("application/pdf");
        document.setFileSize(1024L);
        document.setStatus(DocumentStatus.COMPLETED);
        document.setCreatedAt(now);
        document.setUpdatedAt(now);

        OcrResult ocrResult = new OcrResult();
        ocrResult.setDocumentId(documentId);
        ocrResult.setExtractedText("Extracted text");

        when(documentRepository.findByIdAndUserId(documentId, userId)).thenReturn(Optional.of(document));
        when(ocrResultRepository.findByDocumentId(documentId)).thenReturn(Optional.of(ocrResult));
        when(aiAnalysisRepository.findByDocumentId(documentId)).thenReturn(Optional.empty());

        DocumentDetailResponse response = documentService.getDocumentById(userId, documentId);

        assertNotNull(response);
        assertEquals(documentId, response.id());
        assertEquals("test.pdf", response.filename());
        assertEquals("Extracted text", response.ocrText());
    }

    @Test
    @DisplayName("Should throw exception when document not found")
    void shouldThrowExceptionWhenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();

        when(documentRepository.findByIdAndUserId(documentId, userId)).thenReturn(Optional.empty());

        assertThrows(DocumentNotFoundException.class, () -> 
            documentService.getDocumentById(userId, documentId)
        );
    }

    @Test
    @DisplayName("Should get paginated documents by user ID")
    void shouldGetPaginatedDocumentsByUserId() {
        UUID docId1 = UUID.randomUUID();
        UUID docId2 = UUID.randomUUID();
        Instant now = Instant.now();

        Document doc1 = new Document();
        doc1.setId(docId1);
        doc1.setFilename("doc1.pdf");
        doc1.setContentType("application/pdf");
        doc1.setFileSize(1024L);
        doc1.setStatus(DocumentStatus.COMPLETED);
        doc1.setCreatedAt(now);

        Document doc2 = new Document();
        doc2.setId(docId2);
        doc2.setFilename("doc2.pdf");
        doc2.setContentType("application/pdf");
        doc2.setFileSize(2048L);
        doc2.setStatus(DocumentStatus.PROCESSING);
        doc2.setCreatedAt(now);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Document> documentPage = new PageImpl<>(List.of(doc1, doc2), pageable, 2);

        when(documentRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)).thenReturn(documentPage);

        Page<DocumentListResponse> response = documentService.getDocumentsByUserId(userId, pageable);

        assertNotNull(response);
        assertEquals(2, response.getTotalElements());
        assertEquals(2, response.getContent().size());
        assertEquals("doc1.pdf", response.getContent().get(0).filename());
    }

    @Test
    @DisplayName("Should get document status")
    void shouldGetDocumentStatus() {
        UUID documentId = UUID.randomUUID();

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.PROCESSING);

        when(documentRepository.findByIdAndUserId(documentId, userId)).thenReturn(Optional.of(document));

        DocumentStatusResponse response = documentService.getDocumentStatus(userId, documentId);

        assertNotNull(response);
        assertEquals(documentId, response.id());
        assertEquals(DocumentStatus.PROCESSING, response.status());
    }

    @Test
    @DisplayName("Should throw exception when getting status for non-existent document")
    void shouldThrowExceptionWhenGettingStatusForNonExistentDocument() {
        UUID documentId = UUID.randomUUID();

        when(documentRepository.findByIdAndUserId(documentId, userId)).thenReturn(Optional.empty());

        assertThrows(DocumentNotFoundException.class, () -> 
            documentService.getDocumentStatus(userId, documentId)
        );
    }
}
