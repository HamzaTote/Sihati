package com.sihati.ocr.preprocessing;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Result of image preprocessing containing the processed image and timing metrics.
 */
public class PreprocessingResult {

    private final BufferedImage processedImage;
    private final boolean success;
    private final long totalTimeMs;
    private final Map<String, Long> stepTimings;
    private final String errorMessage;

    private PreprocessingResult(BufferedImage processedImage, boolean success, 
                                long totalTimeMs, Map<String, Long> stepTimings, 
                                String errorMessage) {
        this.processedImage = processedImage;
        this.success = success;
        this.totalTimeMs = totalTimeMs;
        this.stepTimings = stepTimings;
        this.errorMessage = errorMessage;
    }

    public static PreprocessingResult success(BufferedImage processedImage, 
                                              long totalTimeMs, 
                                              Map<String, Long> stepTimings) {
        return new PreprocessingResult(processedImage, true, totalTimeMs, stepTimings, null);
    }

    public static PreprocessingResult failure(String errorMessage) {
        return new PreprocessingResult(null, false, 0, Map.of(), errorMessage);
    }

    public BufferedImage getProcessedImage() {
        return processedImage;
    }

    public boolean isSuccess() {
        return success;
    }

    public long getTotalTimeMs() {
        return totalTimeMs;
    }

    public Map<String, Long> getStepTimings() {
        return stepTimings;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public String toString() {
        if (success) {
            return String.format("PreprocessingResult{success=true, totalTimeMs=%d, steps=%s}", 
                totalTimeMs, stepTimings);
        } else {
            return String.format("PreprocessingResult{success=false, error='%s'}", errorMessage);
        }
    }
}
