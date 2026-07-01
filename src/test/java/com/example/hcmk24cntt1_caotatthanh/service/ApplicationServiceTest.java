package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplyRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplicationResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.UpdateApplicationRequest;
import com.example.hcmk24cntt1_caotatthanh.entity.*;
import com.example.hcmk24cntt1_caotatthanh.exception.ConflictException;
import com.example.hcmk24cntt1_caotatthanh.exception.ForbiddenException;
import com.example.hcmk24cntt1_caotatthanh.repository.JobApplicationRepository;
import com.example.hcmk24cntt1_caotatthanh.repository.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {
    @Mock
    JobApplicationRepository applicationRepository;
    @Mock
    JobRepository jobRepository;

    ApplicationService service;
    User candidate;
    User employer;
    Job openJob;

    @BeforeEach
    void setUp() {
        service = new ApplicationService(applicationRepository, jobRepository, new DtoMapper());
        candidate = user(1L, "candidate", Role.CANDIDATE);
        employer = user(2L, "employer", Role.EMPLOYER);
        openJob = job(10L, employer, JobStatus.OPEN, LocalDate.now().plusDays(5));
    }

    @Test
    void applyCreatesPendingApplication() {
        when(jobRepository.findById(10L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByCandidateAndJob(candidate, openJob)).thenReturn(false);
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(invocation -> {
            JobApplication application = invocation.getArgument(0);
            application.setId(99L);
            return application;
        });

        ApplicationResponse response = service.apply(candidate, new ApplyRequest(10L, "Hello", "cv.pdf"));

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.status()).isEqualTo(ApplicationStatus.PENDING);
        verify(applicationRepository).save(any(JobApplication.class));
    }

    @Test
    void applyRejectsClosedJob() {
        openJob.setStatus(JobStatus.CLOSED);
        when(jobRepository.findById(10L)).thenReturn(Optional.of(openJob));

        assertThatThrownBy(() -> service.apply(candidate, new ApplyRequest(10L, "Hello", "cv.pdf")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void applyRejectsDuplicateApplication() {
        when(jobRepository.findById(10L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByCandidateAndJob(candidate, openJob)).thenReturn(true);

        assertThatThrownBy(() -> service.apply(candidate, new ApplyRequest(10L, "Hello", "cv.pdf")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void employerCanUpdateOwnedApplicationStatus() {
        JobApplication application = application(55L, candidate, openJob);
        when(applicationRepository.findById(55L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);

        ApplicationResponse response = service.updateByEmployer(employer, 55L,
                new UpdateApplicationRequest(ApplicationStatus.INTERVIEWING, "Phong van vong 1"));

        assertThat(response.status()).isEqualTo(ApplicationStatus.INTERVIEWING);
        assertThat(response.employerFeedback()).isEqualTo("Phong van vong 1");
    }

    @Test
    void employerCannotUpdateOtherEmployerApplication() {
        User otherEmployer = user(3L, "other", Role.EMPLOYER);
        JobApplication application = application(55L, candidate, openJob);
        when(applicationRepository.findById(55L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> service.updateByEmployer(otherEmployer, 55L,
                new UpdateApplicationRequest(ApplicationStatus.REJECTED, "No")))
                .isInstanceOf(ForbiddenException.class);
    }

    private User user(Long id, String username, Role role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setFullName(username);
        user.setEmail(username + "@example.com");
        user.setRole(role);
        return user;
    }

    private Job job(Long id, User employer, JobStatus status, LocalDate deadline) {
        Job job = new Job();
        job.setId(id);
        job.setTitle("Java Developer");
        job.setDescription("Build APIs");
        job.setEmployer(employer);
        job.setStatus(status);
        job.setDeadline(deadline);
        return job;
    }

    private JobApplication application(Long id, User candidate, Job job) {
        JobApplication application = new JobApplication();
        application.setId(id);
        application.setCandidate(candidate);
        application.setJob(job);
        application.setCvUrl("cv.pdf");
        application.setStatus(ApplicationStatus.PENDING);
        return application;
    }
}
