package com.myagent.novelmate.application.dto.combat;

import com.myagent.novelmate.domain.combat.CharacterSkill;

import java.time.Instant;

public record CharacterSkillResponse(
    Long id,
    Long characterId,
    String characterName,
    Long skillId,
    String skillName,
    String skillType,
    String skillLevel,
    Integer proficiencyLevel,
    Integer proficiencyProgress,
    Boolean isPrimary,
    Integer usageCount,
    Instant lastUsedAt,
    String learningNotes,
    Instant createdAt,
    Instant updatedAt
) {
    public static CharacterSkillResponse fromEntity(CharacterSkill characterSkill) {
        return new CharacterSkillResponse(
            characterSkill.getId(),
            characterSkill.getCharacter().getId(),
            characterSkill.getCharacter().getName(),
            characterSkill.getSkill().getId(),
            characterSkill.getSkill().getName(),
            characterSkill.getSkill().getSkillType().getDisplayName(),
            characterSkill.getSkill().getLevel(),
            characterSkill.getProficiencyLevel(),
            characterSkill.getProficiencyProgress(),
            characterSkill.getIsPrimary(),
            characterSkill.getUsageCount(),
            characterSkill.getLastUsedAt(),
            characterSkill.getLearningNotes(),
            characterSkill.getCreatedAt(),
            characterSkill.getUpdatedAt()
        );
    }
}