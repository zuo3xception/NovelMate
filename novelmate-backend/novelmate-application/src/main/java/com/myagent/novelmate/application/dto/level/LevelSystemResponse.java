package com.myagent.novelmate.application.dto.level;

import com.myagent.novelmate.domain.level.LevelSystem;

import java.time.Instant;
import java.util.List;

public record LevelSystemResponse(
    Long id,
    Long novelId,
    String name,
    String description,
    Integer maxLevel,
    Integer baseExperience,
    Double experienceGrowthFactor,
    String upgradeRules,
    List<LevelDefinitionResponse> levels,
    Instant createdAt
) {
    public static LevelSystemResponse fromEntity(LevelSystem system) {
        List<LevelDefinitionResponse> levelResponses = system.getLevels().stream()
            .map(LevelDefinitionResponse::fromEntity)
            .sorted((l1, l2) -> l1.levelOrder().compareTo(l2.levelOrder()))
            .toList();

        return new LevelSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getName(),
            system.getDescription(),
            system.getMaxLevel(),
            system.getBaseExperience(),
            system.getExperienceGrowthFactor(),
            system.getUpgradeRules(),
            levelResponses,
            system.getCreatedAt()
        );
    }
}