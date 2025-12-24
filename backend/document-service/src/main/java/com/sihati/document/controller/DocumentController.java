package com.sihati.document.controller;

import com.sihati.common.dto.ApiResponse;
import com.sihati.document.dto.BulkDeleteRequest;
import com.sihati.document.dto.BulkDeleteResponse;
import com.sihati.document.dto.DocumentDetailResponse;
import com.sihati.document.dto.DocumentListResponse;
import com.sihati.document.dto.DocumentStatsResponse;
import com.sihati.document.dto.DocumentStatusResponse;
import com.sihati.document.dto.DocumentUploadResponse;
import com.sihati.document.service.DocumentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private static final Logger logger = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentUploadResponse>> uploadDocument(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam("file") MultipartFile file) {

        logger.debug("Received upload request from user: {}", userId);

        DocumentUploadResponse response = documentService.uploadDocument(userId, file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DocumentListResponse>>> getDocuments(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        logger.debug("Fetching documents for user {} (status={}, search={}, page={}, size={})", 
                userId, status, search, page, size);

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<DocumentListResponse> response = documentService.getDocumentsFiltered(
                userId, status, startDate, endDate, search, pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {

        logger.debug("Deleting document {} for user {}", id, userId);

        documentService.deleteDocument(userId, id);

        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<ApiResponse<BulkDeleteResponse>> bulkDeleteDocuments(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestBody @Valid BulkDeleteRequest request) {

        logger.debug("Bulk deleting {} documents for user {}", request.documentIds().size(), userId);

        int deletedCount = documentService.bulkDeleteDocuments(userId, request.documentIds());

        return ResponseEntity.ok(ApiResponse.success(new BulkDeleteResponse(deletedCount)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DocumentStatsResponse>> getDocumentStats(
            @RequestHeader("X-User-Id") UUID userId) {

        logger.debug("Fetching document stats for user {}", userId);

        DocumentStatsResponse response = documentService.getDocumentStats(userId);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentDetailResponse>> getDocumentById(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {

        logger.debug("Fetching document {} for user {}", id, userId);

        DocumentDetailResponse response = documentService.getDocumentById(userId, id);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<ApiResponse<DocumentStatusResponse>> getDocumentStatus(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {

        logger.debug("Fetching status for document {} for user {}", id, userId);

        DocumentStatusResponse response = documentService.getDocumentStatus(userId, id);

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
