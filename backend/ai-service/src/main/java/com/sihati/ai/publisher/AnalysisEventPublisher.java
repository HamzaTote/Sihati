package com.sihati.ai.publisher;

import com.sihati.ai.dto.AnalysisCompletedEvent;
import com.sihati.ai.dto.AnalysisFailedEvent;
import com.sihati.ai.dto.StructuredAnalysisResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AnalysisEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisEventPublisher.class);

    private static final String ANALYSIS_COMPLETED_TOPIC = "analysis.completed";
    private static final String ANALYSIS_FAILED_TOPIC = "analysis.failed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AnalysisEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishAnalysisCompleted(UUID documentId, UUID userId, StructuredAnalysisResponse structured, int tokensUsed) {
        AnalysisCompletedEvent event = AnalysisCompletedEvent.from(documentId, userId, structured, tokensUsed);

        kafkaTemplate.send(ANALYSIS_COMPLETED_TOPIC, documentId.toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        logger.error("Failed to publish analysis.completed event for document {}: {}",
                                documentId, ex.getMessage());
                    } else {
                        logger.info("Published analysis.completed event for document {}", documentId);
                    }
                });
    }

    public void publishAnalysisFailed(UUID documentId, String errorMessage) {
        AnalysisFailedEvent event = new AnalysisFailedEvent(documentId, errorMessage);

        kafkaTemplate.send(ANALYSIS_FAILED_TOPIC, documentId.toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        logger.error("Failed to publish analysis.failed event for document {}: {}",
                                documentId, ex.getMessage());
                    } else {
                        logger.info("Published analysis.failed event for document {}", documentId);
                    }
                });
    }
}
