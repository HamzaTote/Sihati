package com.sihati.document.service;

import com.sihati.document.config.StorageProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LocalStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should store file under base path and return relative storage path")
    void shouldStoreFileAndReturnStoragePath() throws Exception {
        StorageProperties props = new StorageProperties();
        props.getLocal().setBasePath(tempDir.toString());

        LocalStorageService storageService = new LocalStorageService(props);

        UUID userId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        String filename = "test.pdf";
        byte[] content = "hello".getBytes();

        String storagePath = storageService.uploadFile(userId, documentId, filename, content, "application/pdf");

        assertEquals(userId + "/" + documentId + "/" + filename, storagePath);

        Path expectedFile = tempDir.resolve(storagePath);
        assertTrue(Files.exists(expectedFile));
        assertArrayEquals(content, Files.readAllBytes(expectedFile));
    }

    @Test
    @DisplayName("Should delete file if it exists")
    void shouldDeleteFileIfExists() {
        StorageProperties props = new StorageProperties();
        props.getLocal().setBasePath(tempDir.toString());

        LocalStorageService storageService = new LocalStorageService(props);

        UUID userId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        String filename = "test.png";
        String storagePath = userId + "/" + documentId + "/" + filename;

        Path filePath = tempDir.resolve(storagePath);
        assertDoesNotThrow(() -> {
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, "x".getBytes());
        });

        assertTrue(Files.exists(filePath));

        assertDoesNotThrow(() -> storageService.deleteFile(storagePath));
        assertFalse(Files.exists(filePath));
    }
}
