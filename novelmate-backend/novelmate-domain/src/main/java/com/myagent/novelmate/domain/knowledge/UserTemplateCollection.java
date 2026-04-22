package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 用户模板收藏实体
 * 用于存储用户收藏的写作模板
 */
@Entity
@Table(name = "user_template_collections", indexes = {
    @Index(name = "idx_utc_user_id", columnList = "user_id"),
    @Index(name = "idx_utc_template_id", columnList = "template_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_template", columnNames = {"user_id", "template_id"})
})
@Comment("用户模板收藏表 - 存储用户收藏的写作模板")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTemplateCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("收藏ID")
    private Long id;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(name = "template_id", nullable = false)
    @Comment("模板ID")
    private Long templateId;

    @Column(columnDefinition = "TEXT")
    @Comment("个人笔记")
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}