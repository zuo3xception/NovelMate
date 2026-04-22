package com.myagent.novelmate.domain.infoboundary;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 信息泄露事件实体
 * 用于记录信息泄露给不该知道的人的事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "info_leak_events", indexes = {
    @Index(name = "idx_leak_info_boundary", columnList = "info_boundary_id"),
    @Index(name = "idx_leak_chapter", columnList = "leak_chapter_id"),
    @Index(name = "idx_leak_character", columnList = "leaked_to_character_id")
})
@Comment("信息泄露事件表 - 记录信息泄露给不该知道的人的事件")
public class InfoLeakEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("泄露事件ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "info_boundary_id", nullable = false)
    @Comment("信息边界ID")
    private CharacterInfoBoundary infoBoundary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leak_chapter_id")
    @Comment("泄露发生的章节ID")
    private Chapter leakChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leaked_to_character_id")
    @Comment("泄露给的角色ID")
    private Character leakedToCharacter;

    @Column(columnDefinition = "TEXT")
    @Comment("泄露后果")
    private String consequences;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}