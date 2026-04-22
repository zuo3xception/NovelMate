package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.cultivation.CultivationTechnique;
import com.myagent.novelmate.domain.cultivation.CultivationTechnique.TechniqueType;
import java.time.Instant;

public record TechniqueResponse(
    Long id,
    Long systemId,
    String systemName,
    String name,
    String grade,
    TechniqueType type,
    String effect,
    String requirements,
    String cultivationMethod,
    Integer minRealmLevel,
    Integer maxRealmLevel,
    String resourceRequirements,
    String specialEffects,
    Boolean isPublic,
    Instant createdAt
) {
    public static TechniqueResponse fromEntity(CultivationTechnique t) {
        return new TechniqueResponse(
            t.getId(),
            t.getSystem() != null ? t.getSystem().getId() : null,
            t.getSystem() != null ? t.getSystem().getName() : null,
            t.getName(),
            t.getGrade(),
            t.getType(),
            t.getEffect(),
            t.getRequirements(),
            t.getCultivationMethod(),
            t.getMinRealmLevel(),
            t.getMaxRealmLevel(),
            t.getResourceRequirements(),
            t.getSpecialEffects(),
            t.getIsPublic(),
            t.getCreatedAt()
        );
    }
}