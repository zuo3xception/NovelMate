package com.myagent.novelmate.domain.system;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "artifact_recipes", indexes = {
    @Index(name = "idx_ar_artifact_id", columnList = "artifact_id")
})
@Comment("法宝炼制配方")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtifactRecipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("配方ID")
    private Long id;

    @Column(name = "artifact_id", nullable = false)
    @Comment("法宝ID")
    private Long artifactId;

    @Column(name = "novel_id", nullable = false)
    @Comment("小说ID")
    private Long novelId;

    @Column(columnDefinition = "TEXT")
    @Comment("炼制方法描述")
    private String method;

    @Column(columnDefinition = "TEXT")
    @Comment("材料需求 JSON 数组")
    private String materials;

    @Column(columnDefinition = "TEXT")
    @Comment("炼制步骤 JSON 数组")
    private String steps;

    @Column(name = "required_days")
    @Comment("所需时间（天）")
    private Integer requiredDays;

    @Column(name = "success_rate")
    @Comment("成功率（百分比）")
    private Integer successRate;

    @Column(columnDefinition = "TEXT")
    @Comment("失败后果")
    private String failureConsequence;

    @Column(columnDefinition = "TEXT")
    @Comment("前置条件")
    private String prerequisites;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}