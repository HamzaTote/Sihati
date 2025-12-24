package com.sihati.ocr.service;

import com.sihati.ocr.preprocessing.ImagePreprocessor;
import com.sihati.ocr.preprocessing.PreprocessingPipeline;
import com.sihati.ocr.preprocessing.PreprocessingResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.image.BufferedImage;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class TesseractOcrServiceTest {

    @Mock
    private PreprocessingPipeline preprocessingPipeline;

    private TesseractOcrService ocrService;

    @BeforeEach
    void setUp() {
        // Mock preprocessing to return original image (lenient as not all tests use it)
        lenient().when(preprocessingPipeline.process(any(BufferedImage.class)))
            .thenAnswer(invocation -> {
                BufferedImage img = invocation.getArgument(0);
                return PreprocessingResult.success(img, 0L, Map.of());
            });
        
        ocrService = new TesseractOcrService(
            "/usr/share/tesseract-ocr/5/tessdata", 
            "eng",
            preprocessingPipeline
        );
    }

    @Test
    void extractText_shouldThrowExceptionForUnsupportedFileType() {
        assertThrows(OcrException.class, () -> 
            ocrService.extractText("/path/to/file.txt", "text/plain")
        );
    }

    @Test
    void extractText_shouldThrowExceptionForNonExistentImageFile() {
        assertThrows(OcrException.class, () -> 
            ocrService.extractText("/nonexistent/file.png", "image/png")
        );
    }

    @Test
    void extractText_shouldThrowExceptionForNonExistentPdfFile() {
        assertThrows(OcrException.class, () -> 
            ocrService.extractText("/nonexistent/file.pdf", "application/pdf")
        );
    }

    @Test
    void extractText_shouldAcceptJpegFileType() {
        OcrException exception = assertThrows(OcrException.class, () -> 
            ocrService.extractText("/nonexistent/file.jpg", "image/jpeg")
        );
        assertTrue(exception.getMessage().contains("not found") || 
                   exception.getMessage().contains("failed"));
    }

    @Test
    void extractText_shouldAcceptPngFileType() {
        OcrException exception = assertThrows(OcrException.class, () -> 
            ocrService.extractText("/nonexistent/file.png", "image/png")
        );
        assertTrue(exception.getMessage().contains("not found") || 
                   exception.getMessage().contains("failed"));
    }

    @Test
    void extractText_shouldAcceptPdfFileType() {
        OcrException exception = assertThrows(OcrException.class, () -> 
            ocrService.extractText("/nonexistent/file.pdf", "application/pdf")
        );
        assertTrue(exception.getMessage().contains("not found") || 
                   exception.getMessage().contains("failed"));
    }
}
