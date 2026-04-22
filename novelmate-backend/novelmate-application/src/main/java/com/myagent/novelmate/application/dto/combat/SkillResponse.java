package com.myagent.novelmate.application.dto.combat;

import com.myagent.novelmate.domain.combat.Skill;
import com.myagent.novelmate.domain.combat.SkillType;

import java.time.Instant;

public record SkillResponse(
    Long id,
    Long battleSystemId,
    String name,
    SkillType skillType,
    String skillTypeDisplayName,
    String level,
    String effects,
    String damageParams,
    Integer cost,
    String costType,
    Integer cooldown,
    Integer range,
    Integer areaOfEffect,
    String learningConditions,
    String description,
    Instant createdAt,
    Instant updatedAt
) {
    public static SkillResponse fromEntity(Skill skill) {
        return new SkillResponse(
            skill.getId(),
            skill.getBattleSystem().getId(),
            skill.getName(),
            skill.getSkillType(),
            skill.getSkillType().getDisplayName(),
            skill.getLevel(),
            skill.getEffects(),
            skill.getDamageParams(),
            skill.getCost(),
            skill.getCostType(),
            skill.getCooldown(),
            skill.getSkillRange(),
            skill.getAreaOfEffect(),
            skill.getLearningConditions(),
            skill.getDescription(),
            skill.getCreatedAt(),
            skill.getUpdatedAt()
        );
    }
}