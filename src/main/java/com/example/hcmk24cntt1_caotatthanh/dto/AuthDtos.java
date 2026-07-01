package com.example.hcmk24cntt1_caotatthanh.dto;

import com.example.hcmk24cntt1_caotatthanh.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record TokenRefreshRequest(@NotBlank String refreshToken) {}
    public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresInSeconds) {}
    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 80) String username,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            @NotBlank String fullName,
            @NotNull Role role,
            String phone
    ) {}
    public record ChangePasswordRequest(@NotBlank String oldPassword, @NotBlank @Size(min = 6) String newPassword) {}
    public record ForgotPasswordRequest(@NotBlank @Email String email) {}
}
