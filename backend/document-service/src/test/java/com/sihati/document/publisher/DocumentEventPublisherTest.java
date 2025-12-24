package com.sihati.document.publisher;

import com.sihati.document.dto.DocumentUploadedEvent;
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
class DocumentEventPublisherTest {

    @Mock
    private KafkaTemplate<String, DocumentUploadedEvent> kafkaTemplate;

    private DocumentEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new DocumentEventPublisher(kafkaTemplate);
    }

    @Test
    void publishDocumentUploaded_shouldSendEventToCorrectTopic() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String filePath = "/uploads/test.pdf";
        String fileType = "application/pdf";

        CompletableFuture<SendResult<String, DocumentUploadedEvent>> future = new CompletableFuture<>();
        when(kafkaTemplate.send(eq("document.uploaded"), eq(documentId.toString()), any(DocumentUploadedEvent.class)))
                .thenReturn(future);

        publisher.publishDocumentUploaded(documentId, userId, filePath, fileType);

        ArgumentCaptor<DocumentUploadedEvent> eventCaptor = ArgumentCaptor.forClass(DocumentUploadedEvent.class);
        verify(kafkaTemplate).send(eq("document.uploaded"), eq(documentId.toString()), eventCaptor.capture());

        DocumentUploadedEvent capturedEvent = eventCaptor.getValue();
        assertEquals(documentId, capturedEvent.documentId());
        assertEquals(userId, capturedEvent.userId());
        assertEquals(filePath, capturedEvent.filePath());
        assertEquals(fileType, capturedEvent.fileType());
    }

    @Test
    void publishDocumentUploaded_shouldUseDocumentIdAsKey() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CompletableFuture<SendResult<String, DocumentUploadedEvent>> future = new CompletableFuture<>();
        when(kafkaTemplate.send(anyString(), anyString(), any(DocumentUploadedEvent.class)))
                .thenReturn(future);

        publisher.publishDocumentUploaded(documentId, userId, "/path", "image/png");

        verify(kafkaTemplate).send(eq("document.uploaded"), eq(documentId.toString()), any(DocumentUploadedEvent.class));
    }
}
