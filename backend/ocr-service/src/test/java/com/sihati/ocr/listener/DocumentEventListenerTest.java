package com.sihati.ocr.listener;

import com.sihati.ocr.client.DocumentStatusClient;
import com.sihati.ocr.dto.DocumentUploadedEvent;
import com.sihati.ocr.publisher.OcrEventPublisher;
import com.sihati.ocr.service.OcrException;
import com.sihati.ocr.service.OcrService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentEventListenerTest {

    @Mock
    private OcrService ocrService;

    @Mock
    private OcrEventPublisher ocrEventPublisher;

    @Mock
    private DocumentStatusClient documentStatusClient;

    private DocumentEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new DocumentEventListener(ocrService, ocrEventPublisher, documentStatusClient, "/app/uploads");
    }

    @Test
    void handleDocumentUploaded_shouldProcessDocumentSuccessfully() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String filePath = "test.pdf";
        String fileType = "application/pdf";
        String extractedText = "Sample extracted text";
        String fullPath = Paths.get("/app/uploads", filePath).toString();

        DocumentUploadedEvent event = new DocumentUploadedEvent(documentId, userId, filePath, fileType);

        when(ocrService.extractText(fullPath, fileType)).thenReturn(extractedText);

        listener.handleDocumentUploaded(event);

        verify(documentStatusClient).updateStatusToProcessing(documentId);
        verify(ocrService).extractText(fullPath, fileType);
        verify(ocrEventPublisher).publishOcrCompleted(documentId, userId, extractedText);
        verify(ocrEventPublisher, never()).publishOcrFailed(any(), any());
    }

    @Test
    void handleDocumentUploaded_shouldPublishFailedEventOnOcrException() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String filePath = "test.pdf";
        String fileType = "application/pdf";
        String errorMessage = "OCR processing failed";
        String fullPath = Paths.get("/app/uploads", filePath).toString();

        DocumentUploadedEvent event = new DocumentUploadedEvent(documentId, userId, filePath, fileType);

        when(ocrService.extractText(fullPath, fileType)).thenThrow(new OcrException(errorMessage));

        listener.handleDocumentUploaded(event);

        verify(documentStatusClient).updateStatusToProcessing(documentId);
        verify(ocrEventPublisher).publishOcrFailed(documentId, errorMessage);
        verify(ocrEventPublisher, never()).publishOcrCompleted(any(), any(), any());
    }

    @Test
    void handleDocumentUploaded_shouldPublishFailedEventOnUnexpectedException() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String filePath = "test.pdf";
        String fileType = "application/pdf";
        String fullPath = Paths.get("/app/uploads", filePath).toString();

        DocumentUploadedEvent event = new DocumentUploadedEvent(documentId, userId, filePath, fileType);

        when(ocrService.extractText(fullPath, fileType)).thenThrow(new RuntimeException("Unexpected error"));

        listener.handleDocumentUploaded(event);

        verify(documentStatusClient).updateStatusToProcessing(documentId);
        verify(ocrEventPublisher).publishOcrFailed(eq(documentId), contains("Unexpected error"));
        verify(ocrEventPublisher, never()).publishOcrCompleted(any(), any(), any());
    }
}
