package com.sihati.ocr.preprocessing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OpenCvImagePreprocessor.
 */
class OpenCvImagePreprocessorTest {

    private OpenCvImagePreprocessor preprocessor;

    @BeforeEach
    void setUp() {
        preprocessor = new OpenCvImagePreprocessor();
    }

    @Test
    void preprocess_withValidImage_returnsSuccessResult() {
        BufferedImage testImage = createTestImage(100, 100, Color.WHITE);
        
        PreprocessingResult result = preprocessor.preprocess(testImage);
        
        assertTrue(result.isSuccess());
        assertNotNull(result.getProcessedImage());
        assertTrue(result.getTotalTimeMs() >= 0);
        assertFalse(result.getStepTimings().isEmpty());
    }

    @Test
    void preprocess_recordsAllStepTimings() {
        BufferedImage testImage = createTestImage(100, 100, Color.WHITE);
        
        PreprocessingResult result = preprocessor.preprocess(testImage);
        
        assertTrue(result.isSuccess());
        assertTrue(result.getStepTimings().containsKey("grayscale"));
        assertTrue(result.getStepTimings().containsKey("contrast"));
        assertTrue(result.getStepTimings().containsKey("noise_reduction"));
        assertTrue(result.getStepTimings().containsKey("deskew"));
    }

    @Test
    void toGrayscale_convertsColorImageToGrayscale() {
        BufferedImage colorImage = createTestImage(50, 50, Color.RED);
        
        BufferedImage result = preprocessor.toGrayscale(colorImage);
        
        assertNotNull(result);
        assertEquals(colorImage.getWidth(), result.getWidth());
        assertEquals(colorImage.getHeight(), result.getHeight());
    }

    @Test
    void toGrayscale_handlesAlreadyGrayscaleImage() {
        BufferedImage grayImage = new BufferedImage(50, 50, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = grayImage.createGraphics();
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, 50, 50);
        g.dispose();
        
        BufferedImage result = preprocessor.toGrayscale(grayImage);
        
        assertNotNull(result);
        assertEquals(grayImage.getWidth(), result.getWidth());
        assertEquals(grayImage.getHeight(), result.getHeight());
    }

    @Test
    void enhanceContrast_processesImageSuccessfully() {
        BufferedImage testImage = createTestImage(50, 50, Color.GRAY);
        
        BufferedImage result = preprocessor.enhanceContrast(testImage);
        
        assertNotNull(result);
        assertEquals(testImage.getWidth(), result.getWidth());
        assertEquals(testImage.getHeight(), result.getHeight());
    }

    @Test
    void reduceNoise_appliesGaussianBlur() {
        BufferedImage testImage = createTestImage(50, 50, Color.WHITE);
        
        BufferedImage result = preprocessor.reduceNoise(testImage);
        
        assertNotNull(result);
        assertEquals(testImage.getWidth(), result.getWidth());
        assertEquals(testImage.getHeight(), result.getHeight());
    }

    @Test
    void deskew_handlesImageWithNoLines() {
        BufferedImage testImage = createTestImage(50, 50, Color.WHITE);
        
        BufferedImage result = preprocessor.deskew(testImage);
        
        assertNotNull(result);
        // Should return original dimensions when no lines detected
        assertEquals(testImage.getWidth(), result.getWidth());
        assertEquals(testImage.getHeight(), result.getHeight());
    }

    @Test
    void deskew_handlesImageWithHorizontalLines() {
        BufferedImage testImage = createImageWithHorizontalLine(100, 100);
        
        BufferedImage result = preprocessor.deskew(testImage);
        
        assertNotNull(result);
        assertEquals(testImage.getWidth(), result.getWidth());
        assertEquals(testImage.getHeight(), result.getHeight());
    }

    @Test
    void preprocess_preservesImageDimensions() {
        int width = 200;
        int height = 150;
        BufferedImage testImage = createTestImage(width, height, Color.WHITE);
        
        PreprocessingResult result = preprocessor.preprocess(testImage);
        
        assertTrue(result.isSuccess());
        assertEquals(width, result.getProcessedImage().getWidth());
        assertEquals(height, result.getProcessedImage().getHeight());
    }

    private BufferedImage createTestImage(int width, int height, Color color) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        Graphics2D g = image.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, width, height);
        g.dispose();
        return image;
    }

    private BufferedImage createImageWithHorizontalLine(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.drawLine(10, height / 2, width - 10, height / 2);
        g.dispose();
        return image;
    }
}
