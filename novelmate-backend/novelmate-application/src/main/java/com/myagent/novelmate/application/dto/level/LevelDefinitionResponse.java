package com.myagent.novelmate.application.dto.level;

import com.myagent.novelmate.domain.level.LevelDefinition;

import java.time.Instant;
import java.util.Map;

public record LevelDefinitionResponse(
    Long id,
    Long levelSystemId,
    String levelName,
    Integer levelOrder,
    String description,
    Long requiredExperience,
    String requiredResources,
    String upgradeConditions,
    String unlockedAbilities,
    String attributeGrowthRules,
    String title,
    String iconUrl,
    Instant createdAt
) {
    public static LevelDefinitionResponse fromEntity(LevelDefinition level) {
        return new LevelDefinitionResponse(
            level.getId(),
            level.getLevelSystem().getId(),
            level.getLevelName(),
            level.getLevelOrder(),
            level.getDescription(),
            level.getRequiredExperience(),
            level.getRequiredResources(),
            level.getUpgradeConditions(),
            level.getUnlockedAbilities(),
            level.getAttributeGrowthRules(),
            level.getTitle(),
            level.getIconUrl(),
            level.getCreatedAt()
        );
    }

    /**
     * 获取属性成长规则Map
     */
    public Map<String, Integer> getAttributeGrowthMap() {
        if (attributeGrowthRules == null || attributeGrowthRules.isEmpty()) {
            return Map.of();
        }
        // 简单的JSON解析
        Map<String, Integer> result = new java.util.HashMap<>();
        String content = attributeGrowthRules.replace("{", "").replace("}", "").replace("\"", "");
        String[] pairs = content.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.trim().split(":");
            if (keyValue.length == 2) {
                try {
                    result.put(keyValue[0].trim(), Integer.parseInt(keyValue[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return result;
    }
}