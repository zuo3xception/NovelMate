package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.request.*;
import com.myagent.novelmate.application.dto.response.*;
import com.myagent.novelmate.application.service.AuthService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证", description = "用户认证相关接口")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserCreateRequest request) {
        UserResponse user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody UserLoginRequest request) {
        TokenResponse token = authService.login(request);
        return ResponseEntity.ok(token);
    }

    @Operation(summary = "刷新令牌")
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse token = authService.refreshToken(request);
        return ResponseEntity.ok(token);
    }

    @Operation(summary = "忘记密码", description = "发送密码重置邮件，生成重置令牌")
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.email());
        return ResponseEntity.ok(MessageResponse.of("密码重置邮件已发送，请查收"));
    }

    @Operation(summary = "重置密码", description = "使用重置令牌设置新密码")
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.ok(MessageResponse.of("密码重置成功"));
    }

    @Operation(summary = "发送邮箱验证", description = "发送邮箱验证令牌")
    @PostMapping("/send-verification")
    public ResponseEntity<MessageResponse> sendVerification(@Valid @RequestBody SendVerificationRequest request) {
        authService.sendVerification(request.email());
        return ResponseEntity.ok(MessageResponse.of("验证邮件已发送，请查收"));
    }

    @Operation(summary = "验证邮箱", description = "使用验证令牌验证邮箱")
    @PostMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request.token());
        return ResponseEntity.ok(MessageResponse.of("邮箱验证成功"));
    }

    @Operation(summary = "用户登出", description = "使当前令牌失效")
    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        // 从Authorization头中提取token
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }
        authService.logout(token);
        return ResponseEntity.ok(MessageResponse.of("登出成功"));
    }

    @Operation(summary = "获取当前用户信息", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal UserPrincipal principal) {
        UserResponse user = authService.getUserById(principal.getId());
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "更新用户信息", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UserUpdateRequest request) {
        UserResponse user = authService.updateUser(principal.getId(), request);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "修改密码", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        authService.changePassword(principal.getId(), oldPassword, newPassword);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "获取用户设置", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/settings")
    public ResponseEntity<UserSettingResponse> getSettings(@AuthenticationPrincipal UserPrincipal principal) {
        UserSettingResponse settings = authService.getUserSettings(principal.getId());
        return ResponseEntity.ok(settings);
    }

    @Operation(summary = "更新用户设置", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/settings")
    public ResponseEntity<UserSettingResponse> updateSettings(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long defaultLlmId,
            @RequestParam(required = false) Integer autoSaveInterval,
            @RequestParam(required = false) String theme,
            @RequestParam(required = false) String language) {
        UserSettingResponse settings = authService.updateUserSettings(
                principal.getId(), defaultLlmId, autoSaveInterval, theme, language);
        return ResponseEntity.ok(settings);
    }
}