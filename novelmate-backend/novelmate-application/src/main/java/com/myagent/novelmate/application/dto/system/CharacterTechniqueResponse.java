package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.cultivation.CharacterTechnique;
import com.myagent.novelmate.domain.cultivation.CultivationTechnique.TechniqueType;
import java.time.Instant;

public record CharacterTechniqueResponse(
    Long id,
    Long characterId,
    Long techniqueId,
    String techniqueName,
    String techniqueGrade,
    TechniqueType techniqueType,
    Integer masteryLevel,
    Integer masteryProgress,
    Boolean isPrimary,
    Instant startTime,
    String notes,
    Instant createdAt
) {
    public static CharacterTechniqueResponse fromEntity(CharacterTechnique ct) {
        return new CharacterTechniqueResponse(
            ct.getId(),
            ct.getCharacterId(),
            ct.getTechnique().getId(),
            ct.getTechnique().getName(),
            ct.getTechnique().getGrade(),
            ct.getTechnique().getType(),
            ct.getMasteryLevel(),
            ct.getMasteryProgress(),
            ct.getIsPrimary(),
            ct.getStartTime(),
            ct.getNotes(),
            ct.getCreatedAt()
        );
    }
}