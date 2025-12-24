package com.sihati.ocr.preprocessing;

import java.awt.image.BufferedImage;

/**
 * Interface for image preprocessing operations to improve OCR quality.
 */
public interface ImagePreprocessor {

    /**
     * Preprocess an image for OCR.
     * @param image The original image
     * @return PreprocessingResult containing the processed image and metrics
     */
    PreprocessingResult preprocess(BufferedImage image);

    /**
     * Convert image to grayscale.
     * @param image The input image
     * @return Grayscale image
     */
    BufferedImage toGrayscale(BufferedImage image);

    /**
     * Enhance image contrast using histogram equalization or CLAHE.
     * @param image The input image (should be grayscale)
     * @return Contrast-enhanced image
     */
    BufferedImage enhanceContrast(BufferedImage image);

    /**
     * Reduce noise in the image using Gaussian blur or median filter.
     * @param image The input image
     * @return Denoised image
     */
    BufferedImage reduceNoise(BufferedImage image);

    /**
     * Detect and correct image skew (deskew).
     * @param image The input image
     * @return Deskewed image
     */
    BufferedImage deskew(BufferedImage image);
}
