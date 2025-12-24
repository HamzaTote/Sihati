package com.sihati.document.publisher;

import com.sihati.document.dto.DocumentUploadedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Publishes document-related events to Kafka topics.
 */
@Service
public class DocumentEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(DocumentEventPublisher.class);
    private static final String TOPIC_DOCUMENT_UPLOADED = "document.uploaded";

    private final KafkaTemplate<String, DocumentUploadedEvent> kafkaTemplate;

    public DocumentEventPublisher(KafkaTemplate<String, DocumentUploadedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publish a document uploaded event to Kafka.
     */
    public void publishDocumentUploaded(UUID documentId, UUID userId, String filePath, String fileType) {
        DocumentUploadedEvent event = new DocumentUploadedEvent(documentId, userId, filePath, fileType);
        
        kafkaTemplate.send(TOPIC_DOCUMENT_UPLOADED, documentId.toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    logger.error("Failed to publish document.uploaded event for document {}: {}", 
                        documentId, ex.getMessage());
                } else {
                    logger.info("Published document.uploaded event for document {} to partition {} at offset {}", 
                        documentId, 
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                }
            });
    }
}
