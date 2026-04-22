package com.myagent.novelmate.application.dto.combat;

import com.myagent.novelmate.domain.combat.BattleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BattleSystemCreateRequest(
    @NotBlank(message = "战斗体系名称不能为空")
    @Size(max = 100, message = "名称长度不能超过100字符")
    String name,

    @NotNull(message = "战斗类型不能为空")
    BattleType battleType,

    String description,

    String damageFormula,

    String battleFlowRules,

    Integer turnTimeLimit,

    Integer maxTurns,

    Boolean enableEvasion,

    Boolean enableCriticalHit,

    Boolean enableCounterAttack
) {}