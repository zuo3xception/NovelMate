package com.myagent.novelmate.domain.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 市场趋势实体
 */
@Entity
@Table(name = "market_trends", indexes = {
    @Index(name = "idx_trend_genre", columnList = "genre"),
    @Index(name = "idx_trend_genre_date", columnList = "genre, data_date")
})
@Comment("市场趋势表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketTrend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("趋势ID")
    private Long id;

    @Column(nullable = false, length = 50)
    @Comment("题材类型")
    private String genre;

    @Column(name = "trend_score", nullable = false)
    @Comment("趋势分数 0-100")
    private Double trendScore;

    @Column(name = "heat_value")
    @Comment("热度值")
    @Builder.Default
    private Integer heatValue = 0;

    @Column(name = "week_change")
    @Comment("周变化率")
    private Double weekChange;

    @Column(name = "month_change")
    @Comment("月变化率")
    private Double monthChange;

    @Column(columnDefinition = "TEXT")
    @Comment("描述")
    private String description;

    @Column(columnDefinition = "TEXT")
    @Comment("关键词列表（JSON格式）")
    private String keywords;

    @Column(name = "data_date", nullable = false)
    @Comment("数据日期")
    private Instant dataDate;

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
        return "MarketTrend{" + genre + " (score=" + trendScore + ")}";
    }
}