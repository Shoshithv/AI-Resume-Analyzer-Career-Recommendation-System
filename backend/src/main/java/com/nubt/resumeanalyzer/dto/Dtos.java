package com.nubt.resumeanalyzer.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {
    public record RegisterRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Email format is invalid") String email,
            @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Email format is invalid") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record AuthResponse(String token, Long userId, String role) {}

    public record ProfileResponse(Long id, String fullName, String email, String role,
                                  String educationLevel, String interests, String preferredRoles) {}

    public record ProfileUpdateRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @Size(max = 50) String educationLevel,
            @Size(max = 255) String interests,
            @Size(max = 255) String preferredRoles) {}

    public record JobRoleRequest(
            @NotBlank(message = "Title is required") @Size(max = 100) String title,
            String description,
            String industry,
            @NotEmpty(message = "At least one required skill is needed") List<String> skills) {}

    public record JobRoleResponse(Long id, String title, String description, String industry, List<String> skills) {}

    public record ResumeSummary(Long id, String fileName, LocalDateTime uploadedAt) {}

    public record ResumeDetail(Long id, String fileName, LocalDateTime uploadedAt, String extractedText) {}
}
