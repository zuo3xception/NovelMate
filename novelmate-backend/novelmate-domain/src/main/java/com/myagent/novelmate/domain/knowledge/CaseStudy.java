package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 案例研究实体
 * 用于存储经典作品的分析案例
 */
@Entity
@Table(name = "case_studies", indexes = {
    @Index(name = "idx_cs_genre", columnList = "genre"),
    @Index(name = "idx_cs_analysis_type", columnList = "analysis_type"),
    @Index(name = "idx_cs_difficulty", columnList = "difficulty_level")
})
@Comment("案例研究表 - 存储经典作品的分析案例")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStudy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("案例ID")
    private Long id;

    @Column(name = "work_title", nullable = false, length = 200)
    @Comment("作品标题")
    private String workTitle;

    @Column(length = 100)
    @Comment("作者名")
    private String author;

    @Column(nullable = false, length = 50)
    @Comment("题材类型")
    private String genre;

    @Column(name = "analysis_type", nullable = false, length = 50)
    @Comment("分析类型：角色、情节、结构、风格等")
    private String analysisType;

    @Column(columnDefinition = "TEXT")
    @Comment("作品概述")
    private String overview;

    @Column(columnDefinition = "TEXT")
    @Comment("亮点列表，JSON格式")
    private String highlights;

    @Column(name = "technique_analysis", columnDefinition = "TEXT")
    @Comment("技巧分析")
    private String techniqueAnalysis;

    @Column(name = "character_design", columnDefinition = "TEXT")
    @Comment("角色设计分析")
    private String characterDesign;

    @Column(name = "plot_structure", columnDefinition = "TEXT")
    @Comment("情节结构分析")
    private String plotStructure;

    @Column(name = "writing_style", columnDefinition = "TEXT")
    @Comment("写作风格分析")
    private String writingStyle;

    @Column(name = "key_takeaways", columnDefinition = "TEXT")
    @Comment("关键学习点，JSON格式")
    private String keyTakeaways;

    @Column(name = "applicable_scenarios", columnDefinition = "TEXT")
    @Comment("适用场景，JSON格式")
    private String applicableScenarios;

    @Column(columnDefinition = "TEXT")
    @Comment("注意事项")
    private String warnings;

    @Column(name = "popularity_score")
    @Comment("流行度分数")
    @Builder.Default
    private Double popularityScore = 0.0;

    @Column(name = "educational_value")
    @Comment("教育价值分数，0-100")
    @Builder.Default
    private Double educationalValue = 50.0;

    @Column(name = "difficulty_level", length = 20)
    @Comment("难度级别：beginner、intermediate、advanced")
    @Builder.Default
    private String difficultyLevel = "intermediate";

    @Column(name = "estimated_study_time")
    @Comment("预计学习时长（分钟）")
    private Integer estimatedStudyTime;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}