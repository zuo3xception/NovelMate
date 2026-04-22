package com.myagent.novelmate.application.dto.combat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BattleSceneGenerateRequest(
    @NotNull(message = "战斗体系ID不能为空")
    Long battleSystemId,

    @NotNull(message = "战斗类型不能为空")
    String battleType,

    @NotBlank(message = "战斗参与者不能为空")
    @Size(max = 500, message = "战斗参与者描述不能超过500字符")
    String participants,

    String environment,

    String battleContext,

    @NotNull(message = "目标字数不能为空")
    Integer targetWordCount,

    List<String> involvedSkillIds,

    String stylePreference,

    String intensityLevel
) {}