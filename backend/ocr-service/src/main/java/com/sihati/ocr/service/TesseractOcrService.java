package com.sihati.ocr.service;

import com.sihati.ocr.preprocessing.PreprocessingPipeline;
import com.sihati.ocr.preprocessing.PreprocessingResult;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * OCR service implementation using Tesseract.
 */
@Service
public class TesseractOcrService implements OcrService {

    private static final Logger logger = LoggerFactory.getLogger(TesseractOcrService.class);

    private final String tessDataPath;
    private final String language;
    private final PreprocessingPipeline preprocessingPipeline;

    public TesseractOcrService(
            @Value("${tesseract.data-path}") String tessDataPath,
            @Value("${tesseract.language:eng}") String language,
            PreprocessingPipeline preprocessingPipeline) {
        this.tessDataPath = tessDataPath;
        this.language = language;
        this.preprocessingPipeline = preprocessingPipeline;
    }

    @Override
    public String extractText(String filePath, String fileType) throws OcrException {
        logger.info("Starting OCR for file: {} (type: {})", filePath, fileType);
        long startTime = System.currentTimeMillis();

        try {
            String extractedText;
            
            if (isPdf(fileType)) {
                extractedText = extractTextFromPdf(filePath);
            } else if (isImage(fileType)) {
                extractedText = extractTextFromImage(filePath);
            } else {
                throw new OcrException("Unsupported file type: " + fileType);
            }

            long duration = System.currentTimeMillis() - startTime;
            logger.info("OCR completed for file {} in {}ms, extracted {} characters", 
                filePath, duration, extractedText.length());
            
            return extractedText;
        } catch (OcrException e) {
            throw e;
        } catch (Exception e) {
            logger.error("OCR failed for file {}: {}", filePath, e.getMessage(), e);
            throw new OcrException("OCR processing failed: " + e.getMessage(), e);
        }
    }

    private String extractTextFromImage(String filePath) throws OcrException {
        try {
            File imageFile = new File(filePath);
            
            if (!imageFile.exists()) {
                throw new OcrException("Image file not found: " + filePath);
            }

            BufferedImage image = ImageIO.read(imageFile);
            if (image == null) {
                throw new OcrException("Failed to read image file: " + filePath);
            }

            // Apply preprocessing with fallback to original
            BufferedImage processedImage = preprocessImage(image);
            
            Tesseract tesseract = createTesseract();
            return tesseract.doOCR(processedImage);
        } catch (TesseractException e) {
            throw new OcrException("Tesseract OCR failed: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new OcrException("Failed to read image file: " + e.getMessage(), e);
        }
    }

    /**
     * Preprocess an image for OCR with fallback to original on failure.
     */
    private BufferedImage preprocessImage(BufferedImage originalImage) {
        try {
            PreprocessingResult result = preprocessingPipeline.process(originalImage);
            
            if (result.isSuccess()) {
                logger.debug("Preprocessing successful, using processed image");
                return result.getProcessedImage();
            } else {
                logger.warn("Preprocessing failed: {}, using original image as fallback", 
                    result.getErrorMessage());
                return originalImage;
            }
        } catch (Exception e) {
            logger.error("Unexpected preprocessing error, using original image as fallback: {}", 
                e.getMessage(), e);
            return originalImage;
        }
    }

    private String extractTextFromPdf(String filePath) throws OcrException {
        File pdfFile = new File(filePath);
        
        if (!pdfFile.exists()) {
            throw new OcrException("PDF file not found: " + filePath);
        }

        StringBuilder extractedText = new StringBuilder();
        
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            Tesseract tesseract = createTesseract();
            
            int pageCount = document.getNumberOfPages();
            logger.debug("Processing PDF with {} pages", pageCount);
            
            for (int page = 0; page < pageCount; page++) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
                
                // Apply preprocessing to PDF page image with fallback
                BufferedImage processedImage = preprocessImage(image);
                
                String pageText = tesseract.doOCR(processedImage);
                extractedText.append(pageText);
                
                if (page < pageCount - 1) {
                    extractedText.append("\n\n--- Page ").append(page + 2).append(" ---\n\n");
                }
                
                logger.debug("Processed page {}/{}", page + 1, pageCount);
            }
        } catch (IOException e) {
            throw new OcrException("Failed to read PDF file: " + e.getMessage(), e);
        } catch (TesseractException e) {
            throw new OcrException("Tesseract OCR failed on PDF: " + e.getMessage(), e);
        }
        
        return extractedText.toString();
    }

    private Tesseract createTesseract() {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessDataPath);
        tesseract.setLanguage(language);
        tesseract.setPageSegMode(1);
        tesseract.setOcrEngineMode(1);
        return tesseract;
    }

    private boolean isPdf(String fileType) {
        return "application/pdf".equalsIgnoreCase(fileType);
    }

    private boolean isImage(String fileType) {
        return fileType != null && (
            fileType.equalsIgnoreCase("image/jpeg") ||
            fileType.equalsIgnoreCase("image/png") ||
            fileType.equalsIgnoreCase("image/jpg")
        );
    }
}
