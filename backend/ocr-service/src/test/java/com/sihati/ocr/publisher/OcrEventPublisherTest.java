package com.sihati.ocr.publisher;

import com.sihati.ocr.dto.OcrCompletedEvent;
import com.sihati.ocr.dto.OcrFailedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OcrEventPublisherTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    private OcrEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new OcrEventPublisher(kafkaTemplate);
    }

    @Test
    void publishOcrCompleted_shouldSendEventToCorrectTopic() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String extractedText = "Sample OCR text";

        CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
        when(kafkaTemplate.send(eq("ocr.completed"), eq(documentId.toString()), any(OcrCompletedEvent.class)))
                .thenReturn(future);

        publisher.publishOcrCompleted(documentId, userId, extractedText);

        ArgumentCaptor<OcrCompletedEvent> eventCaptor = ArgumentCaptor.forClass(OcrCompletedEvent.class);
        verify(kafkaTemplate).send(eq("ocr.completed"), eq(documentId.toString()), eventCaptor.capture());

        OcrCompletedEvent capturedEvent = eventCaptor.getValue();
        assertEquals(documentId, capturedEvent.documentId());
        assertEquals(userId, capturedEvent.userId());
        assertEquals(extractedText, capturedEvent.extractedText());
    }

    @Test
    void publishOcrFailed_shouldSendEventToCorrectTopic() {
        UUID documentId = UUID.randomUUID();
        String errorMessage = "OCR processing failed";

        CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
        when(kafkaTemplate.send(eq("ocr.failed"), eq(documentId.toString()), any(OcrFailedEvent.class)))
                .thenReturn(future);

        publisher.publishOcrFailed(documentId, errorMessage);

        ArgumentCaptor<OcrFailedEvent> eventCaptor = ArgumentCaptor.forClass(OcrFailedEvent.class);
        verify(kafkaTemplate).send(eq("ocr.failed"), eq(documentId.toString()), eventCaptor.capture());

        OcrFailedEvent capturedEvent = eventCaptor.getValue();
        assertEquals(documentId, capturedEvent.documentId());
        assertEquals(errorMessage, capturedEvent.errorMessage());
    }
}
