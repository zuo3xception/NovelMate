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
 * AI 生成变体实体
 * 记录多版本生成的内容
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ai_generation_variations", indexes = {
    @Index(name = "idx_var_chapter_id", columnList = "chapter_id")
})
@Comment("AI生成变体表 - 记录多版本生成的内容")
public class AIGenerationVariation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("变体ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @Comment("章节ID")
    private Chapter chapter;

    @Column(length = 100)
    @Comment("变体名称")
    private String variationName;

    @Column(columnDefinition = "JSON")
    @Comment("生成参数（JSON格式）")
    private String variationParams;

    @Column(columnDefinition = "LONGTEXT")
    @Comment("生成的内容")
    private String generatedContent;

    @Column(precision = 5, scale = 2)
    @Comment("质量评分（0-10）")
    private BigDecimal qualityScore;

    @Builder.Default
    @Column
    @Comment("是否已应用")
    private Boolean isApplied = false;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}