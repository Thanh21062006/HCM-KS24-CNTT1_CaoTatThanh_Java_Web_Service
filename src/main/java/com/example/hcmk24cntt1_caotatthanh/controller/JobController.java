package com.example.hcmk24cntt1_caotatthanh.controller;

import com.example.hcmk24cntt1_caotatthanh.common.ApiResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobResponse;
import com.example.hcmk24cntt1_caotatthanh.service.JobService;
import com.example.hcmk24cntt1_caotatthanh.service.UserLookupService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class JobController {
    private final JobService jobService;
    private final UserLookupService userLookupService;

    public JobController(JobService jobService, UserLookupService userLookupService) {
        this.jobService = jobService;
        this.userLookupService = userLookupService;
    }

    @GetMapping("/api/v1/jobs")
    public ApiResponse<Page<JobResponse>> search(@RequestParam(required = false) String keyword, Pageable pageable) {
        return ApiResponse.ok("Tim kiem viec lam thanh cong", jobService.publicSearch(keyword, pageable));
    }

    @GetMapping("/api/v1/employer/jobs")
    public ApiResponse<Page<JobResponse>> employerJobs(Pageable pageable) {
        return ApiResponse.ok("Lay danh sach tin cua nha tuyen dung thanh cong",
                jobService.employerJobs(userLookupService.currentUser(), pageable));
    }

    @PostMapping("/api/v1/employer/jobs")
    public ResponseEntity<ApiResponse<JobResponse>> create(@Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Dang tin tuyen dung thanh cong",
                jobService.create(userLookupService.currentUser(), request)));
    }

    @PutMapping("/api/v1/employer/jobs/{id}")
    public ApiResponse<JobResponse> update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return ApiResponse.ok("Cap nhat tin tuyen dung thanh cong",
                jobService.update(userLookupService.currentUser(), id, request));
    }

    @DeleteMapping("/api/v1/employer/jobs/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        jobService.delete(userLookupService.currentUser(), id);
        return ResponseEntity.noContent().build();
    }
}
