package com.sihati.document.listener;

import com.sihati.document.dto.AnalysisCompletedEvent;
import com.sihati.document.dto.AnalysisFailedEvent;
import com.sihati.document.dto.HealthMetric;
import com.sihati.document.dto.MetricStatus;
import com.sihati.document.entity.AiAnalysis;
import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.repository.AiAnalysisRepository;
import com.sihati.document.repository.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EmbeddedKafka(
    partitions = 1,
    topics = {"analysis.completed", "analysis.failed"},
    brokerProperties = {"listeners=PLAINTEXT://localhost:9094", "port=9094"}
)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AnalysisResultListenerIT {

    @Autowired
    private AnalysisResultListener analysisResultListener;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private AiAnalysisRepository aiAnalysisRepository;

    private Document testDocument;

    @BeforeEach
    void setUp() {
        aiAnalysisRepository.deleteAll();
        documentRepository.deleteAll();

        testDocument = new Document();
        testDocument.setId(UUID.randomUUID());
        testDocument.setUserId(UUID.randomUUID());
        testDocument.setFilename("test-medical-report.pdf");
        testDocument.setStoragePath("/uploads/test-medical-report.pdf");
        testDocument.setContentType("application/pdf");
        testDocument.setFileSize(2048L);
        testDocument.setStatus(DocumentStatus.COMPLETED);
        testDocument = documentRepository.saveAndFlush(testDocument);
    }

    @Test
    @DisplayName("Should process analysis.completed event and update database")
    void shouldProcessAnalysisCompletedEvent() {
        UUID documentId = testDocument.getId();
        UUID userId = testDocument.getUserId();
        String summary = "Blood test results show normal cholesterol levels.";
        List<HealthMetric> metrics = List.of(
                new HealthMetric("Total Cholesterol", new BigDecimal("180"), "mg/dL", "< 200", MetricStatus.NORMAL)
        );
        List<String> questions = List.of("What lifestyle changes can maintain these levels?");
        String disclaimer = "This is not medical advice. Consult your healthcare provider.";

        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, summary, metrics, questions, disclaimer, 200
        );

        analysisResultListener.handleAnalysisCompleted(event);

        Document updatedDocument = documentRepository.findById(documentId).orElseThrow();
        assertEquals(DocumentStatus.ANALYZED, updatedDocument.getStatus());

        Optional<AiAnalysis> analysisOpt = aiAnalysisRepository.findByDocumentId(documentId);
        assertTrue(analysisOpt.isPresent());

        AiAnalysis analysis = analysisOpt.get();
        assertEquals(summary, analysis.getSummary());
        assertEquals(questions, analysis.getSuggestedQuestions());
        assertEquals(disclaimer, analysis.getDisclaimer());
        assertEquals(200, analysis.getTokensUsed());
    }

    @Test
    @DisplayName("Should process analysis.failed event and update document status")
    void shouldProcessAnalysisFailedEvent() {
        UUID documentId = testDocument.getId();
        String errorMessage = "OpenAI API timeout";

        AnalysisFailedEvent event = new AnalysisFailedEvent(documentId, errorMessage);

        analysisResultListener.handleAnalysisFailed(event);

        Document updatedDocument = documentRepository.findById(documentId).orElseThrow();
        assertEquals(DocumentStatus.ANALYSIS_FAILED, updatedDocument.getStatus());

        Optional<AiAnalysis> analysisOpt = aiAnalysisRepository.findByDocumentId(documentId);
        assertFalse(analysisOpt.isPresent());
    }

    @Test
    @DisplayName("Should handle partial success with empty metrics")
    void shouldHandlePartialSuccessWithEmptyMetrics() {
        UUID documentId = testDocument.getId();
        UUID userId = testDocument.getUserId();
        String summary = "Document analyzed but no metrics could be extracted.";

        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, summary, List.of(), List.of("Ask your doctor about this report"), "Disclaimer", 50
        );

        analysisResultListener.handleAnalysisCompleted(event);

        Document updatedDocument = documentRepository.findById(documentId).orElseThrow();
        assertEquals(DocumentStatus.ANALYZED, updatedDocument.getStatus());

        Optional<AiAnalysis> analysisOpt = aiAnalysisRepository.findByDocumentId(documentId);
        assertTrue(analysisOpt.isPresent());
        assertEquals(summary, analysisOpt.get().getSummary());
    }
}
