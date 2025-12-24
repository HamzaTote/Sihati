package com.sihati.document.dto;

import com.sihati.document.entity.DocumentStatus;

import java.time.Instant;
import java.util.UUID;

public class DocumentUploadResponse {

    private UUID id;
    private String filename;
    private DocumentStatus status;
    private Instant createdAt;

    public DocumentUploadResponse() {
    }

    public DocumentUploadResponse(UUID id, String filename, DocumentStatus status, Instant createdAt) {
        this.id = id;
        this.filename = filename;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public void setStatus(DocumentStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
