package com.sihati.document.listener;

import com.sihati.document.dto.AnalysisCompletedEvent;
import com.sihati.document.dto.AnalysisFailedEvent;
import com.sihati.document.entity.AiAnalysis;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.repository.AiAnalysisRepository;
import com.sihati.document.repository.DocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class AnalysisResultListener {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisResultListener.class);

    private final DocumentRepository documentRepository;
    private final AiAnalysisRepository aiAnalysisRepository;

    public AnalysisResultListener(DocumentRepository documentRepository, AiAnalysisRepository aiAnalysisRepository) {
        this.documentRepository = documentRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
    }

    @KafkaListener(
            topics = "analysis.completed",
            groupId = "document-service-group",
            containerFactory = "analysisCompletedKafkaListenerContainerFactory"
    )
    @Transactional
    public void handleAnalysisCompleted(AnalysisCompletedEvent event) {
        logger.info("Received analysis.completed event for document: {}", event.documentId());

        documentRepository.findById(event.documentId())
                .ifPresentOrElse(
                        document -> {
                            document.setStatus(DocumentStatus.ANALYZED);
                            documentRepository.save(document);

                            // Partial success handling: save analysis if summary exists, even with empty metrics
                            if (event.summary() != null && !event.summary().isBlank()) {
                                AiAnalysis aiAnalysis = new AiAnalysis();
                                aiAnalysis.setDocumentId(event.documentId());
                                aiAnalysis.setSummary(event.summary());
                                aiAnalysis.setExplanations(List.of()); // Explanations not in event, default to empty
                                aiAnalysis.setSuggestedQuestions(
                                        event.suggestedQuestions() != null ? event.suggestedQuestions() : List.of()
                                );
                                aiAnalysis.setDisclaimer(event.disclaimer() != null ? event.disclaimer() : "");
                                aiAnalysis.setTokensUsed(event.tokensUsed());

                                aiAnalysisRepository.save(aiAnalysis);
                                logger.info("Document {} status set to ANALYZED, AI analysis saved", event.documentId());
                            } else {
                                logger.warn("Analysis completed for document {} but summary is empty", event.documentId());
                            }
                        },
                        () -> logger.warn("Document {} not found for analysis completion", event.documentId())
                );
    }

    @KafkaListener(
            topics = "analysis.failed",
            groupId = "document-service-group",
            containerFactory = "analysisFailedKafkaListenerContainerFactory"
    )
    @Transactional
    public void handleAnalysisFailed(AnalysisFailedEvent event) {
        logger.info("Received analysis.failed event for document: {}", event.documentId());

        documentRepository.findById(event.documentId())
                .ifPresentOrElse(
                        document -> {
                            document.setStatus(DocumentStatus.ANALYSIS_FAILED);
                            documentRepository.save(document);
                            logger.info("Document {} status set to ANALYSIS_FAILED: {}", event.documentId(), event.errorMessage());
                        },
                        () -> logger.warn("Document {} not found for analysis failure", event.documentId())
                );
    }
}
