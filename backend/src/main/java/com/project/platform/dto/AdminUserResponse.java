package com.project.platform.dto;

import java.time.Instant;
import java.util.UUID;

public class AdminUserResponse {

    private UUID id;
    private String fullName;
    private String email;
    private String role;
    private boolean enabled;
    private Instant createdAt;

    public AdminUserResponse(
            UUID id,
            String fullName,
            String email,
            String role,
            boolean enabled,
            Instant createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.enabled = enabled;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public Instant getCreatedAt() { return createdAt; }
}
