package com.sihati.document.service;

import com.sihati.document.config.SupabaseConfig;
import com.sihati.document.exception.StorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
@ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "supabase")
public class SupabaseStorageService implements StorageService {

    private static final Logger logger = LoggerFactory.getLogger(SupabaseStorageService.class);

    private final SupabaseConfig supabaseConfig;
    private final RestTemplate restTemplate;

    public SupabaseStorageService(SupabaseConfig supabaseConfig, RestTemplate restTemplate) {
        this.supabaseConfig = supabaseConfig;
        this.restTemplate = restTemplate;
    }

    @Override
    public String uploadFile(UUID userId, UUID documentId, String filename, byte[] content, String contentType) {
        String storagePath = generateStoragePath(userId, documentId, filename);
        String uploadUrl = buildUploadUrl(storagePath);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.set("Authorization", "Bearer " + supabaseConfig.getServiceKey());
        headers.set("x-upsert", "true");

        HttpEntity<byte[]> requestEntity = new HttpEntity<>(content, headers);

        try {
            logger.debug("Uploading file to Supabase Storage: {}", storagePath);
            ResponseEntity<String> response = restTemplate.exchange(
                    uploadUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("File uploaded successfully to: {}", storagePath);
                return storagePath;
            } else {
                logger.error("Failed to upload file. Status: {}", response.getStatusCode());
                throw new StorageException("Failed to upload file to storage");
            }
        } catch (RestClientException e) {
            logger.error("Error uploading file to Supabase Storage", e);
            throw new StorageException("Failed to upload file to storage: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String storagePath) {
        String deleteUrl = buildUploadUrl(storagePath);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + supabaseConfig.getServiceKey());

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        try {
            logger.debug("Deleting file from Supabase Storage: {}", storagePath);
            restTemplate.exchange(deleteUrl, HttpMethod.DELETE, requestEntity, Void.class);
            logger.info("File deleted successfully: {}", storagePath);
        } catch (RestClientException e) {
            logger.error("Error deleting file from Supabase Storage", e);
            throw new StorageException("Failed to delete file from storage: " + e.getMessage());
        }
    }

    private String generateStoragePath(UUID userId, UUID documentId, String filename) {
        return String.format("%s/%s/%s", userId, documentId, filename);
    }

    private String buildUploadUrl(String storagePath) {
        return String.format("%s/storage/v1/object/%s/%s",
                supabaseConfig.getUrl(),
                supabaseConfig.getStorage().getBucket(),
                storagePath);
    }
}
