package com.sihati.ocr.publisher;

import com.sihati.ocr.dto.OcrCompletedEvent;
import com.sihati.ocr.dto.OcrFailedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Publishes OCR result events to Kafka topics.
 */
@Service
public class OcrEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(OcrEventPublisher.class);
    private static final String TOPIC_OCR_COMPLETED = "ocr.completed";
    private static final String TOPIC_OCR_FAILED = "ocr.failed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OcrEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publish OCR completed event.
     */
    public void publishOcrCompleted(UUID documentId, UUID userId, String extractedText) {
        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);
        
        kafkaTemplate.send(TOPIC_OCR_COMPLETED, documentId.toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    logger.error("Failed to publish ocr.completed event for document {}: {}", 
                        documentId, ex.getMessage());
                } else {
                    logger.info("Published ocr.completed event for document {}", documentId);
                }
            });
    }

    /**
     * Publish OCR failed event.
     */
    public void publishOcrFailed(UUID documentId, String errorMessage) {
        OcrFailedEvent event = new OcrFailedEvent(documentId, errorMessage);
        
        kafkaTemplate.send(TOPIC_OCR_FAILED, documentId.toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    logger.error("Failed to publish ocr.failed event for document {}: {}", 
                        documentId, ex.getMessage());
                } else {
                    logger.info("Published ocr.failed event for document {}", documentId);
                }
            });
    }
}
