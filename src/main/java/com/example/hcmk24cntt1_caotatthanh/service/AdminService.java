package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.ApproveJobRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.JobDtos.JobResponse;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UpdateUserRequest;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.Job;
import com.example.hcmk24cntt1_caotatthanh.entity.JobStatus;
import com.example.hcmk24cntt1_caotatthanh.entity.Role;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import com.example.hcmk24cntt1_caotatthanh.exception.BadRequestException;
import com.example.hcmk24cntt1_caotatthanh.exception.NotFoundException;
import com.example.hcmk24cntt1_caotatthanh.repository.JobRepository;
import com.example.hcmk24cntt1_caotatthanh.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final DtoMapper mapper;

    public AdminService(UserRepository userRepository, JobRepository jobRepository, DtoMapper mapper) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.mapper = mapper;
    }

    public Page<UserResponse> searchUsers(Role role, String keyword, Pageable pageable) {
        String safeKeyword = keyword == null ? "" : keyword;
        Page<User> users = role == null
                ? userRepository.findAll(pageable)
                : userRepository.findByRoleAndUsernameContainingIgnoreCaseOrRoleAndEmailContainingIgnoreCase(
                        role, safeKeyword, role, safeKeyword, pageable);
        return users.map(mapper::toUserResponse);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay nguoi dung"));
        user.setFullName(request.fullName());
        if (request.email() != null) user.setEmail(request.email());
        user.setPhone(request.phone());
        if (request.status() != null) user.setStatus(request.status());
        return mapper.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("Khong tim thay nguoi dung");
        }
        userRepository.deleteById(id);
    }

    public Page<JobResponse> pendingJobs(Pageable pageable) {
        return jobRepository.findByStatusAndTitleContainingIgnoreCase(JobStatus.PENDING, "", pageable)
                .map(mapper::toJobResponse);
    }

    @Transactional
    public JobResponse approveJob(Long id, ApproveJobRequest request) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay tin tuyen dung"));
        if (request.status() != JobStatus.OPEN && request.status() != JobStatus.REJECTED && request.status() != JobStatus.CLOSED) {
            throw new BadRequestException("Trang thai duyet tin khong hop le");
        }
        job.setStatus(request.status());
        return mapper.toJobResponse(jobRepository.save(job));
    }
}
