package com.sihati.ai.listener;

import com.sihati.ai.dto.OcrCompletedEvent;
import com.sihati.ai.publisher.AnalysisEventPublisher;
import com.sihati.ai.service.OpenAiService;
import com.sihati.ai.service.OpenAiServiceImpl.OpenAiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OcrEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OcrEventListener.class);

    private final OpenAiService openAiService;
    private final AnalysisEventPublisher analysisEventPublisher;

    public OcrEventListener(OpenAiService openAiService, AnalysisEventPublisher analysisEventPublisher) {
        this.openAiService = openAiService;
        this.analysisEventPublisher = analysisEventPublisher;
    }

    @KafkaListener(
            topics = "ocr.completed",
            groupId = "ai-service-group",
            containerFactory = "ocrCompletedKafkaListenerContainerFactory"
    )
    public void handleOcrCompleted(OcrCompletedEvent event) {
        logger.info("Received ocr.completed event for document: {}", event.documentId());

        try {
            OpenAiService.AnalysisResult result = openAiService.analyzeText(event.extractedText());

            analysisEventPublisher.publishAnalysisCompleted(
                    event.documentId(),
                    event.userId(),
                    result.structuredResponse(),
                    result.totalTokens()
            );

            logger.info("Analysis completed successfully for document: {}", event.documentId());

        } catch (OpenAiException e) {
            logger.error("Analysis failed for document {}: {}", event.documentId(), e.getMessage());
            analysisEventPublisher.publishAnalysisFailed(event.documentId(), e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error analyzing document {}: {}", event.documentId(), e.getMessage(), e);
            analysisEventPublisher.publishAnalysisFailed(event.documentId(), "Unexpected error: " + e.getMessage());
        }
    }
}
