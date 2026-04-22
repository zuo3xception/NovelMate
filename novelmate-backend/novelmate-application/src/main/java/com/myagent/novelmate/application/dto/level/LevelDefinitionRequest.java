package com.myagent.novelmate.application.dto.level;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LevelDefinitionRequest(
    @NotBlank(message = "等级名称不能为空")
    @Size(max = 100, message = "等级名称长度不能超过100字符")
    String levelName,

    @NotNull(message = "等级顺序不能为空")
    @Min(value = 1, message = "等级顺序至少为1")
    Integer levelOrder,

    String description,

    @Min(value = 0, message = "所需经验值不能为负数")
    Long requiredExperience,

    String requiredResources,

    String upgradeConditions,

    String unlockedAbilities,

    String attributeGrowthRules,

    String title,

    String iconUrl
) {}