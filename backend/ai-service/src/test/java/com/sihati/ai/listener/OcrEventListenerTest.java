package com.sihati.ai.listener;

import com.sihati.ai.dto.OcrCompletedEvent;
import com.sihati.ai.dto.StructuredAnalysisResponse;
import com.sihati.ai.publisher.AnalysisEventPublisher;
import com.sihati.ai.service.OpenAiService;
import com.sihati.ai.service.OpenAiServiceImpl.OpenAiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OcrEventListenerTest {

    @Mock
    private OpenAiService openAiService;

    @Mock
    private AnalysisEventPublisher analysisEventPublisher;

    private OcrEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new OcrEventListener(openAiService, analysisEventPublisher);
    }

    @Test
    void handleOcrCompleted_shouldPublishAnalysisCompleted_whenAnalysisSucceeds() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String extractedText = "Medical document text";
        String summary = "Document summary";
        int totalTokens = 150;

        StructuredAnalysisResponse structuredResponse = new StructuredAnalysisResponse(
                summary, List.of(), List.of(), List.of("Question?"), "Disclaimer"
        );

        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);
        OpenAiService.AnalysisResult result = new OpenAiService.AnalysisResult(summary, structuredResponse, 100, 50, totalTokens);

        when(openAiService.analyzeText(extractedText)).thenReturn(result);

        listener.handleOcrCompleted(event);

        verify(openAiService).analyzeText(extractedText);
        verify(analysisEventPublisher).publishAnalysisCompleted(documentId, userId, structuredResponse, totalTokens);
        verify(analysisEventPublisher, never()).publishAnalysisFailed(any(), any());
    }

    @Test
    void handleOcrCompleted_shouldPublishAnalysisFailed_whenOpenAiExceptionOccurs() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String extractedText = "Medical document text";
        String errorMessage = "API rate limit exceeded";

        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);

        when(openAiService.analyzeText(extractedText)).thenThrow(new OpenAiException(errorMessage));

        listener.handleOcrCompleted(event);

        verify(openAiService).analyzeText(extractedText);
        verify(analysisEventPublisher).publishAnalysisFailed(documentId, errorMessage);
        verify(analysisEventPublisher, never()).publishAnalysisCompleted(any(), any(), any(), anyInt());
    }

    @Test
    void handleOcrCompleted_shouldPublishAnalysisFailed_whenUnexpectedExceptionOccurs() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String extractedText = "Medical document text";

        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);

        when(openAiService.analyzeText(extractedText)).thenThrow(new RuntimeException("Unexpected error"));

        listener.handleOcrCompleted(event);

        verify(openAiService).analyzeText(extractedText);
        verify(analysisEventPublisher).publishAnalysisFailed(eq(documentId), contains("Unexpected error"));
        verify(analysisEventPublisher, never()).publishAnalysisCompleted(any(), any(), any(), anyInt());
    }
}
