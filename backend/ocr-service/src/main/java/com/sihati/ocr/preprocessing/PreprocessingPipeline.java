package com.sihati.ocr.preprocessing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;

/**
 * Orchestrates the image preprocessing pipeline for OCR quality improvement.
 * Executes preprocessing steps in order: grayscale → contrast → noise → deskew.
 */
@Component
public class PreprocessingPipeline {

    private static final Logger logger = LoggerFactory.getLogger(PreprocessingPipeline.class);

    private final ImagePreprocessor preprocessor;
    private final boolean enabled;
    private final boolean grayscaleEnabled;
    private final boolean contrastEnabled;
    private final boolean noiseReductionEnabled;
    private final boolean deskewEnabled;

    public PreprocessingPipeline(
            ImagePreprocessor preprocessor,
            @Value("${ocr.preprocessing.enabled:true}") boolean enabled,
            @Value("${ocr.preprocessing.grayscale:true}") boolean grayscaleEnabled,
            @Value("${ocr.preprocessing.contrast-enhancement:true}") boolean contrastEnabled,
            @Value("${ocr.preprocessing.noise-reduction:true}") boolean noiseReductionEnabled,
            @Value("${ocr.preprocessing.deskew:true}") boolean deskewEnabled) {
        this.preprocessor = preprocessor;
        this.enabled = enabled;
        this.grayscaleEnabled = grayscaleEnabled;
        this.contrastEnabled = contrastEnabled;
        this.noiseReductionEnabled = noiseReductionEnabled;
        this.deskewEnabled = deskewEnabled;

        logger.info("PreprocessingPipeline initialized: enabled={}, grayscale={}, contrast={}, noise={}, deskew={}",
                enabled, grayscaleEnabled, contrastEnabled, noiseReductionEnabled, deskewEnabled);
    }

    /**
     * Process an image through the preprocessing pipeline.
     * If preprocessing is disabled or fails, returns the original image.
     *
     * @param originalImage The original image to preprocess
     * @return PreprocessingResult containing processed image or original on failure
     */
    public PreprocessingResult process(BufferedImage originalImage) {
        if (!enabled) {
            logger.debug("Preprocessing is disabled, returning original image");
            return PreprocessingResult.success(originalImage, 0, java.util.Map.of("skipped", 0L));
        }

        logger.info("Starting image preprocessing pipeline");
        
        try {
            PreprocessingResult result = preprocessor.preprocess(originalImage);
            
            if (result.isSuccess()) {
                logger.info("Preprocessing completed successfully in {}ms", result.getTotalTimeMs());
            } else {
                logger.warn("Preprocessing failed: {}, will use original image", result.getErrorMessage());
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Unexpected error in preprocessing pipeline: {}", e.getMessage(), e);
            return PreprocessingResult.failure("Pipeline error: " + e.getMessage());
        }
    }

    /**
     * Check if preprocessing is enabled.
     * @return true if preprocessing is enabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Check if grayscale conversion is enabled.
     * @return true if grayscale is enabled
     */
    public boolean isGrayscaleEnabled() {
        return grayscaleEnabled;
    }

    /**
     * Check if contrast enhancement is enabled.
     * @return true if contrast enhancement is enabled
     */
    public boolean isContrastEnabled() {
        return contrastEnabled;
    }

    /**
     * Check if noise reduction is enabled.
     * @return true if noise reduction is enabled
     */
    public boolean isNoiseReductionEnabled() {
        return noiseReductionEnabled;
    }

    /**
     * Check if deskew is enabled.
     * @return true if deskew is enabled
     */
    public boolean isDeskewEnabled() {
        return deskewEnabled;
    }
}
