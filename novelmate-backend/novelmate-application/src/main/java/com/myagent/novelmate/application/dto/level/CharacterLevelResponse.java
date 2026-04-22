package com.myagent.novelmate.application.dto.level;

import com.myagent.novelmate.domain.level.CharacterLevel;
import com.myagent.novelmate.domain.level.LevelDefinition;
import com.myagent.novelmate.domain.level.LevelSystem;

import java.time.Instant;

public record CharacterLevelResponse(
    Long id,
    Long characterId,
    Long levelSystemId,
    String levelSystemName,
    Long currentLevelId,
    String currentLevelName,
    Integer currentLevelOrder,
    Long currentExperience,
    Long totalExperience,
    Long nextLevelRequiredExperience,
    Integer progressPercentage,
    boolean canLevelUp,
    Integer maxLevel,
    String consumedResources,
    Instant createdAt,
    Instant updatedAt
) {
    public static CharacterLevelResponse fromEntity(CharacterLevel characterLevel) {
        LevelSystem levelSystem = characterLevel.getLevelSystem();
        LevelDefinition currentLevel = characterLevel.getCurrentLevel();

        String currentLevelName = currentLevel != null ? currentLevel.getLevelName() : "无等级";
        Integer currentLevelOrder = currentLevel != null ? currentLevel.getLevelOrder() : 0;

        // 获取下一级所需经验
        Long nextLevelRequiredExp = 0L;
        if (levelSystem != null && currentLevel != null) {
            int nextOrder = currentLevel.getLevelOrder() + 1;
            if (nextOrder <= levelSystem.getMaxLevel()) {
                LevelDefinition nextLevel = levelSystem.getLevels().stream()
                    .filter(l -> l.getLevelOrder().equals(nextOrder))
                    .findFirst()
                    .orElse(null);
                if (nextLevel != null) {
                    nextLevelRequiredExp = nextLevel.getRequiredExperience();
                }
            }
        }

        Integer maxLevel = levelSystem != null ? levelSystem.getMaxLevel() : 0;

        return new CharacterLevelResponse(
            characterLevel.getId(),
            characterLevel.getCharacter().getId(),
            levelSystem != null ? levelSystem.getId() : null,
            levelSystem != null ? levelSystem.getName() : null,
            currentLevel != null ? currentLevel.getId() : null,
            currentLevelName,
            currentLevelOrder,
            characterLevel.getCurrentExperience(),
            characterLevel.getTotalExperience(),
            nextLevelRequiredExp,
            characterLevel.getProgressPercentage(),
            characterLevel.canLevelUp(),
            maxLevel,
            characterLevel.getConsumedResources(),
            characterLevel.getCreatedAt(),
            characterLevel.getUpdatedAt()
        );
    }
}