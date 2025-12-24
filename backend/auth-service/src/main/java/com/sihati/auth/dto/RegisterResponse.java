package com.sihati.auth.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for user registration response.
 * Does not include password or sensitive information.
 */
public class RegisterResponse {

    private UUID id;
    private String email;
    private String name;
    private Instant createdAt;

    public RegisterResponse() {
    }

    public RegisterResponse(UUID id, String email, String name, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
