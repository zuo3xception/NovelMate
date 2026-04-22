package com.myagent.novelmate.domain.ai;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AI 生成日志实体
 * 记录所有 AI 生成操作的历史
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ai_generation_logs", indexes = {
    @Index(name = "idx_log_user_id", columnList = "user_id"),
    @Index(name = "idx_log_novel_id", columnList = "novel_id"),
    @Index(name = "idx_log_chapter_id", columnList = "chapter_id"),
    @Index(name = "idx_log_type", columnList = "generation_type")
})
@Comment("AI生成日志表 - 记录所有AI生成操作历史")
public class AIGenerationLog {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Comment("日志ID")
    private Long id;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Comment("小说ID")
    private Long novelId;

    @Comment("章节ID")
    private Long chapterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("生成类型：CONTINUATION-续写，EXPANSION-扩写，REWRITE-改写，OUTLINE-大纲，CHARACTER-角色，WORLD-世界观")
    private AiGenerationType generationType;

    @Column(columnDefinition = "LONGTEXT")
    @Comment("提示词文本")
    private String promptText;

    @Column(columnDefinition = "LONGTEXT")
    @Comment("生成的内容")
    private String generatedContent;

    @Column(length = 100)
    @Comment("使用的模型名称")
    private String modelName;

    @Comment("消耗的Token数量")
    private Integer tokensUsed;

    @Column(columnDefinition = "JSON")
    @Comment("生成参数（JSON格式）")
    private String generationParams;

    @Column(precision = 5, scale = 2)
    @Comment("质量评分（0-10）")
    private BigDecimal qualityScore;

    @Builder.Default
    @Column
    @Comment("是否被采纳")
    private Boolean isAccepted = false;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}