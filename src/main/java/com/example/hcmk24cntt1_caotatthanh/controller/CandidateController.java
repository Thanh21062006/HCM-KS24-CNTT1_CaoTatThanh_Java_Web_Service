package com.example.hcmk24cntt1_caotatthanh.controller;

import com.example.hcmk24cntt1_caotatthanh.common.ApiResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.service.FileStorageService;
import com.example.hcmk24cntt1_caotatthanh.service.UserLookupService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/candidate")
public class CandidateController {
    private final FileStorageService fileStorageService;
    private final UserLookupService userLookupService;

    public CandidateController(FileStorageService fileStorageService, UserLookupService userLookupService) {
        this.fileStorageService = fileStorageService;
        this.userLookupService = userLookupService;
    }

    @PostMapping("/cv/upload")
    public ApiResponse<UserResponse> uploadCv(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Tai len CV thanh cong", fileStorageService.uploadCv(userLookupService.currentUser(), file));
    }
}
