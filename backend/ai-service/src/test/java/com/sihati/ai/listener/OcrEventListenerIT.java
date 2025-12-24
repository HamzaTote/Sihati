package com.sihati.ai.listener;

import com.sihati.ai.dto.OcrCompletedEvent;
import com.sihati.ai.publisher.AnalysisEventPublisher;
import com.sihati.ai.service.OpenAiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

import com.sihati.ai.dto.StructuredAnalysisResponse;

import static org.mockito.Mockito.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=localhost:9092",
        "openai.api-key=test-key"
})
class OcrEventListenerIT {

    @Autowired
    private OcrEventListener ocrEventListener;

    @MockBean
    private OpenAiService openAiService;

    @MockBean
    private AnalysisEventPublisher analysisEventPublisher;

    @Test
    void shouldReceiveOcrCompletedEventAndTriggerAnalysis() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String extractedText = "Medical document content";
        String summary = "Document summary";

        StructuredAnalysisResponse structuredResponse = new StructuredAnalysisResponse(
                summary, List.of(), List.of(), List.of("Question?"), "Disclaimer"
        );

        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);
        OpenAiService.AnalysisResult result = new OpenAiService.AnalysisResult(summary, structuredResponse, 100, 50, 150);

        when(openAiService.analyzeText(extractedText)).thenReturn(result);

        ocrEventListener.handleOcrCompleted(event);

        verify(openAiService).analyzeText(extractedText);
        verify(analysisEventPublisher).publishAnalysisCompleted(documentId, userId, structuredResponse, 150);
    }

    @Test
    void shouldPublishAnalysisFailedEvent_whenAnalysisFails() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String extractedText = "Medical document content";
        String errorMessage = "API error";

        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);

        when(openAiService.analyzeText(extractedText))
                .thenThrow(new com.sihati.ai.service.OpenAiServiceImpl.OpenAiException(errorMessage));

        ocrEventListener.handleOcrCompleted(event);

        verify(openAiService).analyzeText(extractedText);
        verify(analysisEventPublisher).publishAnalysisFailed(documentId, errorMessage);
    }
}
