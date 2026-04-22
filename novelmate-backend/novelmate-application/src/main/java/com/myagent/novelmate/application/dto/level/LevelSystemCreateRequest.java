package com.myagent.novelmate.application.dto.level;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LevelSystemCreateRequest(
    @NotBlank(message = "等级体系名称不能为空")
    @Size(max = 100, message = "名称长度不能超过100字符")
    String name,

    String description,

    @NotNull(message = "最大等级不能为空")
    @Min(value = 1, message = "最大等级至少为1")
    @Max(value = 100, message = "最大等级不能超过100")
    Integer maxLevel,

    @Min(value = 1, message = "基础经验值至少为1")
    Integer baseExperience,

    Double experienceGrowthFactor,

    String upgradeRules
) {}