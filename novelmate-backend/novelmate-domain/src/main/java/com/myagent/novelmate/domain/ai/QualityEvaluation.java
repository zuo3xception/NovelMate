package com.myagent.novelmate.domain.ai;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 质量评估实体
 * 记录 AI 对章节内容的质量评估结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "quality_evaluations", indexes = {
    @Index(name = "idx_eval_chapter_id", columnList = "chapter_id"),
    @Index(name = "idx_eval_user_id", columnList = "user_id")
})
@Comment("质量评估表 - 记录AI对章节内容的质量评估结果")
public class QualityEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("评估ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @Comment("章节ID")
    private Chapter chapter;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(nullable = false, precision = 5, scale = 2)
    @Comment("总体评分（0-10）")
    private BigDecimal overallScore;

    @Column(nullable = false, precision = 5, scale = 2)
    @Comment("情节评分（0-10）")
    private BigDecimal plotScore;

    @Column(nullable = false, precision = 5, scale = 2)
    @Comment("角色评分（0-10）")
    private BigDecimal characterScore;

    @Column(nullable = false, precision = 5, scale = 2)
    @Comment("文笔评分（0-10）")
    private BigDecimal writingScore;

    @Column(nullable = false, precision = 5, scale = 2)
    @Comment("一致性评分（0-10）")
    private BigDecimal consistencyScore;

    @Column(columnDefinition = "TEXT")
    @Comment("情节反馈")
    private String plotFeedback;

    @Column(columnDefinition = "TEXT")
    @Comment("角色反馈")
    private String characterFeedback;

    @Column(columnDefinition = "TEXT")
    @Comment("文笔反馈")
    private String writingFeedback;

    @Column(columnDefinition = "TEXT")
    @Comment("一致性反馈")
    private String consistencyFeedback;

    @Column(columnDefinition = "TEXT")
    @Comment("改进建议")
    private String suggestions;

    @Column(length = 100)
    @Comment("使用的模型名称")
    private String modelName;

    @Builder.Default
    @Column
    @Comment("消耗的Token数量")
    private Integer tokensUsed = 0;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}