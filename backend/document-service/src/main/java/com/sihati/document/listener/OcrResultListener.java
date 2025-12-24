package com.sihati.document.listener;

import com.sihati.document.dto.OcrCompletedEvent;
import com.sihati.document.dto.OcrFailedEvent;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.entity.OcrResult;
import com.sihati.document.repository.DocumentRepository;
import com.sihati.document.repository.OcrResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kafka listener for OCR result events.
 * Updates document status and stores OCR text.
 */
@Component
public class OcrResultListener {

    private static final Logger logger = LoggerFactory.getLogger(OcrResultListener.class);

    private final DocumentRepository documentRepository;
    private final OcrResultRepository ocrResultRepository;

    public OcrResultListener(DocumentRepository documentRepository, OcrResultRepository ocrResultRepository) {
        this.documentRepository = documentRepository;
        this.ocrResultRepository = ocrResultRepository;
    }

    @KafkaListener(topics = "ocr.completed", groupId = "document-service-group", containerFactory = "ocrCompletedKafkaListenerContainerFactory")
    @Transactional
    public void handleOcrCompleted(OcrCompletedEvent event) {
        logger.info("Received ocr.completed event for document: {}", event.documentId());

        documentRepository.findById(event.documentId())
            .ifPresentOrElse(
                document -> {
                    document.setStatus(DocumentStatus.COMPLETED);
                    documentRepository.save(document);

                    OcrResult ocrResult = new OcrResult();
                    ocrResult.setDocumentId(event.documentId());
                    ocrResult.setExtractedText(event.extractedText());
                    ocrResultRepository.save(ocrResult);

                    logger.info("Document {} status set to COMPLETED, OCR result saved", event.documentId());
                },
                () -> logger.warn("Document {} not found for OCR completion", event.documentId())
            );
    }

    @KafkaListener(topics = "ocr.failed", groupId = "document-service-group", containerFactory = "ocrFailedKafkaListenerContainerFactory")
    @Transactional
    public void handleOcrFailed(OcrFailedEvent event) {
        logger.info("Received ocr.failed event for document: {}", event.documentId());

        documentRepository.findById(event.documentId())
            .ifPresentOrElse(
                document -> {
                    document.setStatus(DocumentStatus.FAILED);
                    documentRepository.save(document);
                    logger.info("Document {} status set to FAILED: {}", event.documentId(), event.errorMessage());
                },
                () -> logger.warn("Document {} not found for OCR failure", event.documentId())
            );
    }
}
