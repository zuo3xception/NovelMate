package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.request.*;
import com.myagent.novelmate.application.dto.response.*;
import com.myagent.novelmate.common.exception.AuthenticationException;
import com.myagent.novelmate.common.exception.DuplicateResourceException;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.user.*;
import com.myagent.novelmate.infrastructure.repository.*;
import com.myagent.novelmate.infrastructure.security.JwtTokenProvider;
import com.myagent.novelmate.infrastructure.security.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final UserSettingRepository userSettingRepository;
    private final WritingGoalRepository writingGoalRepository;
    private final LLMConfigRepository llmConfigRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        return UserResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + username));
        return UserResponse.fromEntity(user);
    }

    public UserResponse register(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("用户名已存在: " + request.username());
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("邮箱已注册: " + request.email());
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .active(true)
                .build();

        user = userRepository.save(user);

        UserSetting settings = UserSetting.builder()
                .user(user)
                .autoSaveInterval(30)
                .theme("light")
                .language("zh-CN")
                .build();
        userSettingRepository.save(settings);

        log.info("User registered: {}", user.getUsername());
        return UserResponse.fromEntity(user);
    }

    public TokenResponse login(UserLoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new AuthenticationException("用户不存在: " + request.username()));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AuthenticationException("密码错误");
        }

        if (!user.getActive()) {
            throw new AuthenticationException("账户已被禁用");
        }

        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId(), user.getUsername(), user.getRole());

        log.info("User logged in: {}", user.getUsername());
        return new TokenResponse(accessToken, refreshToken);
    }

    public TokenResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new AuthenticationException("无效的刷新令牌");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new AuthenticationException("不是刷新令牌");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        var role = jwtTokenProvider.getRoleFromToken(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException("用户不存在"));

        if (!user.getActive()) {
            throw new AuthenticationException("账户已被禁用");
        }

        String newAccessToken = jwtTokenProvider.createAccessToken(userId, username, role);
        String newRefreshToken = jwtTokenProvider.createRefreshToken(userId, username, role);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }

    public UserResponse updateUser(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (request.nickname() != null) {
            user.setNickname(request.nickname());
        }
        if (request.avatar() != null) {
            user.setAvatar(request.avatar());
        }
        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new DuplicateResourceException("邮箱已被使用");
            }
            user.setEmail(request.email());
        }

        user = userRepository.save(user);
        log.info("User updated: {}", user.getUsername());
        return UserResponse.fromEntity(user);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new AuthenticationException("原密码错误");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password changed for user: {}", user.getUsername());
    }

    @Transactional(readOnly = true)
    public UserSettingResponse getUserSettings(Long userId) {
        UserSetting settings = userSettingRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户设置不存在"));
        return UserSettingResponse.fromEntity(settings);
    }

    public UserSettingResponse updateUserSettings(Long userId, Long defaultLlmId, Integer autoSaveInterval, String theme, String language) {
        UserSetting settings = userSettingRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户设置不存在"));

        if (defaultLlmId != null) {
            settings.setDefaultLlmId(defaultLlmId);
        }
        if (autoSaveInterval != null) {
            settings.setAutoSaveInterval(autoSaveInterval);
        }
        if (theme != null) {
            settings.setTheme(theme);
        }
        if (language != null) {
            settings.setLanguage(language);
        }

        settings = userSettingRepository.save(settings);
        return UserSettingResponse.fromEntity(settings);
    }

    @Transactional(readOnly = true)
    public List<WritingGoalResponse> getWritingGoals(Long userId) {
        return writingGoalRepository.findByUserIdOrderByStartDateDesc(userId).stream()
                .map(WritingGoalResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public WritingGoalResponse createWritingGoal(Long userId, WritingGoalCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        WritingGoal goal = WritingGoal.builder()
                .user(user)
                .goalType(GoalType.valueOf(request.goalType().toUpperCase()))
                .wordCount(request.wordCount())
                .startDate(request.startDate() != null ? LocalDate.parse(request.startDate()) : LocalDate.now())
                .endDate(request.endDate() != null ? LocalDate.parse(request.endDate()) : null)
                .active(true)
                .build();

        goal = writingGoalRepository.save(goal);
        log.info("Writing goal created for user: {}", userId);
        return WritingGoalResponse.fromEntity(goal);
    }

    public void deleteWritingGoal(Long userId, Long goalId) {
        WritingGoal goal = writingGoalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("目标不存在"));

        if (!goal.getUser().getId().equals(userId)) {
            throw new AuthenticationException("无权删除此目标");
        }

        writingGoalRepository.delete(goal);
        log.info("Writing goal deleted: {}", goalId);
    }

    @Transactional(readOnly = true)
    public List<LLMConfigResponse> getLLMConfigs(Long userId) {
        return llmConfigRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(LLMConfigResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public LLMConfigResponse createLLMConfig(Long userId, LLMConfigCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (Boolean.TRUE.equals(request.isDefault())) {
            llmConfigRepository.unsetAllDefaults(userId);
        }

        LLMConfig config = LLMConfig.builder()
                .user(user)
                .provider(LLMProvider.valueOf(request.provider().toUpperCase()))
                .modelName(request.modelName())
                .apiKeyEncrypted(request.apiKey())
                .apiBase(request.apiBase())
                .isDefault(request.isDefault() != null ? request.isDefault() : false)
                .configJson(request.configJson())
                .build();

        config = llmConfigRepository.save(config);
        log.info("LLM config created for user: {}", userId);
        return LLMConfigResponse.fromEntity(config);
    }

    public void deleteLLMConfig(Long userId, Long configId) {
        LLMConfig config = llmConfigRepository.findByIdAndUserId(configId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("配置不存在"));

        llmConfigRepository.delete(config);
        log.info("LLM config deleted: {}", configId);
    }

    public LLMConfigResponse setDefaultLLMConfig(Long userId, Long configId) {
        LLMConfig config = llmConfigRepository.findByIdAndUserId(configId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("配置不存在"));

        llmConfigRepository.unsetAllDefaults(userId);
        config.setIsDefault(true);
        config = llmConfigRepository.save(config);

        return LLMConfigResponse.fromEntity(config);
    }

    /**
     * 发送密码重置邮件
     * 生成重置令牌并记录日志（实际应用中会发送邮件）
     */
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("邮箱未注册: " + email));

        // 生成重置令牌
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        // 设置过期时间为1小时后
        user.setResetTokenExpiry(Instant.now().plus(1, ChronoUnit.HOURS));
        userRepository.save(user);

        // 实际应用中这里会发送邮件
        // 这里仅记录日志用于演示
        log.info("Password reset token generated for email: {}, token: {}", email, resetToken);
    }

    /**
     * 重置密码
     * 验证重置令牌并更新密码
     */
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new AuthenticationException("无效的重置令牌"));

        // 检查令牌是否过期
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(Instant.now())) {
            throw new AuthenticationException("重置令牌已过期");
        }

        // 更新密码并清除重置令牌
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        log.info("Password reset successfully for user: {}", user.getUsername());
    }

    /**
     * 发送邮箱验证令牌
     * 生成验证令牌并记录日志（实际应用中会发送邮件）
     */
    public void sendVerification(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("邮箱未注册: " + email));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new DuplicateResourceException("邮箱已验证");
        }

        // 生成验证令牌
        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        userRepository.save(user);

        // 实际应用中这里会发送邮件
        // 这里仅记录日志用于演示
        log.info("Verification token generated for email: {}, token: {}", email, verificationToken);
    }

    /**
     * 验证邮箱
     * 验证令牌并标记邮箱为已验证
     */
    public void verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new AuthenticationException("无效的验证令牌"));

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        log.info("Email verified successfully for user: {}", user.getUsername());
    }

    /**
     * 用户登出
     * JWT是无状态的，服务端不维护会话状态
     * 实际的登出由客户端删除令牌实现
     * 如需服务端令牌失效，可实现令牌黑名单机制
     */
    public void logout(String token) {
        // JWT是无状态的，服务端默认不维护会话状态
        // 如需实现令牌黑名单，可在此处将令牌加入黑名单（通常使用Redis）
        // 这里仅记录日志
        log.info("User logged out, token: {}...", token != null && token.length() > 20 ? token.substring(0, 20) + "..." : "null");
    }
}