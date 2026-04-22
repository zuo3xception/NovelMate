package com.myagent.novelmate.application.dto.combat;

import com.myagent.novelmate.domain.combat.SkillType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillCreateRequest(
    @NotBlank(message = "技能名称不能为空")
    @Size(max = 100, message = "技能名称长度不能超过100字符")
    String name,

    @NotNull(message = "技能类型不能为空")
    SkillType skillType,

    String level,

    String effects,

    String damageParams,

    Integer cost,

    String costType,

    Integer cooldown,

    Integer range,

    Integer areaOfEffect,

    String learningConditions,

    String description
) {}