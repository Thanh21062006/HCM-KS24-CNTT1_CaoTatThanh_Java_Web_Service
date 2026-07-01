package com.example.hcmk24cntt1_caotatthanh.repository;

import com.example.hcmk24cntt1_caotatthanh.entity.Job;
import com.example.hcmk24cntt1_caotatthanh.entity.JobApplication;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByCandidateAndJob(User candidate, Job job);
    Page<JobApplication> findByCandidate(User candidate, Pageable pageable);
    Page<JobApplication> findByJobEmployer(User employer, Pageable pageable);
}
