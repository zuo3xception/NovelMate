package com.myagent.novelmate.domain.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 读者画像实体
 */
@Entity
@Table(name = "reader_profiles", indexes = {
    @Index(name = "idx_reader_genre", columnList = "genre"),
    @Index(name = "idx_reader_genre_date", columnList = "genre, data_date")
})
@Comment("读者画像表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReaderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("画像ID")
    private Long id;

    @Column(nullable = false, length = 50)
    @Comment("题材类型")
    private String genre;

    @Column(name = "age_group", length = 20)
    @Comment("年龄段：18-/18-24/25-30/30+")
    private String ageGroup;

    @Column(name = "gender_ratio", length = 20)
    @Comment("性别比例")
    private String genderRatio;

    @Column(name = "reading_preference", columnDefinition = "TEXT")
    @Comment("阅读偏好（JSON格式）")
    private String readingPreference;

    @Column(name = "peak_reading_time", length = 50)
    @Comment("活跃时段")
    private String peakReadingTime;

    @Column(name = "avg_session_duration")
    @Comment("平均阅读时长（分钟）")
    private Integer avgSessionDuration;

    @Column(name = "churn_risk", length = 20)
    @Comment("流失风险：low/medium/high")
    private String churnRisk;

    @Column(name = "engagement_score")
    @Comment("参与度分数 0-100")
    private Double engagementScore;

    @Column(name = "preferred_chapter_length", length = 50)
    @Comment("偏好章节长度")
    private String preferredChapterLength;

    @Column(name = "payment_willingness", length = 20)
    @Comment("付费意愿：low/medium/high")
    private String paymentWillingness;

    @Column(name = "data_date", nullable = false, length = 20)
    @Comment("数据日期")
    private String dataDate;

    @Column(name = "sample_size")
    @Comment("样本数量")
    private Integer sampleSize;

    @Column(name = "confidence_level")
    @Comment("置信度 0-1")
    private Double confidenceLevel;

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
        return "ReaderProfile{" + genre + " (" + dataDate + ")}";
    }
}