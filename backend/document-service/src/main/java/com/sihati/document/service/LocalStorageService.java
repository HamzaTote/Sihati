package com.sihati.document.service;

import com.sihati.document.config.StorageProperties;
import com.sihati.document.exception.StorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalStorageService.class);

    private final StorageProperties storageProperties;

    public LocalStorageService(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    @Override
    public String uploadFile(UUID userId, UUID documentId, String filename, byte[] content, String contentType) {
        String storagePath = generateStoragePath(userId, documentId, filename);

        try {
            Path baseDir = Paths.get(storageProperties.getLocal().getBasePath());
            Path targetPath = baseDir.resolve(storagePath);

            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, content);

            logger.info("Stored file locally at: {}", targetPath.toAbsolutePath());
            return storagePath;
        } catch (IOException e) {
            logger.error("Failed to store file locally", e);
            throw new StorageException("Failed to store file locally: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteFile(String storagePath) {
        try {
            Path baseDir = Paths.get(storageProperties.getLocal().getBasePath());
            Path targetPath = baseDir.resolve(storagePath);

            Files.deleteIfExists(targetPath);
            logger.info("Deleted local file: {}", targetPath.toAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to delete local file", e);
            throw new StorageException("Failed to delete file locally: " + e.getMessage(), e);
        }
    }

    private String generateStoragePath(UUID userId, UUID documentId, String filename) {
        return String.format("%s/%s/%s", userId, documentId, filename);
    }
}
