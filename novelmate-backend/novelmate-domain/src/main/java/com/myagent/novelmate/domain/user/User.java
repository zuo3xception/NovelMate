package com.myagent.novelmate.domain.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体
 * <p>
 * 表示系统中的用户账户，包含用户的基本信息、设置和关联数据。
 * 用户可以拥有多个小说项目、写作目标和LLM配置。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Entity
@Table(name = "users")
@Comment("用户表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("用户ID")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    @Comment("用户名，用于登录的唯一标识")
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    @Comment("电子邮箱，用于通知和找回密码")
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    @Comment("密码哈希值，BCrypt加密存储")
    private String passwordHash;

    @Column(length = 50)
    @Comment("用户昵称，显示名称")
    private String nickname;

    @Column(length = 255)
    @Comment("头像图片URL")
    private String avatar;

    @Column(name = "is_active", nullable = false)
    @Comment("账户激活状态：true-正常，false-禁用")
    @Builder.Default
    private Boolean active = true;

    @Column(name = "email_verified", nullable = false)
    @Comment("邮箱验证状态：true-已验证，false-未验证")
    @Builder.Default
    private Boolean emailVerified = false;

    @Column(name = "verification_token", length = 100)
    @Comment("邮箱验证令牌")
    private String verificationToken;

    @Column(name = "reset_token", length = 100)
    @Comment("密码重置令牌")
    private String resetToken;

    @Column(name = "reset_token_expiry")
    @Comment("密码重置令牌过期时间")
    private Instant resetTokenExpiry;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Comment("用户角色：USER-普通用户，ADMIN-管理员")
    @Builder.Default
    private UserRole role = UserRole.USER;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserSetting settings;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<WritingGoal> writingGoals = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<LLMConfig> llmConfigs = new ArrayList<>();
}