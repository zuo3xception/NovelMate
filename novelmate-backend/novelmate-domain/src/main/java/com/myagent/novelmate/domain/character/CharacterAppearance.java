package com.myagent.novelmate.domain.character;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "character_appearances",
       indexes = {
           @Index(name = "idx_appear_character_id", columnList = "character_id"),
           @Index(name = "idx_appear_chapter_id", columnList = "chapter_id")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_ca_character_chapter", columnNames = {"character_id", "chapter_id"})
       })
@Comment("角色出场表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterAppearance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("出场记录ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @Comment("章节ID")
    private Chapter chapter;

    @Column(name = "appearance_type", length = 20)
    @Comment("出场类型：MAIN-主角, SUPPORTING-配角, MENTIONED-提及")
    private String appearanceType;

    @Column(columnDefinition = "TEXT")
    @Comment("出场情节概要")
    private String plotSummary;

    @Column(name = "appearance_count")
    @Comment("出场次数（章节内）")
    private Integer appearanceCount;

    @Column(name = "key_actions", columnDefinition = "TEXT")
    @Comment("关键对话/行为摘要")
    private String keyActions;

    @Column(columnDefinition = "TEXT")
    @Comment("出场描述")
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;
}