package com.sihati.document.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record BulkDeleteRequest(
    @NotEmpty(message = "Document IDs list cannot be empty")
    List<UUID> documentIds
) {}
