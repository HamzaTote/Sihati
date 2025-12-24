package com.sihati.ocr.preprocessing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the preprocessing pipeline.
 */
@SpringBootTest
@TestPropertySource(properties = {
    "ocr.preprocessing.enabled=true",
    "tesseract.data-path=/usr/share/tesseract-ocr/5/tessdata"
})
class PreprocessingIT {

    @Autowired
    private PreprocessingPipeline preprocessingPipeline;

    @Autowired
    private ImagePreprocessor imagePreprocessor;

    @Test
    void preprocessingPipeline_isConfiguredCorrectly() {
        assertNotNull(preprocessingPipeline);
        assertTrue(preprocessingPipeline.isEnabled());
    }

    @Test
    void imagePreprocessor_isAvailable() {
        assertNotNull(imagePreprocessor);
        assertTrue(imagePreprocessor instanceof OpenCvImagePreprocessor);
    }

    @Test
    void fullPipeline_processesImageSuccessfully() {
        BufferedImage testImage = createTestImageWithText();
        
        PreprocessingResult result = preprocessingPipeline.process(testImage);
        
        assertTrue(result.isSuccess());
        assertNotNull(result.getProcessedImage());
        assertTrue(result.getTotalTimeMs() >= 0);
        
        // Verify all steps were executed
        assertTrue(result.getStepTimings().containsKey("grayscale"));
        assertTrue(result.getStepTimings().containsKey("contrast"));
        assertTrue(result.getStepTimings().containsKey("noise_reduction"));
        assertTrue(result.getStepTimings().containsKey("deskew"));
    }

    @Test
    void fullPipeline_preservesImageDimensions() {
        int width = 300;
        int height = 200;
        BufferedImage testImage = createTestImage(width, height);
        
        PreprocessingResult result = preprocessingPipeline.process(testImage);
        
        assertTrue(result.isSuccess());
        assertEquals(width, result.getProcessedImage().getWidth());
        assertEquals(height, result.getProcessedImage().getHeight());
    }

    @Test
    void preprocessor_handlesLargeImage() {
        BufferedImage largeImage = createTestImage(1000, 1000);
        
        PreprocessingResult result = imagePreprocessor.preprocess(largeImage);
        
        assertTrue(result.isSuccess());
        assertNotNull(result.getProcessedImage());
    }

    @Test
    void preprocessor_handlesSmallImage() {
        BufferedImage smallImage = createTestImage(10, 10);
        
        PreprocessingResult result = imagePreprocessor.preprocess(smallImage);
        
        assertTrue(result.isSuccess());
        assertNotNull(result.getProcessedImage());
    }

    private BufferedImage createTestImage(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(10, 10, width - 20, height - 20);
        g.dispose();
        return image;
    }

    private BufferedImage createTestImageWithText() {
        BufferedImage image = new BufferedImage(400, 100, BufferedImage.TYPE_3BYTE_BGR);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 400, 100);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        g.drawString("Test OCR Text", 50, 50);
        g.dispose();
        return image;
    }
}
