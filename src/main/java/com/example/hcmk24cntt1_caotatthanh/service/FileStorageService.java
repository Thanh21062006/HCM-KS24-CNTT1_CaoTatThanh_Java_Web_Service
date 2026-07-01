package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import com.example.hcmk24cntt1_caotatthanh.exception.BadRequestException;
import com.example.hcmk24cntt1_caotatthanh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class FileStorageService {
    private final UserRepository userRepository;
    private final DtoMapper mapper;
    private final Path uploadDir;

    public FileStorageService(UserRepository userRepository, DtoMapper mapper,
                              @Value("${app.upload.cv-dir:uploads/cv}") String uploadDir) {
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.uploadDir = Path.of(uploadDir);
    }

    @Transactional
    public UserResponse uploadCv(User candidate, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File CV khong duoc rong");
        }
        String originalFilename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if (!"application/pdf".equalsIgnoreCase(file.getContentType()) && !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Chi chap nhan file PDF");
        }
        try {
            Files.createDirectories(uploadDir);
            String filename = candidate.getId() + "-" + UUID.randomUUID() + ".pdf";
            Path target = uploadDir.resolve(filename).normalize();
            file.transferTo(target);
            candidate.setCvUrl("/files/cv/" + filename);
            return mapper.toUserResponse(userRepository.save(candidate));
        } catch (IOException ex) {
            throw new BadRequestException("Khong the luu file CV");
        }
    }
}
