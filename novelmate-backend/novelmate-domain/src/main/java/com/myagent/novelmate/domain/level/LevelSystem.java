package com.myagent.novelmate.domain.level;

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
 * 等级体系定义
 * 用于定义小说世界观中的等级体系（如游戏等级、职业等级等）
 * FR-084: 定义等级体系和等级上限
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "level_systems", indexes = {
    @Index(name = "idx_level_sys_novel_id", columnList = "novel_id")
})
@Comment("等级体系表 - 定义世界观中的等级体系")
public class LevelSystem {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Comment("体系ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("体系名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("体系描述")
    private String description;

    @Column(nullable = false)
    @Comment("最大等级（等级上限）")
    private Integer maxLevel;

    @Column(nullable = false)
    @Comment("基础经验值（第一级所需经验）")
    @Builder.Default
    private Integer baseExperience = 100;

    @Column(nullable = false)
    @Comment("经验增长系数（等级*系数*基础经验）")
    @Builder.Default
    private Double experienceGrowthFactor = 1.5;

    @Column(columnDefinition = "TEXT")
    @Comment("升级规则说明")
    private String upgradeRules;

    @OneToMany(mappedBy = "levelSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("levelOrder ASC")
    @Builder.Default
    private List<LevelDefinition> levels = new ArrayList<>();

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

    public void addLevel(LevelDefinition level) {
        levels.add(level);
        level.setLevelSystem(this);
    }

    public void removeLevel(LevelDefinition level) {
        levels.remove(level);
        level.setLevelSystem(null);
    }

    /**
     * 计算指定等级所需的总经验值
     * FR-085: 设置各级升级条件
     */
    public Long calculateRequiredExperience(int targetLevel) {
        if (targetLevel <= 1) {
            return 0L;
        }
        long totalExp = 0L;
        for (int level = 1; level < targetLevel; level++) {
            totalExp += Math.round(baseExperience * Math.pow(experienceGrowthFactor, level - 1));
        }
        return totalExp;
    }
}