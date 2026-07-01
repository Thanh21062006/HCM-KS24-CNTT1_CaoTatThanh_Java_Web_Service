package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.Job;
import com.example.hcmk24cntt1_caotatthanh.entity.JobStatus;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import com.example.hcmk24cntt1_caotatthanh.exception.ForbiddenException;
import com.example.hcmk24cntt1_caotatthanh.exception.NotFoundException;
import com.example.hcmk24cntt1_caotatthanh.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {
    private final JobRepository jobRepository;
    private final DtoMapper mapper;

    public JobService(JobRepository jobRepository, DtoMapper mapper) {
        this.jobRepository = jobRepository;
        this.mapper = mapper;
    }

    @Transactional
    public JobResponse create(User employer, JobRequest request) {
        Job job = new Job();
        apply(job, request);
        job.setEmployer(employer);
        job.setStatus(JobStatus.PENDING);
        return mapper.toJobResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(User employer, Long id, JobRequest request) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay tin tuyen dung"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ForbiddenException("Khong co quyen sua tin nay");
        }
        apply(job, request);
        return mapper.toJobResponse(jobRepository.save(job));
    }

    public Page<JobResponse> publicSearch(String keyword, Pageable pageable) {
        return jobRepository.findByStatusAndTitleContainingIgnoreCase(JobStatus.OPEN, keyword == null ? "" : keyword, pageable)
                .map(mapper::toJobResponse);
    }

    public Page<JobResponse> employerJobs(User employer, Pageable pageable) {
        return jobRepository.findByEmployer(employer, pageable).map(mapper::toJobResponse);
    }

    @Transactional
    public void delete(User employer, Long id) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay tin tuyen dung"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ForbiddenException("Khong co quyen xoa tin nay");
        }
        jobRepository.delete(job);
    }

    private void apply(Job job, JobRequest request) {
        job.setTitle(request.title());
        job.setDescription(request.description());
        job.setRequirements(request.requirements());
        job.setLocation(request.location());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setDeadline(request.deadline());
    }
}
