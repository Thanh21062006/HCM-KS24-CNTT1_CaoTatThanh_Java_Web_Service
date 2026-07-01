package com.example.hcmk24cntt1_caotatthanh.controller;

import com.example.hcmk24cntt1_caotatthanh.common.ApiResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplyRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplicationResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.UpdateApplicationRequest;
import com.example.hcmk24cntt1_caotatthanh.service.ApplicationService;
import com.example.hcmk24cntt1_caotatthanh.service.UserLookupService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ApplicationController {
    private final ApplicationService applicationService;
    private final UserLookupService userLookupService;

    public ApplicationController(ApplicationService applicationService, UserLookupService userLookupService) {
        this.applicationService = applicationService;
        this.userLookupService = userLookupService;
    }

    @PostMapping("/api/v1/candidate/applications")
    public ResponseEntity<ApiResponse<ApplicationResponse>> apply(@Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Nop ho so thanh cong", applicationService.apply(userLookupService.currentUser(), request)));
    }

    @GetMapping("/api/v1/candidate/applications")
    public ApiResponse<Page<ApplicationResponse>> myApplications(Pageable pageable) {
        return ApiResponse.ok("Lay danh sach ho so da nop thanh cong",
                applicationService.candidateApplications(userLookupService.currentUser(), pageable));
    }

    @GetMapping("/api/v1/employer/applications")
    public ApiResponse<Page<ApplicationResponse>> employerApplications(Pageable pageable) {
        return ApiResponse.ok("Lay danh sach ung vien thanh cong",
                applicationService.employerApplications(userLookupService.currentUser(), pageable));
    }

    @PutMapping("/api/v1/employer/applications/{id}")
    public ApiResponse<ApplicationResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateApplicationRequest request) {
        return ApiResponse.ok("Cap nhat trang thai ho so thanh cong",
                applicationService.updateByEmployer(userLookupService.currentUser(), id, request));
    }
}
