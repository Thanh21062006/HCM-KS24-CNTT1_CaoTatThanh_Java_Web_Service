package com.example.hcmk24cntt1_caotatthanh.controller;

import com.example.hcmk24cntt1_caotatthanh.common.ApiResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.ApproveJobRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UpdateUserRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.Role;
import com.example.hcmk24cntt1_caotatthanh.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ApiResponse<Page<UserResponse>> users(@RequestParam(required = false) Role role,
                                                 @RequestParam(required = false) String keyword,
                                                 Pageable pageable) {
        return ApiResponse.ok("Lay danh sach nguoi dung thanh cong", adminService.searchUsers(role, keyword, pageable));
    }

    @PutMapping("/users/{id}")
    public ApiResponse<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.ok("Cap nhat nguoi dung thanh cong", adminService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/jobs/pending")
    public ApiResponse<Page<JobResponse>> pendingJobs(Pageable pageable) {
        return ApiResponse.ok("Lay danh sach tin cho duyet thanh cong", adminService.pendingJobs(pageable));
    }

    @PutMapping("/jobs/{id}/approval")
    public ApiResponse<JobResponse> approveJob(@PathVariable Long id, @RequestBody ApproveJobRequest request) {
        return ApiResponse.ok("Cap nhat trang thai tin thanh cong", adminService.approveJob(id, request));
    }
}
