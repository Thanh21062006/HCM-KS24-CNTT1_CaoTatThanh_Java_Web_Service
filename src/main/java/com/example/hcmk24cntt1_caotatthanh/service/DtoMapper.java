package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplicationResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.Job;
import com.example.hcmk24cntt1_caotatthanh.entity.JobApplication;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {
    public UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getFullName(),
                user.getRole(), user.getStatus(), user.getPhone(), user.getCvUrl(), user.getPortfolioUrl(), user.getCreatedAt());
    }

    public JobResponse toJobResponse(Job job) {
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getRequirements(),
                job.getLocation(), job.getSalaryMin(), job.getSalaryMax(), job.getDeadline(), job.getStatus(),
                job.getEmployer().getId(), job.getEmployer().getFullName(), job.getCreatedAt());
    }

    public ApplicationResponse toApplicationResponse(JobApplication application) {
        return new ApplicationResponse(application.getId(), application.getJob().getId(), application.getJob().getTitle(),
                application.getCandidate().getId(), application.getCandidate().getFullName(), application.getCoverLetter(),
                application.getCvUrl(), application.getStatus(), application.getEmployerFeedback(),
                application.getAppliedAt(), application.getUpdatedAt());
    }
}
