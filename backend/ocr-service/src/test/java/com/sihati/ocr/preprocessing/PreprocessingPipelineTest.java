package com.sihati.ocr.preprocessing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PreprocessingPipeline.
 */
@ExtendWith(MockitoExtension.class)
class PreprocessingPipelineTest {

    @Mock
    private ImagePreprocessor mockPreprocessor;

    private PreprocessingPipeline pipeline;

    @BeforeEach
    void setUp() {
        // Default: all features enabled
        pipeline = new PreprocessingPipeline(mockPreprocessor, true, true, true, true, true);
    }

    @Test
    void process_whenEnabled_callsPreprocessor() {
        BufferedImage testImage = createTestImage();
        BufferedImage processedImage = createTestImage();
        PreprocessingResult successResult = PreprocessingResult.success(
            processedImage, 100L, Map.of("grayscale", 25L, "contrast", 25L, "noise_reduction", 25L, "deskew", 25L)
        );
        
        when(mockPreprocessor.preprocess(any())).thenReturn(successResult);
        
        PreprocessingResult result = pipeline.process(testImage);
        
        assertTrue(result.isSuccess());
        verify(mockPreprocessor).preprocess(testImage);
    }

    @Test
    void process_whenDisabled_skipsPreprocessing() {
        PreprocessingPipeline disabledPipeline = new PreprocessingPipeline(
            mockPreprocessor, false, true, true, true, true
        );
        BufferedImage testImage = createTestImage();
        
        PreprocessingResult result = disabledPipeline.process(testImage);
        
        assertTrue(result.isSuccess());
        assertEquals(testImage, result.getProcessedImage());
        verify(mockPreprocessor, never()).preprocess(any());
    }

    @Test
    void process_whenPreprocessorFails_returnsFailureResult() {
        BufferedImage testImage = createTestImage();
        PreprocessingResult failureResult = PreprocessingResult.failure("Test error");
        
        when(mockPreprocessor.preprocess(any())).thenReturn(failureResult);
        
        PreprocessingResult result = pipeline.process(testImage);
        
        assertFalse(result.isSuccess());
        assertEquals("Test error", result.getErrorMessage());
    }

    @Test
    void process_whenPreprocessorThrowsException_returnsFailureResult() {
        BufferedImage testImage = createTestImage();
        
        when(mockPreprocessor.preprocess(any())).thenThrow(new RuntimeException("Unexpected error"));
        
        PreprocessingResult result = pipeline.process(testImage);
        
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Pipeline error"));
    }

    @Test
    void isEnabled_returnsCorrectValue() {
        assertTrue(pipeline.isEnabled());
        
        PreprocessingPipeline disabledPipeline = new PreprocessingPipeline(
            mockPreprocessor, false, true, true, true, true
        );
        assertFalse(disabledPipeline.isEnabled());
    }

    @Test
    void isGrayscaleEnabled_returnsCorrectValue() {
        assertTrue(pipeline.isGrayscaleEnabled());
        
        PreprocessingPipeline noGrayscalePipeline = new PreprocessingPipeline(
            mockPreprocessor, true, false, true, true, true
        );
        assertFalse(noGrayscalePipeline.isGrayscaleEnabled());
    }

    @Test
    void isContrastEnabled_returnsCorrectValue() {
        assertTrue(pipeline.isContrastEnabled());
        
        PreprocessingPipeline noContrastPipeline = new PreprocessingPipeline(
            mockPreprocessor, true, true, false, true, true
        );
        assertFalse(noContrastPipeline.isContrastEnabled());
    }

    @Test
    void isNoiseReductionEnabled_returnsCorrectValue() {
        assertTrue(pipeline.isNoiseReductionEnabled());
        
        PreprocessingPipeline noNoisePipeline = new PreprocessingPipeline(
            mockPreprocessor, true, true, true, false, true
        );
        assertFalse(noNoisePipeline.isNoiseReductionEnabled());
    }

    @Test
    void isDeskewEnabled_returnsCorrectValue() {
        assertTrue(pipeline.isDeskewEnabled());
        
        PreprocessingPipeline noDeskewPipeline = new PreprocessingPipeline(
            mockPreprocessor, true, true, true, true, false
        );
        assertFalse(noDeskewPipeline.isDeskewEnabled());
    }

    @Test
    void process_successResult_containsTimingMetrics() {
        BufferedImage testImage = createTestImage();
        Map<String, Long> timings = Map.of(
            "grayscale", 10L,
            "contrast", 20L,
            "noise_reduction", 15L,
            "deskew", 5L
        );
        PreprocessingResult successResult = PreprocessingResult.success(
            createTestImage(), 50L, timings
        );
        
        when(mockPreprocessor.preprocess(any())).thenReturn(successResult);
        
        PreprocessingResult result = pipeline.process(testImage);
        
        assertTrue(result.isSuccess());
        assertEquals(50L, result.getTotalTimeMs());
        assertEquals(4, result.getStepTimings().size());
    }

    private BufferedImage createTestImage() {
        BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_3BYTE_BGR);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 50, 50);
        g.dispose();
        return image;
    }
}
