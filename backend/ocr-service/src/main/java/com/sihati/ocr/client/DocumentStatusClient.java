package com.sihati.ocr.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

/**
 * Client for calling document-service API to update document status.
 */
@Service
public class DocumentStatusClient {

    private static final Logger logger = LoggerFactory.getLogger(DocumentStatusClient.class);

    private final RestTemplate restTemplate;
    private final String documentServiceUrl;

    public DocumentStatusClient(
            @Value("${document-service.url}") String documentServiceUrl) {
        this.restTemplate = new RestTemplate();
        this.documentServiceUrl = documentServiceUrl;
    }

    /**
     * Update document status to PROCESSING.
     */
    public void updateStatusToProcessing(UUID documentId) {
        updateStatus(documentId, "PROCESSING");
    }

    /**
     * Update document status to COMPLETED with OCR text.
     */
    public void updateStatusToCompleted(UUID documentId, String ocrText) {
        String url = documentServiceUrl + "/api/documents/" + documentId + "/ocr-result";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> body = Map.of(
            "status", "COMPLETED",
            "ocrText", ocrText
        );
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        try {
            restTemplate.put(url, request);
            logger.info("Updated document {} status to COMPLETED with OCR text", documentId);
        } catch (Exception e) {
            logger.error("Failed to update document {} status to COMPLETED: {}", documentId, e.getMessage());
        }
    }

    /**
     * Update document status to FAILED.
     */
    public void updateStatusToFailed(UUID documentId, String errorMessage) {
        String url = documentServiceUrl + "/api/documents/" + documentId + "/ocr-result";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> body = Map.of(
            "status", "FAILED",
            "errorMessage", errorMessage
        );
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        try {
            restTemplate.put(url, request);
            logger.info("Updated document {} status to FAILED", documentId);
        } catch (Exception e) {
            logger.error("Failed to update document {} status to FAILED: {}", documentId, e.getMessage());
        }
    }

    private void updateStatus(UUID documentId, String status) {
        String url = documentServiceUrl + "/api/documents/" + documentId + "/status";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, String> body = Map.of("status", status);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
        
        try {
            restTemplate.put(url, request);
            logger.info("Updated document {} status to {}", documentId, status);
        } catch (Exception e) {
            logger.error("Failed to update document {} status to {}: {}", documentId, status, e.getMessage());
        }
    }
}
