package com.myagent.novelmate.domain.conflict;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 冲突章节关联实体
 * 记录冲突与章节的关联及冲突阶段
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "conflict_chapters", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"conflict_id", "chapter_id"}, name = "uk_conflict_chapter")
}, indexes = {
    @Index(name = "idx_cc_conflict_id", columnList = "conflict_id"),
    @Index(name = "idx_cc_chapter_id", columnList = "chapter_id")
})
@Comment("冲突章节关联表 - 记录冲突与章节的关联")
public class ConflictChapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关联ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conflict_id", nullable = false)
    @Comment("冲突ID")
    private PlotConflict conflict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @Comment("章节ID")
    private Chapter chapter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("冲突阶段：INTRODUCTION-引入，DEVELOPMENT-发展，CLIMAX-高潮，RESOLUTION-解决")
    private ConflictPhase phase;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}