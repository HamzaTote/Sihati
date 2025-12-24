package com.sihati.document.listener;

import com.sihati.document.dto.OcrCompletedEvent;
import com.sihati.document.dto.OcrFailedEvent;
import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.entity.OcrResult;
import com.sihati.document.repository.DocumentRepository;
import com.sihati.document.repository.OcrResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OcrResultListenerTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private OcrResultRepository ocrResultRepository;

    private OcrResultListener listener;

    @BeforeEach
    void setUp() {
        listener = new OcrResultListener(documentRepository, ocrResultRepository);
    }

    @Test
    void handleOcrCompleted_shouldUpdateDocumentStatusToCompleted() {
        UUID documentId = UUID.randomUUID();
        String extractedText = "Sample extracted text from OCR";
        UUID userId = UUID.randomUUID();
        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.PROCESSING);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(Document.class))).thenReturn(document);
        when(ocrResultRepository.save(any(OcrResult.class))).thenAnswer(inv -> inv.getArgument(0));

        listener.handleOcrCompleted(event);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());

        Document savedDocument = documentCaptor.getValue();
        assertEquals(DocumentStatus.COMPLETED, savedDocument.getStatus());

        ArgumentCaptor<OcrResult> ocrCaptor = ArgumentCaptor.forClass(OcrResult.class);
        verify(ocrResultRepository).save(ocrCaptor.capture());
        assertEquals(documentId, ocrCaptor.getValue().getDocumentId());
        assertEquals(extractedText, ocrCaptor.getValue().getExtractedText());
    }

    @Test
    void handleOcrCompleted_shouldNotFailWhenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, "text");

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> listener.handleOcrCompleted(event));
        verify(documentRepository, never()).save(any());
    }

    @Test
    void handleOcrFailed_shouldUpdateDocumentStatusToFailed() {
        UUID documentId = UUID.randomUUID();
        String errorMessage = "OCR processing failed";
        OcrFailedEvent event = new OcrFailedEvent(documentId, errorMessage);

        Document document = new Document();
        document.setId(documentId);
        document.setStatus(DocumentStatus.PROCESSING);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(Document.class))).thenReturn(document);

        listener.handleOcrFailed(event);

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());

        Document savedDocument = documentCaptor.getValue();
        assertEquals(DocumentStatus.FAILED, savedDocument.getStatus());
    }

    @Test
    void handleOcrFailed_shouldNotFailWhenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();
        OcrFailedEvent event = new OcrFailedEvent(documentId, "error");

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> listener.handleOcrFailed(event));
        verify(documentRepository, never()).save(any());
    }
}
