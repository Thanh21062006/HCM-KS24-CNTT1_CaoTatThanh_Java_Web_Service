package com.example.hcmk24cntt1_caotatthanh.dto;

import com.example.hcmk24cntt1_caotatthanh.entity.Role;
import com.example.hcmk24cntt1_caotatthanh.entity.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class UserDtos {
    private UserDtos() {}

    public record UserResponse(Long id, String username, String email, String fullName, Role role,
                               UserStatus status, String phone, String cvUrl, String portfolioUrl, Instant createdAt) {}
    public record UpdateUserRequest(@NotBlank String fullName, @Email String email, String phone, UserStatus status) {}
}
