package com.myagent.novelmate.domain.cultivation;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 角色修炼功法关联 (FR-092)
 */
@Entity
@Table(name = "character_techniques",
       indexes = {
           @Index(name = "idx_char_technique_char_id", columnList = "character_id"),
           @Index(name = "idx_char_technique_tech_id", columnList = "technique_id")
       })
@Comment("角色修炼功法")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterTechnique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "character_id", nullable = false)
    private Long characterId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technique_id", nullable = false)
    private CultivationTechnique technique;

    @Column(name = "mastery_level")
    @Comment("掌握等级 1-10")
    @Builder.Default
    private Integer masteryLevel = 1;

    @Column(name = "mastery_progress")
    @Comment("掌握进度 0-100")
    @Builder.Default
    private Integer masteryProgress = 0;

    @Column(name = "start_time")
    @Comment("开始修炼时间")
    private Instant startTime;

    @Column(columnDefinition = "TEXT")
    @Comment("修炼笔记")
    private String notes;

    @Builder.Default
    @Column(name = "is_primary")
    private Boolean isPrimary = false;  // 是否为主修功法

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}