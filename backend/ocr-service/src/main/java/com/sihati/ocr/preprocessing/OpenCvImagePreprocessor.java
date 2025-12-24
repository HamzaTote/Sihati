package com.sihati.ocr.preprocessing;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Point2f;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_imgproc.Vec4iVector;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;

/**
 * OpenCV-based image preprocessor for improving OCR quality.
 * Implements grayscale conversion, contrast enhancement, noise reduction, and deskew.
 */
@Component
public class OpenCvImagePreprocessor implements ImagePreprocessor {

    private static final Logger logger = LoggerFactory.getLogger(OpenCvImagePreprocessor.class);

    private final Java2DFrameConverter java2DConverter = new Java2DFrameConverter();
    private final OpenCVFrameConverter.ToMat matConverter = new OpenCVFrameConverter.ToMat();

    @Override
    public PreprocessingResult preprocess(BufferedImage image) {
        long startTime = System.currentTimeMillis();
        Map<String, Long> stepTimings = new LinkedHashMap<>();

        try {
            BufferedImage result = image;
            long stepStart;

            // Step 1: Grayscale conversion
            stepStart = System.currentTimeMillis();
            result = toGrayscale(result);
            stepTimings.put("grayscale", System.currentTimeMillis() - stepStart);
            logger.debug("Grayscale conversion completed in {}ms", stepTimings.get("grayscale"));

            // Step 2: Contrast enhancement
            stepStart = System.currentTimeMillis();
            result = enhanceContrast(result);
            stepTimings.put("contrast", System.currentTimeMillis() - stepStart);
            logger.debug("Contrast enhancement completed in {}ms", stepTimings.get("contrast"));

            // Step 3: Noise reduction
            stepStart = System.currentTimeMillis();
            result = reduceNoise(result);
            stepTimings.put("noise_reduction", System.currentTimeMillis() - stepStart);
            logger.debug("Noise reduction completed in {}ms", stepTimings.get("noise_reduction"));

            // Step 4: Deskew
            stepStart = System.currentTimeMillis();
            result = deskew(result);
            stepTimings.put("deskew", System.currentTimeMillis() - stepStart);
            logger.debug("Deskew completed in {}ms", stepTimings.get("deskew"));

            long totalTime = System.currentTimeMillis() - startTime;
            logger.info("Image preprocessing completed in {}ms: {}", totalTime, stepTimings);

            return PreprocessingResult.success(result, totalTime, stepTimings);

        } catch (Exception e) {
            logger.error("Image preprocessing failed: {}", e.getMessage(), e);
            return PreprocessingResult.failure(e.getMessage());
        }
    }

    @Override
    public BufferedImage toGrayscale(BufferedImage image) {
        Mat src = bufferedImageToMat(image);
        Mat gray = new Mat();

        try {
            if (src.channels() == 1) {
                // Already grayscale
                gray = src.clone();
            } else {
                cvtColor(src, gray, COLOR_BGR2GRAY);
            }
            return matToBufferedImage(gray);
        } finally {
            src.release();
            gray.release();
        }
    }

    @Override
    public BufferedImage enhanceContrast(BufferedImage image) {
        Mat src = bufferedImageToMat(image);
        Mat dst = new Mat();

        try {
            // Ensure image is grayscale for CLAHE
            Mat gray;
            if (src.channels() > 1) {
                gray = new Mat();
                cvtColor(src, gray, COLOR_BGR2GRAY);
            } else {
                gray = src;
            }

            // Apply CLAHE (Contrast Limited Adaptive Histogram Equalization)
            org.bytedeco.opencv.opencv_imgproc.CLAHE clahe = createCLAHE(2.0, new Size(8, 8));
            clahe.apply(gray, dst);
            clahe.close();

            if (src.channels() > 1) {
                gray.release();
            }

            return matToBufferedImage(dst);
        } finally {
            src.release();
            dst.release();
        }
    }

    @Override
    public BufferedImage reduceNoise(BufferedImage image) {
        Mat src = bufferedImageToMat(image);
        Mat dst = new Mat();

        try {
            // Apply Gaussian blur with 3x3 kernel for noise reduction
            GaussianBlur(src, dst, new Size(3, 3), 0);
            return matToBufferedImage(dst);
        } finally {
            src.release();
            dst.release();
        }
    }

    @Override
    public BufferedImage deskew(BufferedImage image) {
        Mat src = bufferedImageToMat(image);
        Mat gray = new Mat();
        Mat edges = new Mat();

        try {
            // Convert to grayscale if needed
            if (src.channels() > 1) {
                cvtColor(src, gray, COLOR_BGR2GRAY);
            } else {
                gray = src.clone();
            }

            // Detect edges using Canny
            Canny(gray, edges, 50, 150, 3, false);

            // Detect lines using Hough transform
            Vec4iVector lines = new Vec4iVector();
            HoughLinesP(edges, lines, 1, CV_PI / 180, 100, 100, 10);

            if (lines.empty() || lines.size() == 0) {
                logger.debug("No lines detected for deskew, returning original image");
                lines.close();
                return image;
            }

            // Calculate average angle from detected lines
            double totalAngle = 0;
            int lineCount = 0;

            // HoughLinesP returns lines as 4-element vectors (x1, y1, x2, y2)
            long numLines = lines.size();
            
            for (long i = 0; i < numLines; i++) {
                int x1 = lines.get(i).get(0);
                int y1 = lines.get(i).get(1);
                int x2 = lines.get(i).get(2);
                int y2 = lines.get(i).get(3);

                double angle = Math.atan2(y2 - y1, x2 - x1) * 180 / Math.PI;

                // Only consider near-horizontal lines (within 45 degrees)
                if (Math.abs(angle) < 45) {
                    totalAngle += angle;
                    lineCount++;
                }
            }

            lines.close();

            if (lineCount == 0) {
                logger.debug("No suitable lines for deskew calculation");
                return image;
            }

            double avgAngle = totalAngle / lineCount;

            // Only deskew if angle is significant (> 0.5 degrees)
            if (Math.abs(avgAngle) < 0.5) {
                logger.debug("Skew angle {}° is negligible, skipping rotation", avgAngle);
                return image;
            }

            logger.debug("Detected skew angle: {}°, applying correction", avgAngle);

            // Rotate image to correct skew
            Point2f center = new Point2f(src.cols() / 2.0f, src.rows() / 2.0f);
            Mat rotationMatrix = getRotationMatrix2D(center, avgAngle, 1.0);
            Mat rotated = new Mat();

            warpAffine(src, rotated, rotationMatrix, src.size(), INTER_LINEAR, BORDER_REPLICATE, null);

            BufferedImage result = matToBufferedImage(rotated);

            rotationMatrix.release();
            rotated.release();
            center.close();

            return result;

        } finally {
            src.release();
            gray.release();
            edges.release();
        }
    }

    private Mat bufferedImageToMat(BufferedImage image) {
        return matConverter.convert(java2DConverter.convert(image));
    }

    private BufferedImage matToBufferedImage(Mat mat) {
        return java2DConverter.convert(matConverter.convert(mat));
    }
}
