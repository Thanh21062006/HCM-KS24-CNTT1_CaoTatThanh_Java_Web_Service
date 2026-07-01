package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplyRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplicationResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.UpdateApplicationRequest;
import com.example.hcmk24cntt1_caotatthanh.entity.*;
import com.example.hcmk24cntt1_caotatthanh.exception.ConflictException;
import com.example.hcmk24cntt1_caotatthanh.exception.ForbiddenException;
import com.example.hcmk24cntt1_caotatthanh.exception.NotFoundException;
import com.example.hcmk24cntt1_caotatthanh.repository.JobApplicationRepository;
import com.example.hcmk24cntt1_caotatthanh.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Service
public class ApplicationService {
    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final DtoMapper mapper;

    public ApplicationService(JobApplicationRepository applicationRepository, JobRepository jobRepository, DtoMapper mapper) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ApplicationResponse apply(User candidate, ApplyRequest request) {
        Job job = jobRepository.findById(request.jobId()).orElseThrow(() -> new NotFoundException("Khong tim thay viec lam"));
        boolean closedByDeadline = job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now());
        if (job.getStatus() != JobStatus.OPEN || closedByDeadline) {
            throw new ConflictException("Tin tuyen dung da dong hoac het han");
        }
        if (applicationRepository.existsByCandidateAndJob(candidate, job)) {
            throw new ConflictException("Ban da nop ho so cho viec lam nay");
        }
        JobApplication application = new JobApplication();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setCoverLetter(request.coverLetter());
        application.setCvUrl(request.cvUrl());
        application.setStatus(ApplicationStatus.PENDING);
        return mapper.toApplicationResponse(applicationRepository.save(application));
    }

    public Page<ApplicationResponse> candidateApplications(User candidate, Pageable pageable) {
        return applicationRepository.findByCandidate(candidate, pageable).map(mapper::toApplicationResponse);
    }

    public Page<ApplicationResponse> employerApplications(User employer, Pageable pageable) {
        return applicationRepository.findByJobEmployer(employer, pageable).map(mapper::toApplicationResponse);
    }

    @Transactional
    public ApplicationResponse updateByEmployer(User employer, Long id, UpdateApplicationRequest request) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Khong tim thay ho so ung tuyen"));
        if (!application.getJob().getEmployer().getId().equals(employer.getId())) {
            throw new ForbiddenException("Khong co quyen cap nhat ho so nay");
        }
        application.setStatus(request.status());
        application.setEmployerFeedback(request.employerFeedback());
        application.setUpdatedAt(Instant.now());
        return mapper.toApplicationResponse(applicationRepository.save(application));
    }
}
