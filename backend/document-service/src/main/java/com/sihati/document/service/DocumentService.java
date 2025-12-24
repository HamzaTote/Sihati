package com.sihati.document.service;

import com.sihati.document.dto.AiAnalysisDto;
import com.sihati.document.dto.DocumentDetailResponse;
import com.sihati.document.dto.DocumentListResponse;
import com.sihati.document.dto.DocumentStatsResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final OcrResultRepository ocrResultRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final StorageService storageService;
    private final FileValidationService fileValidationService;
    private final DocumentEventPublisher documentEventPublisher;

    public DocumentService(DocumentRepository documentRepository,
                           OcrResultRepository ocrResultRepository,
                           AiAnalysisRepository aiAnalysisRepository,
                           StorageService storageService,
                           FileValidationService fileValidationService,
                           DocumentEventPublisher documentEventPublisher) {
        this.documentRepository = documentRepository;
        this.ocrResultRepository = ocrResultRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.storageService = storageService;
        this.fileValidationService = fileValidationService;
        this.documentEventPublisher = documentEventPublisher;
    }

    @Transactional
    public DocumentUploadResponse uploadDocument(UUID userId, MultipartFile file) {
        logger.debug("Processing document upload for user: {}", userId);

        fileValidationService.validate(file);

        UUID documentId = UUID.randomUUID();
        String filename = file.getOriginalFilename();
        String contentType = file.getContentType();
        long fileSize = file.getSize();

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            logger.error("Failed to read file content", e);
            throw new RuntimeException("Failed to read file content", e);
        }

        String storagePath = storageService.uploadFile(userId, documentId, filename, content, contentType);

        Document document = new Document();
        document.setId(documentId);
        document.setUserId(userId);
        document.setFilename(filename);
        document.setStoragePath(storagePath);
        document.setContentType(contentType);
        document.setFileSize(fileSize);
        document.setStatus(DocumentStatus.UPLOADED);

        Document savedDocument = documentRepository.save(document);
        logger.info("Document uploaded successfully: {}", savedDocument.getId());

        documentEventPublisher.publishDocumentUploaded(
                savedDocument.getId(),
                savedDocument.getUserId(),
                savedDocument.getStoragePath(),
                savedDocument.getContentType()
        );

        return new DocumentUploadResponse(
                savedDocument.getId(),
                savedDocument.getFilename(),
                savedDocument.getStatus(),
                savedDocument.getCreatedAt()
        );
    }

    public DocumentDetailResponse getDocumentById(UUID userId, UUID documentId) {
        logger.debug("Fetching document {} for user {}", documentId, userId);

        Document document = documentRepository.findByIdAndUserId(documentId, userId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        String ocrText = ocrResultRepository.findByDocumentId(documentId)
                .map(OcrResult::getExtractedText)
                .orElse(null);

        AiAnalysisDto analysisDto = aiAnalysisRepository.findByDocumentId(documentId)
                .map(AiAnalysisDto::from)
                .orElse(null);

        return new DocumentDetailResponse(
                document.getId(),
                document.getFilename(),
                document.getContentType(),
                document.getFileSize(),
                document.getStatus(),
                document.getCreatedAt(),
                document.getUpdatedAt(),
                ocrText,
                analysisDto
        );
    }

    public Page<DocumentListResponse> getDocumentsByUserId(UUID userId, Pageable pageable) {
        logger.debug("Fetching documents for user {} with pageable {}", userId, pageable);

        return documentRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(doc -> new DocumentListResponse(
                        doc.getId(),
                        doc.getFilename(),
                        doc.getContentType(),
                        doc.getFileSize(),
                        doc.getStatus(),
                        doc.getCreatedAt()
                ));
    }

    public DocumentStatusResponse getDocumentStatus(UUID userId, UUID documentId) {
        logger.debug("Fetching status for document {} for user {}", documentId, userId);

        Document document = documentRepository.findByIdAndUserId(documentId, userId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        return new DocumentStatusResponse(document.getId(), document.getStatus());
    }

    public DocumentStatsResponse getDocumentStats(UUID userId) {
        logger.debug("Fetching document stats for user {}", userId);

        long totalDocuments = documentRepository.countByUserId(userId);

        ZonedDateTime startOfMonth = ZonedDateTime.now(ZoneId.systemDefault())
                .withDayOfMonth(1)
                .withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        Instant startOfMonthInstant = startOfMonth.toInstant();
        long documentsThisMonth = documentRepository.countByUserIdAndCreatedAtAfter(userId, startOfMonthInstant);

        Map<String, Long> documentsByStatus = new HashMap<>();
        for (DocumentStatus status : DocumentStatus.values()) {
            long count = documentRepository.countByUserIdAndStatus(userId, status);
            documentsByStatus.put(status.name(), count);
        }

        return new DocumentStatsResponse(totalDocuments, documentsThisMonth, documentsByStatus);
    }

    public Page<DocumentListResponse> getDocumentsFiltered(UUID userId, String status, 
            LocalDate startDate, LocalDate endDate, String search, Pageable pageable) {
        logger.debug("Fetching filtered documents for user {} (status={}, search={})", userId, status, search);

        DocumentStatus statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = DocumentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid status filter: {}", status);
            }
        }

        Instant startInstant = startDate != null ? startDate.atStartOfDay(ZoneId.systemDefault()).toInstant() : null;
        Instant endInstant = endDate != null ? endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant() : null;

        return documentRepository.findByUserIdFiltered(userId, statusEnum, startInstant, endInstant, search, pageable)
                .map(doc -> new DocumentListResponse(
                        doc.getId(),
                        doc.getFilename(),
                        doc.getContentType(),
                        doc.getFileSize(),
                        doc.getStatus(),
                        doc.getCreatedAt()
                ));
    }

    @Transactional
    public void deleteDocument(UUID userId, UUID documentId) {
        logger.debug("Deleting document {} for user {}", documentId, userId);

        Document document = documentRepository.findByIdAndUserId(documentId, userId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        storageService.deleteFile(document.getStoragePath());
        documentRepository.delete(document);
        
        logger.info("Document deleted successfully: {}", documentId);
    }

    @Transactional
    public int bulkDeleteDocuments(UUID userId, List<UUID> documentIds) {
        logger.debug("Bulk deleting {} documents for user {}", documentIds.size(), userId);

        List<Document> documents = documentRepository.findAllByIdInAndUserId(documentIds, userId);
        
        for (Document document : documents) {
            storageService.deleteFile(document.getStoragePath());
        }
        
        documentRepository.deleteAll(documents);
        
        logger.info("Bulk deleted {} documents for user {}", documents.size(), userId);
        return documents.size();
    }
}
