package com.example.hcmk24cntt1_caotatthanh.service;

import com.example.hcmk24cntt1_caotatthanh.dto.AuthDtos.*;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.*;
import com.example.hcmk24cntt1_caotatthanh.exception.BadRequestException;
import com.example.hcmk24cntt1_caotatthanh.exception.ConflictException;
import com.example.hcmk24cntt1_caotatthanh.exception.ForbiddenException;
import com.example.hcmk24cntt1_caotatthanh.exception.NotFoundException;
import com.example.hcmk24cntt1_caotatthanh.repository.RefreshTokenRepository;
import com.example.hcmk24cntt1_caotatthanh.repository.UserRepository;
import com.example.hcmk24cntt1_caotatthanh.security.JwtService;
import com.example.hcmk24cntt1_caotatthanh.security.TokenBlacklistService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;
    private final DtoMapper mapper;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                       AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder,
                       JwtService jwtService, TokenBlacklistService blacklistService, DtoMapper mapper) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.blacklistService = blacklistService;
        this.mapper = mapper;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new BadRequestException("Khong the dang ky tai khoan ADMIN tu public API");
        }
        if (userRepository.existsByUsername(request.username()) || userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Username hoac email da ton tai");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(request.role());
        user.setPhone(request.phone());
        return mapper.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = userRepository.findByUsername(request.username())
                .or(() -> userRepository.findByEmail(request.username()))
                .orElseThrow(() -> new ForbiddenException("Tai khoan khong hop le"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ForbiddenException("Tai khoan dang bi khoa");
        }
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        RefreshToken saved = new RefreshToken();
        saved.setToken(refreshToken);
        saved.setUser(user);
        saved.setExpiresAt(jwtService.extractExpiration(refreshToken));
        refreshTokenRepository.save(saved);
        return new TokenResponse(accessToken, refreshToken, "Bearer", jwtService.getAccessTokenSeconds());
    }

    @Transactional
    public TokenResponse refresh(TokenRefreshRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BadRequestException("Refresh token khong hop le"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Refresh token het han hoac da bi thu hoi");
        }
        String accessToken = jwtService.generateAccessToken(stored.getUser());
        return new TokenResponse(accessToken, stored.getToken(), "Bearer", jwtService.getAccessTokenSeconds());
    }

    @Transactional
    public void logout(String accessToken) {
        blacklistService.revoke(accessToken, jwtService.extractExpiration(accessToken));
    }

    @Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BadRequestException("Mat khau cu khong dung");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        refreshTokenRepository.deleteByUser(user);
        userRepository.save(user);
    }

    public String forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).orElseThrow(() -> new NotFoundException("Email khong ton tai"));
        return "Da ghi nhan yeu cau quen mat khau. Vui long tich hop SMTP de gui email reset.";
    }
}
