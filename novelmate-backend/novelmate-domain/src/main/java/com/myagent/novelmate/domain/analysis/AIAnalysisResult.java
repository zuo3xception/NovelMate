package com.myagent.novelmate.domain.analysis;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "ai_analysis_results", indexes = {
    @Index(name = "idx_aar_novel_id", columnList = "novel_id"),
    @Index(name = "idx_aar_type", columnList = "analysis_type")
})
@Comment("AI分析结果通用表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIAnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("结果ID")
    private Long id;

    @Column(name = "novel_id")
    @Comment("小说ID")
    private Long novelId;

    @Column(name = "chapter_id")
    @Comment("章节ID（可选）")
    private Long chapterId;

    @Column(name = "analysis_type", length = 50, nullable = false)
    @Comment("分析类型：FORESHADOWING_DETECT, CONFLICT_DETECT, BEHAVIOR_VALIDATE等")
    private String analysisType;

    @Column(columnDefinition = "TEXT")
    @Comment("分析输入数据 JSON")
    private String inputJson;

    @Column(columnDefinition = "TEXT")
    @Comment("分析结果 JSON")
    private String resultJson;

    @Column(name = "model_name", length = 100)
    @Comment("使用的模型名称")
    private String modelName;

    @Column(name = "tokens_used")
    @Comment("消耗的 token 数")
    private Integer tokensUsed;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}