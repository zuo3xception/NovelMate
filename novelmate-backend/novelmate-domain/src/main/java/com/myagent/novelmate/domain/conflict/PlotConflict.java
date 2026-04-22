package com.myagent.novelmate.domain.conflict;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 情节冲突实体
 * 用于管理小说中的情节冲突（人物vs人物/环境/自我/社会等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "plot_conflicts", indexes = {
    @Index(name = "idx_conflict_novel_id", columnList = "novel_id"),
    @Index(name = "idx_conflict_status", columnList = "status")
})
@Comment("情节冲突表 - 管理小说中的情节冲突")
public class PlotConflict {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("冲突ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 200)
    @Comment("冲突名称")
    private String name;

    @Column(nullable = false, length = 50)
    @Comment("冲突类型：人与人/人与社会/人与自然/人与自我/人与命运")
    private String conflictType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("强度等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-关键")
    @Builder.Default
    private IntensityLevel intensity = IntensityLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("范围等级：LOCAL-局部，CHAPTER-章节级，ARC-篇章级，GLOBAL-全局")
    @Builder.Default
    private ScopeLevel scope = ScopeLevel.LOCAL;

    @Column(columnDefinition = "TEXT")
    @Comment("冲突起因")
    private String cause;

    @Column(columnDefinition = "TEXT")
    @Comment("冲突发展过程")
    private String development;

    @Column(columnDefinition = "TEXT")
    @Comment("冲突高潮")
    private String climax;

    @Column(columnDefinition = "TEXT")
    @Comment("冲突解决方案")
    private String resolution;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("状态：ACTIVE-进行中，RESOLVED-已解决，ABANDONED-已放弃")
    @Builder.Default
    private ConflictStatus status = ConflictStatus.ACTIVE;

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