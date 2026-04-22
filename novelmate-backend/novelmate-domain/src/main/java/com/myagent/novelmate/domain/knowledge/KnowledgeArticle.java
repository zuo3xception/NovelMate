package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 知识文章实体
 * 用于存储写作技巧、案例研究、模板等各类知识内容
 */
@Entity
@Table(name = "knowledge_articles", indexes = {
    @Index(name = "idx_ka_type", columnList = "knowledge_type"),
    @Index(name = "idx_ka_level", columnList = "level"),
    @Index(name = "idx_ka_public", columnList = "is_public")
})
@Comment("知识文章表 - 存储写作技巧、案例研究、模板等各类知识内容")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeArticle {

    /**
     * 知识类型枚举
     */
    public enum KnowledgeType {
        TECHNIQUE,      // 写作技巧
        CASE_STUDY,     // 案例研究
        TEMPLATE,       // 模板
        TERM            // 术语
    }

    /**
     * 知识难度级别枚举
     */
    public enum KnowledgeLevel {
        BEGINNER,       // 初级
        INTERMEDIATE,   // 中级
        ADVANCED        // 高级
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("文章ID")
    private Long id;

    @Column(nullable = false, length = 200)
    @Comment("文章标题")
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "knowledge_type", nullable = false, length = 20)
    @Comment("知识类型：TECHNIQUE-技巧，CASE_STUDY-案例，TEMPLATE-模板，TERM-术语")
    private KnowledgeType knowledgeType;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Comment("文章内容")
    private String content;

    @Column(length = 500)
    @Comment("文章摘要")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Comment("难度级别：BEGINNER-初级，INTERMEDIATE-中级，ADVANCED-高级")
    @Builder.Default
    private KnowledgeLevel level = KnowledgeLevel.INTERMEDIATE;

    @Column(columnDefinition = "TEXT")
    @Comment("标签列表，JSON格式")
    private String tags;

    @Column(length = 200)
    @Comment("内容来源")
    private String source;

    @Column(name = "article_references", columnDefinition = "TEXT")
    @Comment("参考文献，JSON格式")
    private String references;

    @Column(name = "view_count")
    @Comment("浏览次数")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "is_public")
    @Comment("是否公开")
    @Builder.Default
    private Boolean isPublic = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}