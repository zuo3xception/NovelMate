package com.myagent.novelmate.domain.level;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 角色等级状态
 * 记录角色在特定等级体系中的当前等级和进度
 * FR-087: 设置角色当前等级，自动计算升级进度
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_level", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"character_id", "level_system_id"}, name = "uk_character_level_system")
})
@Comment("角色等级状态表 - 记录角色在等级体系中的进度")
public class CharacterLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("状态ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_system_id", nullable = false)
    @Comment("等级体系ID")
    private LevelSystem levelSystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_level_id")
    @Comment("当前等级定义ID")
    private LevelDefinition currentLevel;

    @Column(nullable = false)
    @Comment("当前经验值")
    @Builder.Default
    private Long currentExperience = 0L;

    @Column(nullable = false)
    @Comment("总经验值")
    @Builder.Default
    private Long totalExperience = 0L;

    @Column(columnDefinition = "TEXT")
    @Comment("已消耗资源记录（JSON格式）")
    private String consumedResources;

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

    /**
     * 获取当前等级顺序
     */
    public Integer getCurrentLevelOrder() {
        return currentLevel != null ? currentLevel.getLevelOrder() : 0;
    }

    /**
     * 计算当前等级进度百分比
     * FR-087: 自动计算升级进度
     */
    public Integer getProgressPercentage() {
        if (currentLevel == null || levelSystem == null) {
            return 0;
        }

        int currentOrder = currentLevel.getLevelOrder();

        // 已达最高等级
        if (currentOrder >= levelSystem.getMaxLevel()) {
            return 100;
        }

        // 获取下一级所需经验
        LevelDefinition nextLevel = getNextLevelDefinition();
        if (nextLevel == null) {
            return 100;
        }

        // 获取当前等级的起始经验
        Long currentLevelBaseExp = levelSystem.calculateRequiredExperience(currentOrder);
        Long nextLevelRequiredExp = nextLevel.getRequiredExperience();

        if (nextLevelRequiredExp <= currentLevelBaseExp) {
            return 100;
        }

        // 计算当前经验在当前等级中的进度
        long expInCurrentLevel = totalExperience - currentLevelBaseExp;
        long expNeededForNextLevel = nextLevelRequiredExp - currentLevelBaseExp;

        if (expNeededForNextLevel <= 0) {
            return 100;
        }

        int progress = (int) ((expInCurrentLevel * 100) / expNeededForNextLevel);
        return Math.min(100, Math.max(0, progress));
    }

    /**
     * 获取下一级等级定义
     */
    private LevelDefinition getNextLevelDefinition() {
        if (currentLevel == null || levelSystem == null) {
            return null;
        }

        int nextOrder = currentLevel.getLevelOrder() + 1;
        return levelSystem.getLevels().stream()
                .filter(l -> l.getLevelOrder().equals(nextOrder))
                .findFirst()
                .orElse(null);
    }

    /**
     * 检查是否可以升级
     * FR-085: 升级条件判断
     */
    public boolean canLevelUp() {
        if (currentLevel == null || levelSystem == null) {
            return false;
        }

        // 已达最高等级
        if (currentLevel.getLevelOrder() >= levelSystem.getMaxLevel()) {
            return false;
        }

        LevelDefinition nextLevel = getNextLevelDefinition();
        if (nextLevel == null) {
            return false;
        }

        return totalExperience >= nextLevel.getRequiredExperience();
    }

    /**
     * 添加经验值
     * @param experienceToAdd 要添加的经验值
     * @return 实际添加的经验值
     */
    public Long addExperience(Long experienceToAdd) {
        if (experienceToAdd <= 0) {
            return 0L;
        }
        this.currentExperience += experienceToAdd;
        this.totalExperience += experienceToAdd;
        return experienceToAdd;
    }
}