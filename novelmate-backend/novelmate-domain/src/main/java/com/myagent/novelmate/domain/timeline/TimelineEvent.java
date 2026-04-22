package com.myagent.novelmate.domain.timeline;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 时间事件实体
 * 用于记录时间线上的事件节点
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "timeline_events", indexes = {
    @Index(name = "idx_event_timeline_id", columnList = "timeline_id"),
    @Index(name = "idx_event_chapter_id", columnList = "chapter_id")
})
@Comment("时间事件表 - 记录时间线上的事件节点")
public class TimelineEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("事件ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timeline_id", nullable = false)
    @Comment("时间线ID")
    private Timeline timeline;

    @Column(nullable = false, length = 200)
    @Comment("事件标题")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Comment("事件描述")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("时间类型：ABSOLUTE-绝对时间，RELATIVE-相对时间")
    private TimeType timeType;

    @Column
    @Comment("绝对时间（故事时间线）")
    private LocalDateTime absoluteTime;

    @Column(length = 200)
    @Comment("相对时间描述")
    private String relativeTimeDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id")
    @Comment("关联章节ID")
    private Chapter chapter;

    @Builder.Default
    @Column
    @Comment("排序序号")
    private Integer sortOrder = 0;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}