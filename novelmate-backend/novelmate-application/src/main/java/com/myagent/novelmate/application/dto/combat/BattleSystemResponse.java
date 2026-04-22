package com.myagent.novelmate.application.dto.combat;

import com.myagent.novelmate.domain.combat.BattleSystem;
import com.myagent.novelmate.domain.combat.BattleType;

import java.time.Instant;
import java.util.List;

public record BattleSystemResponse(
    Long id,
    Long novelId,
    String name,
    BattleType battleType,
    String battleTypeDisplayName,
    String description,
    String damageFormula,
    String battleFlowRules,
    Integer turnTimeLimit,
    Integer maxTurns,
    Boolean enableEvasion,
    Boolean enableCriticalHit,
    Boolean enableCounterAttack,
    List<SkillResponse> skills,
    Instant createdAt,
    Instant updatedAt
) {
    public static BattleSystemResponse fromEntity(BattleSystem system) {
        List<SkillResponse> skillResponses = system.getSkills().stream()
            .map(SkillResponse::fromEntity)
            .toList();

        return new BattleSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getName(),
            system.getBattleType(),
            system.getBattleType().getDisplayName(),
            system.getDescription(),
            system.getDamageFormula(),
            system.getBattleFlowRules(),
            system.getTurnTimeLimit(),
            system.getMaxTurns(),
            system.getEnableEvasion(),
            system.getEnableCriticalHit(),
            system.getEnableCounterAttack(),
            skillResponses,
            system.getCreatedAt(),
            system.getUpdatedAt()
        );
    }
}