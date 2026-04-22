package com.myagent.novelmate.domain.combat;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 角色技能实体
 * 用于记录角色已学会的技能及熟练度
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_skills", indexes = {
    @Index(name = "idx_char_skill_character_id", columnList = "character_id"),
    @Index(name = "idx_char_skill_skill_id", columnList = "skill_id")
}, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"character_id", "skill_id"}, name = "uk_character_skill")
})
@Comment("角色技能表 - 记录角色已学会的技能及熟练度")
public class CharacterSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("记录ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    @Comment("技能ID")
    private Skill skill;

    @Column
    @Comment("熟练度等级（1-10）")
    @Builder.Default
    private Integer proficiencyLevel = 1;

    @Column
    @Comment("熟练度进度（0-100）")
    @Builder.Default
    private Integer proficiencyProgress = 0;

    @Column
    @Comment("是否为主技能")
    @Builder.Default
    private Boolean isPrimary = false;

    @Column
    @Comment("使用次数统计")
    @Builder.Default
    private Integer usageCount = 0;

    @Column
    @Comment("最后使用时间")
    private Instant lastUsedAt;

    @Column(columnDefinition = "TEXT")
    @Comment("学习备注")
    private String learningNotes;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间（学会时间）")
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