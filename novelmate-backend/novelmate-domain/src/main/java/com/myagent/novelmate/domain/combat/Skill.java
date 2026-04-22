package com.myagent.novelmate.domain.combat;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 技能实体
 * 用于定义小说世界观中的技能
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "skills", indexes = {
    @Index(name = "idx_skill_battle_system_id", columnList = "battle_system_id"),
    @Index(name = "idx_skill_type", columnList = "skill_type")
})
@Comment("技能表 - 定义世界观中的技能")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("技能ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "battle_system_id", nullable = false)
    @Comment("所属战斗体系ID")
    private BattleSystem battleSystem;

    @Column(nullable = false, length = 100)
    @Comment("技能名称")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "skill_type", nullable = false)
    @Comment("技能类型")
    private SkillType skillType;

    @Column(length = 50)
    @Comment("技能等级")
    private String level;

    @Column(columnDefinition = "TEXT")
    @Comment("技能效果描述")
    private String effects;

    @Column(columnDefinition = "TEXT")
    @Comment("伤害计算参数")
    private String damageParams;

    @Column
    @Comment("消耗值")
    @Builder.Default
    private Integer cost = 0;

    @Column(length = 50)
    @Comment("消耗类型（如：体力、灵力、法力等）")
    @Builder.Default
    private String costType = "灵力";

    @Column
    @Comment("冷却时间（回合数或秒数）")
    @Builder.Default
    private Integer cooldown = 0;

    @Column(name = "skill_range")
    @Comment("施放距离")
    @Builder.Default
    private Integer skillRange = 0;

    @Column
    @Comment("作用范围（单位数量）")
    @Builder.Default
    private Integer areaOfEffect = 1;

    @Column(columnDefinition = "TEXT")
    @Comment("学习条件")
    private String learningConditions;

    @Column(columnDefinition = "TEXT")
    @Comment("技能描述")
    private String description;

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