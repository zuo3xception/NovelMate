package com.myagent.novelmate.domain.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 热门作品实体
 */
@Entity
@Table(name = "hot_works", indexes = {
    @Index(name = "idx_hot_genre", columnList = "genre")
})
@Comment("热门作品表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HotWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("作品ID")
    private Long id;

    @Column(nullable = false, length = 200)
    @Comment("作品标题")
    private String title;

    @Column(length = 100)
    @Comment("作者名")
    private String author;

    @Column(nullable = false, length = 50)
    @Comment("题材类型")
    private String genre;

    @Column(length = 50)
    @Comment("来源平台")
    private String platform;

    @Column(name = "heat_score")
    @Comment("热度分数")
    @Builder.Default
    private Integer heatScore = 0;

    @Column(name = "word_count")
    @Comment("字数")
    private Integer wordCount;

    @Column(name = "chapter_count")
    @Comment("章节数")
    private Integer chapterCount;

    @Column(columnDefinition = "TEXT")
    @Comment("描述")
    private String description;

    @Column(columnDefinition = "TEXT")
    @Comment("标签列表（JSON格式）")
    private String tags;

    @Column
    @Comment("排名")
    private Integer ranking;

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
        return "HotWork{" + title + " by " + author + "}";
    }
}