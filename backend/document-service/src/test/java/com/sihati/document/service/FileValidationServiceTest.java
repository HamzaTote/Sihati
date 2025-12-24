package com.sihati.document.service;

import com.sihati.document.exception.FileSizeExceededException;
import com.sihati.document.exception.InvalidFileTypeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class FileValidationServiceTest {

    private FileValidationService fileValidationService;

    @BeforeEach
    void setUp() {
        fileValidationService = new FileValidationService();
    }

    @Test
    @DisplayName("Should accept valid JPEG file")
    void shouldAcceptValidJpegFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        assertDoesNotThrow(() -> fileValidationService.validate(file));
    }

    @Test
    @DisplayName("Should accept valid PNG file")
    void shouldAcceptValidPngFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.png",
                "image/png",
                "test content".getBytes()
        );

        assertDoesNotThrow(() -> fileValidationService.validate(file));
    }

    @Test
    @DisplayName("Should accept valid PDF file")
    void shouldAcceptValidPdfFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        assertDoesNotThrow(() -> fileValidationService.validate(file));
    }

    @Test
    @DisplayName("Should reject unsupported content type")
    void shouldRejectUnsupportedContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        InvalidFileTypeException exception = assertThrows(
                InvalidFileTypeException.class,
                () -> fileValidationService.validate(file)
        );

        assertTrue(exception.getMessage().contains("Unsupported file type"));
    }

    @Test
    @DisplayName("Should reject unsupported file extension")
    void shouldRejectUnsupportedFileExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.gif",
                "image/jpeg",
                "test content".getBytes()
        );

        InvalidFileTypeException exception = assertThrows(
                InvalidFileTypeException.class,
                () -> fileValidationService.validate(file)
        );

        assertTrue(exception.getMessage().contains("Unsupported file extension"));
    }

    @Test
    @DisplayName("Should reject file exceeding size limit")
    void shouldRejectFileSizeExceeded() {
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                largeContent
        );

        FileSizeExceededException exception = assertThrows(
                FileSizeExceededException.class,
                () -> fileValidationService.validate(file)
        );

        assertTrue(exception.getMessage().contains("exceeds maximum"));
    }

    @Test
    @DisplayName("Should accept file at exactly size limit")
    void shouldAcceptFileAtSizeLimit() {
        byte[] content = new byte[10 * 1024 * 1024]; // Exactly 10MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                content
        );

        assertDoesNotThrow(() -> fileValidationService.validate(file));
    }

    @Test
    @DisplayName("Should reject file with null content type")
    void shouldRejectNullContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                null,
                "test content".getBytes()
        );

        assertThrows(InvalidFileTypeException.class, () -> fileValidationService.validate(file));
    }

    @Test
    @DisplayName("Should reject file with blank filename")
    void shouldRejectBlankFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "",
                "image/jpeg",
                "test content".getBytes()
        );

        assertThrows(InvalidFileTypeException.class, () -> fileValidationService.validate(file));
    }
}
