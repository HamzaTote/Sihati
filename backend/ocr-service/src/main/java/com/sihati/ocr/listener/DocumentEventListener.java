package com.sihati.ocr.listener;

import com.sihati.ocr.client.DocumentStatusClient;
import com.sihati.ocr.dto.DocumentUploadedEvent;
import com.sihati.ocr.publisher.OcrEventPublisher;
import com.sihati.ocr.service.OcrException;
import com.sihati.ocr.service.OcrService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Kafka listener for document upload events.
 * Triggers OCR processing when a document is uploaded.
 */
@Component
public class DocumentEventListener {

    private static final Logger logger = LoggerFactory.getLogger(DocumentEventListener.class);

    private final OcrService ocrService;
    private final OcrEventPublisher ocrEventPublisher;
    private final DocumentStatusClient documentStatusClient;
    private final String storageBasePath;

    public DocumentEventListener(
            OcrService ocrService,
            OcrEventPublisher ocrEventPublisher,
            DocumentStatusClient documentStatusClient,
            @Value("${storage.local.base-path:/app/uploads}") String storageBasePath) {
        this.ocrService = ocrService;
        this.ocrEventPublisher = ocrEventPublisher;
        this.documentStatusClient = documentStatusClient;
        this.storageBasePath = storageBasePath;
    }

    @KafkaListener(topics = "document.uploaded", groupId = "ocr-service-group")
    public void handleDocumentUploaded(DocumentUploadedEvent event) {
        logger.info("Received document.uploaded event for document: {}", event.documentId());

        try {
            documentStatusClient.updateStatusToProcessing(event.documentId());

            Path fullPath = Paths.get(storageBasePath, event.filePath());
            String extractedText = ocrService.extractText(fullPath.toString(), event.fileType());

            ocrEventPublisher.publishOcrCompleted(event.documentId(), event.userId(), extractedText);
            
            logger.info("OCR processing completed successfully for document: {}", event.documentId());

        } catch (OcrException e) {
            logger.error("OCR processing failed for document {}: {}", event.documentId(), e.getMessage());
            ocrEventPublisher.publishOcrFailed(event.documentId(), e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error processing document {}: {}", event.documentId(), e.getMessage(), e);
            ocrEventPublisher.publishOcrFailed(event.documentId(), "Unexpected error: " + e.getMessage());
        }
    }
}
