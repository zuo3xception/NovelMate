package com.myagent.novelmate.domain.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 故事套路实体
 */
@Entity
@Table(name = "story_tropes", indexes = {
    @Index(name = "idx_trope_name", columnList = "trope_name"),
    @Index(name = "idx_trope_category", columnList = "category, genre")
})
@Comment("故事套路表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoryTrope {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("套路ID")
    private Long id;

    @Column(name = "trope_name", nullable = false, length = 100)
    @Comment("套路名称")
    private String tropeName;

    @Column(nullable = false, length = 50)
    @Comment("分类：开局/成长/感情/战斗等")
    private String category;

    @Column(nullable = false, length = 50)
    @Comment("适用题材")
    private String genre;

    @Column(columnDefinition = "TEXT")
    @Comment("套路描述")
    private String description;

    @Column(name = "popularity_score")
    @Comment("流行度分数 0-100")
    @Builder.Default
    private Double popularityScore = 0.0;

    @Column(name = "usage_count")
    @Comment("使用次数")
    @Builder.Default
    private Integer usageCount = 0;

    @Column(name = "trend_direction", length = 20)
    @Comment("趋势方向：rising/stable/declining")
    private String trendDirection;

    @Column(name = "example_works", columnDefinition = "TEXT")
    @Comment("代表作品列表（JSON格式）")
    private String exampleWorks;

    @Column(name = "key_elements", columnDefinition = "TEXT")
    @Comment("关键元素（JSON格式）")
    private String keyElements;

    @Column(name = "variation_suggestions", columnDefinition = "TEXT")
    @Comment("变化建议（JSON格式）")
    private String variationSuggestions;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "StoryTrope{" + tropeName + "}";
    }
}