package com.sihati.ocr.service;

/**
 * Interface for OCR text extraction.
 */
public interface OcrService {

    /**
     * Extract text from a file.
     * @param filePath Path to the file
     * @param fileType MIME type of the file
     * @return Extracted text
     * @throws OcrException if OCR processing fails
     */
    String extractText(String filePath, String fileType) throws OcrException;
}
