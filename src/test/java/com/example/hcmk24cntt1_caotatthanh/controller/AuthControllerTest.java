package com.example.hcmk24cntt1_caotatthanh.controller;

import com.example.hcmk24cntt1_caotatthanh.dto.AuthDtos.*;
import com.example.hcmk24cntt1_caotatthanh.dto.UserDtos.UserResponse;
import com.example.hcmk24cntt1_caotatthanh.entity.Role;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import com.example.hcmk24cntt1_caotatthanh.entity.UserStatus;
import com.example.hcmk24cntt1_caotatthanh.service.AuthService;
import com.example.hcmk24cntt1_caotatthanh.service.UserLookupService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    AuthService authService;
    @Mock
    UserLookupService userLookupService;

    MockMvc mockMvc;
    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService, userLookupService)).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void registerReturnsCreated() throws Exception {
        when(authService.register(any(RegisterRequest.class))).thenReturn(new UserResponse(
                1L, "candidate", "candidate@example.com", "Candidate", Role.CANDIDATE,
                UserStatus.ACTIVE, null, null, null, Instant.now()));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new RegisterRequest("candidate", "candidate@example.com", "123456", "Candidate", Role.CANDIDATE, null))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void loginReturnsTokens() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(new TokenResponse("access", "refresh", "Bearer", 1800));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new LoginRequest("candidate", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("access"));
    }

    @Test
    void refreshReturnsNewAccessToken() throws Exception {
        when(authService.refresh(any(TokenRefreshRequest.class))).thenReturn(new TokenResponse("new-access", "refresh", "Bearer", 1800));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new TokenRefreshRequest("refresh"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("new-access"));
    }

    @Test
    void logoutRevokesBearerToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer access-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Dang xuat thanh cong"));

        verify(authService).logout("access-token");
    }

    @Test
    void changePasswordUsesCurrentUser() throws Exception {
        User user = new User();
        user.setId(1L);
        when(userLookupService.currentUser()).thenReturn(user);

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new ChangePasswordRequest("123456", "abcdef"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Doi mat khau thanh cong"));

        verify(authService).changePassword(any(User.class), any(ChangePasswordRequest.class));
    }

    private String json(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }
}
