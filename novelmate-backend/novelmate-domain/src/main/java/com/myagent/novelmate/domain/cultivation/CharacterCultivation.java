package com.myagent.novelmate.domain.cultivation;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 角色修炼状态
 * 记录角色在特定修炼体系中的当前境界和进度
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_cultivation")
@Comment("角色修炼状态表 - 记录角色在修炼体系中的进度")
public class CharacterCultivation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("状态ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false, unique = true)
    @Comment("角色ID")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cultivation_system_id", nullable = false)
    @Comment("修炼体系ID")
    private CultivationSystem cultivationSystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_realm_id")
    @Comment("当前境界ID")
    private CultivationRealm currentRealm;

    @Column
    @Comment("境界进度（0-100）")
    @Builder.Default
    private Integer realmProgress = 0;

    @Column
    @Comment("突破尝试次数")
    @Builder.Default
    private Integer breakthroughAttempts = 0;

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