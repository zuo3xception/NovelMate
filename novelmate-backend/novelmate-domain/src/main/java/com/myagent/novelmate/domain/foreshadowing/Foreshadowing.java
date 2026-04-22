package com.myagent.novelmate.domain.foreshadowing;

import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 伏笔实体
 * 用于管理小说中的伏笔埋设与揭示
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "foreshadowings", indexes = {
    @Index(name = "idx_fw_novel_id", columnList = "novel_id"),
    @Index(name = "idx_fw_status", columnList = "status")
})
@Comment("伏笔表 - 管理小说中的伏笔埋设与揭示")
public class Foreshadowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("伏笔ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 200)
    @Comment("伏笔名称")
    private String name;

    @Column(nullable = false, length = 50)
    @Comment("伏笔类型：物品/对话/行为/场景/角色/情节")
    private String foreshadowingType;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Comment("伏笔内容描述")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("状态：PENDING-待埋设，PLANTED-已埋设，REVEALED-已揭示，ABANDONED-已放弃")
    @Builder.Default
    private ForeshadowingStatus status = ForeshadowingStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("重要程度：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-关键")
    @Builder.Default
    private ImportanceLevel importance = ImportanceLevel.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planted_chapter_id")
    @Comment("埋设章节ID")
    private Chapter plantedChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expected_reveal_chapter_id")
    @Comment("预期揭示章节ID")
    private Chapter expectedRevealChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actual_reveal_chapter_id")
    @Comment("实际揭示章节ID")
    private Chapter actualRevealChapter;

    @Column
    @Comment("提醒阈值（距离预期章节的章数）")
    private Integer reminderThresholdChapter;

    @Column(columnDefinition = "TEXT")
    @Comment("备注说明")
    private String notes;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}