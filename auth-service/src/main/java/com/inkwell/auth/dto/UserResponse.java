package com.inkwell.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Safe user response payload")
public class UserResponse {

    @Schema(description = "Unique user identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;

    @Schema(description = "Unique username", example = "johndoe")
    private String username;

    @Schema(description = "Email address of the user", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Full name of the user", example = "John Doe")
    private String fullName;

    @Schema(description = "Role assigned to the user", example = "READER")
    private String role;

    @Schema(description = "Short biography or profile summary", example = "A passionate writer.")
    private String bio;

    @Schema(description = "Avatar image URL", example = "https://example.com/avatar.png")
    private String avatarUrl;

    @Schema(description = "Authentication provider", example = "LOCAL")
    private String provider;

    @Schema(description = "Whether the account is active", example = "true")
    private boolean active;

    @Schema(description = "Timestamp when the user was created")
    private Instant createdAt;

    @Schema(description = "Timestamp when the user was last updated")
    private Instant updatedAt;

    public UserResponse() {}

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
