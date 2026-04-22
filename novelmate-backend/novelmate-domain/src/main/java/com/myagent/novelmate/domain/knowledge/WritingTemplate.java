package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 写作模板实体
 * 用于存储各类写作模板（结构模板、角色模板、节奏模板等）
 */
@Entity
@Table(name = "writing_templates", indexes = {
    @Index(name = "idx_wt_category", columnList = "category"),
    @Index(name = "idx_wt_genre", columnList = "genre"),
    @Index(name = "idx_wt_difficulty", columnList = "difficulty"),
    @Index(name = "idx_wt_public", columnList = "is_public")
})
@Comment("写作模板表 - 存储各类写作模板")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WritingTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("模板ID")
    private Long id;

    @Column(nullable = false, length = 200)
    @Comment("模板名称")
    private String name;

    @Column(nullable = false, length = 50)
    @Comment("模板分类：结构、角色、节奏、场景等")
    private String category;

    @Column(length = 50)
    @Comment("适用题材")
    private String genre;

    @Column(columnDefinition = "TEXT")
    @Comment("模板描述")
    private String description;

    @Column(name = "template_structure", columnDefinition = "TEXT", nullable = false)
    @Comment("模板结构，JSON格式")
    private String templateStructure;

    @Column(name = "usage_guide", columnDefinition = "TEXT")
    @Comment("使用说明")
    private String usageGuide;

    @Column(columnDefinition = "TEXT")
    @Comment("使用示例")
    private String example;

    @Column(columnDefinition = "TEXT")
    @Comment("使用技巧，JSON格式")
    private String tips;

    @Column(length = 20)
    @Comment("难度级别：beginner、intermediate、advanced")
    @Builder.Default
    private String difficulty = "intermediate";

    @Column(name = "estimated_time")
    @Comment("预计使用时长（分钟）")
    private Integer estimatedTime;

    @Column
    @Comment("使用次数/热度")
    @Builder.Default
    private Integer popularity = 0;

    @Column(name = "is_public")
    @Comment("是否公开")
    @Builder.Default
    private Boolean isPublic = true;

    @Column(name = "created_by")
    @Comment("创建者用户ID")
    private Long createdBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}