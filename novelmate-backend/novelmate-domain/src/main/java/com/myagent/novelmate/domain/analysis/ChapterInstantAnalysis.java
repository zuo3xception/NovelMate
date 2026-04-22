package com.myagent.novelmate.domain.analysis;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "chapter_instant_analyses")
@Comment("章节即时分析结果")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterInstantAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("分析ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", unique = true, nullable = false)
    @Comment("关联章节")
    private Chapter chapter;

    @Column(name = "plot_pace_score", precision = 5, scale = 2)
    @Comment("情节节奏评分 0-100")
    private BigDecimal plotPaceScore;

    @Column(name = "emotional_intensity_score", precision = 5, scale = 2)
    @Comment("情感强度评分 0-100")
    private BigDecimal emotionalIntensityScore;

    @Column(columnDefinition = "TEXT")
    @Comment("节奏分析详情")
    private String paceAnalysis;

    @Column(columnDefinition = "TEXT")
    @Comment("情感曲线数据 JSON")
    private String emotionalCurve;

    @Column(columnDefinition = "TEXT")
    @Comment("改进建议")
    private String suggestions;

    @Column(name = "analyzed_at")
    @Comment("分析时间")
    private Instant analyzedAt;

    @Column(name = "model_name", length = 100)
    @Comment("使用的模型")
    private String modelName;

    @PrePersist
    protected void onCreate() {
        analyzedAt = Instant.now();
    }
}