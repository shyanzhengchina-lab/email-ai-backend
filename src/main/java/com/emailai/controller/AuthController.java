package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import com.emailai.dto.AuthResponse;
import com.emailai.dto.LoginRequest;
import com.emailai.dto.RegisterRequest;
import com.emailai.dto.RefreshTokenRequest;
import com.emailai.dto.PasswordResetRequest;
import com.emailai.dto.PasswordResetConfirmRequest;
import com.emailai.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse response = authService.register(request);
            return ApiResponse.success("注册成功", response);
        } catch (Exception e) {
            return ApiResponse.error("注册失败: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ApiResponse.success("登录成功", response);
        } catch (Exception e) {
            return ApiResponse.error("登录失败: " + e.getMessage());
        }
    }

    @GetMapping("/verify-email")
    public ApiResponse<String> verifyEmail(@RequestParam String token) {
        try {
            authService.verifyEmail(token);
            return ApiResponse.success("邮箱验证成功", null);
        } catch (Exception e) {
            return ApiResponse.error("邮箱验证失败: " + e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse response = authService.refreshToken(request.getRefreshToken());
            return ApiResponse.success("Token 刷新成功", response);
        } catch (Exception e) {
            return ApiResponse.error("Token 刷新失败: " + e.getMessage());
        }
    }

    @PostMapping("/password-reset/request")
    public ApiResponse<String> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        try {
            authService.requestPasswordReset(request.getEmail());
            return ApiResponse.success("密码重置邮件已发送", null);
        } catch (Exception e) {
            return ApiResponse.error("请求失败: " + e.getMessage());
        }
    }

    @PostMapping("/password-reset/confirm")
    public ApiResponse<String> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        try {
            authService.resetPassword(request.getToken(), request.getNewPassword());
            return ApiResponse.success("密码重置成功", null);
        } catch (Exception e) {
            return ApiResponse.error("密码重置失败: " + e.getMessage());
        }
    }
}
