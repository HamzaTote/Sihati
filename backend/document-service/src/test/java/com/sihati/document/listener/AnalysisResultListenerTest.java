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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalysisResultListenerTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private AiAnalysisRepository aiAnalysisRepository;

    private AnalysisResultListener listener;

    @BeforeEach
    void setUp() {
        listener = new AnalysisResultListener(documentRepository, aiAnalysisRepository);
    }

    @Test
    @DisplayName("Should update document status to ANALYZED and save analysis")
    void handleAnalysisCompleted_shouldUpdateStatusAndSaveAnalysis() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String summary = "This is a blood test summary";
        List<HealthMetric> metrics = List.of(
                new HealthMetric("Cholesterol", new BigDecimal("200"), "mg/dL", "< 200", MetricStatus.BORDERLINE)
        );
        List<String> questions = List.of("Should I change my diet?");
        String disclaimer = "Consult your doctor";

        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, summary, metrics, questions, disclaimer, 150
        );

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.COMPLETED);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(Document.class))).thenReturn(document);
        when(aiAnalysisRepository.save(any(AiAnalysis.class))).thenAnswer(inv -> inv.getArgument(0));

        listener.handleAnalysisCompleted(event);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());
        assertEquals(DocumentStatus.ANALYZED, documentCaptor.getValue().getStatus());

        ArgumentCaptor<AiAnalysis> analysisCaptor = ArgumentCaptor.forClass(AiAnalysis.class);
        verify(aiAnalysisRepository).save(analysisCaptor.capture());

        AiAnalysis savedAnalysis = analysisCaptor.getValue();
        assertEquals(documentId, savedAnalysis.getDocumentId());
        assertEquals(summary, savedAnalysis.getSummary());
        assertEquals(questions, savedAnalysis.getSuggestedQuestions());
        assertEquals(disclaimer, savedAnalysis.getDisclaimer());
        assertEquals(150, savedAnalysis.getTokensUsed());
    }

    @Test
    @DisplayName("Should update document status to ANALYSIS_FAILED on failure")
    void handleAnalysisFailed_shouldUpdateStatusToAnalysisFailed() {
        UUID documentId = UUID.randomUUID();
        String errorMessage = "OpenAI API rate limit exceeded";

        AnalysisFailedEvent event = new AnalysisFailedEvent(documentId, errorMessage);

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.COMPLETED);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(Document.class))).thenReturn(document);

        listener.handleAnalysisFailed(event);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());
        assertEquals(DocumentStatus.ANALYSIS_FAILED, documentCaptor.getValue().getStatus());

        verify(aiAnalysisRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should save analysis with partial success (summary without metrics)")
    void handleAnalysisCompleted_shouldSaveAnalysisWithEmptyMetrics() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String summary = "Document summary without metrics";

        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, summary, List.of(), List.of(), "Disclaimer", 100
        );

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.COMPLETED);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(Document.class))).thenReturn(document);
        when(aiAnalysisRepository.save(any(AiAnalysis.class))).thenAnswer(inv -> inv.getArgument(0));

        listener.handleAnalysisCompleted(event);

        verify(aiAnalysisRepository).save(any(AiAnalysis.class));
    }

    @Test
    @DisplayName("Should not save analysis when summary is blank")
    void handleAnalysisCompleted_shouldNotSaveWhenSummaryBlank() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "   ", List.of(), List.of(), "Disclaimer", 100
        );

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.COMPLETED);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(Document.class))).thenReturn(document);

        listener.handleAnalysisCompleted(event);

        verify(documentRepository).save(any(Document.class));
        verify(aiAnalysisRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should log warning when document not found for analysis completion")
    void handleAnalysisCompleted_shouldNotFailWhenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", List.of(), List.of(), "Disclaimer", 100
        );

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> listener.handleAnalysisCompleted(event));
        verify(documentRepository, never()).save(any());
        verify(aiAnalysisRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should log warning when document not found for analysis failure")
    void handleAnalysisFailed_shouldNotFailWhenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();

        AnalysisFailedEvent event = new AnalysisFailedEvent(documentId, "Error");

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> listener.handleAnalysisFailed(event));
        verify(documentRepository, never()).save(any());
    }
}
