package com.example.hcmk24cntt1_caotatthanh.dto;

import com.example.hcmk24cntt1_caotatthanh.entity.JobStatus;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class JobDtos {
    private JobDtos() {}

    public record JobRequest(@NotBlank String title, @NotBlank String description, String requirements,
                             String location, BigDecimal salaryMin, BigDecimal salaryMax, LocalDate deadline) {}
    public record JobResponse(Long id, String title, String description, String requirements, String location,
                              BigDecimal salaryMin, BigDecimal salaryMax, LocalDate deadline, JobStatus status,
                              Long employerId, String employerName, Instant createdAt) {}
    public record ApproveJobRequest(JobStatus status) {}
}
