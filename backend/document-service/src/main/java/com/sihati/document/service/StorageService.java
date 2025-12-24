package com.sihati.document.service;

import java.util.UUID;

public interface StorageService {

    /**
     * Uploads a file to storage.
     *
     * @param userId      the user's ID
     * @param documentId  the document's ID
     * @param filename    the original filename
     * @param content     the file content as bytes
     * @param contentType the MIME type of the file
     * @return the storage path where the file was stored
     */
    String uploadFile(UUID userId, UUID documentId, String filename, byte[] content, String contentType);

    /**
     * Deletes a file from storage.
     *
     * @param storagePath the path of the file to delete
     */
    void deleteFile(String storagePath);
}
