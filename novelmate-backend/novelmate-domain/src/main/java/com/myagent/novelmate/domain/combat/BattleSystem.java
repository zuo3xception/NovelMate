package com.myagent.novelmate.domain.combat;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 战斗体系实体
 * 用于定义小说世界观中的战斗规则和体系
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "battle_systems", indexes = {
    @Index(name = "idx_battle_sys_novel_id", columnList = "novel_id")
})
@Comment("战斗体系表 - 定义世界观中的战斗规则和体系")
public class BattleSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("体系ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("体系名称")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("战斗类型")
    private BattleType battleType;

    @Column(columnDefinition = "TEXT")
    @Comment("体系描述")
    private String description;

    @Column(columnDefinition = "TEXT")
    @Comment("伤害计算公式")
    private String damageFormula;

    @Column(columnDefinition = "TEXT")
    @Comment("战斗流程规则")
    private String battleFlowRules;

    @Column
    @Comment("回合时间限制（秒，用于回合制）")
    @Builder.Default
    private Integer turnTimeLimit = 0;

    @Column
    @Comment("最大回合数（用于回合制）")
    @Builder.Default
    private Integer maxTurns = 100;

    @Column
    @Comment("是否启用闪避机制")
    @Builder.Default
    private Boolean enableEvasion = true;

    @Column
    @Comment("是否启用暴击机制")
    @Builder.Default
    private Boolean enableCriticalHit = true;

    @Column
    @Comment("是否启用反击机制")
    @Builder.Default
    private Boolean enableCounterAttack = false;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToMany(mappedBy = "battleSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Skill> skills = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public void addSkill(Skill skill) {
        skills.add(skill);
        skill.setBattleSystem(this);
    }

    public void removeSkill(Skill skill) {
        skills.remove(skill);
        skill.setBattleSystem(null);
    }
}