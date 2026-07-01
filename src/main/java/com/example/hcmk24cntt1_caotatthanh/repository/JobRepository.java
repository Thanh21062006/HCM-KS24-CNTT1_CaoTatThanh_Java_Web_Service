package com.example.hcmk24cntt1_caotatthanh.repository;

import com.example.hcmk24cntt1_caotatthanh.entity.Job;
import com.example.hcmk24cntt1_caotatthanh.entity.JobStatus;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
    Page<Job> findByStatusAndTitleContainingIgnoreCase(JobStatus status, String keyword, Pageable pageable);
    Page<Job> findByEmployer(User employer, Pageable pageable);
}
