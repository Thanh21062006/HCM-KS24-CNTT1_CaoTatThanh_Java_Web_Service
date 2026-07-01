package com.example.hcmk24cntt1_caotatthanh.dto;

import com.example.hcmk24cntt1_caotatthanh.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class ApplicationDtos {
    private ApplicationDtos() {}

    public record ApplyRequest(@NotNull Long jobId, String coverLetter, @NotBlank String cvUrl) {}
    public record UpdateApplicationRequest(@NotNull ApplicationStatus status, String employerFeedback) {}
    public record ApplicationResponse(Long id, Long jobId, String jobTitle, Long candidateId, String candidateName,
                                      String coverLetter, String cvUrl, ApplicationStatus status,
                                      String employerFeedback, Instant appliedAt, Instant updatedAt) {}
}
