package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.cultivation.CultivationTechnique.TechniqueType;
import jakarta.validation.constraints.NotBlank;

public record TechniqueCreateRequest(
    Long systemId,
    @NotBlank String name,
    String grade,
    TechniqueType type,
    String effect,
    String requirements,
    String cultivationMethod,
    Integer minRealmLevel,
    Integer maxRealmLevel,
    String resourceRequirements,
    String specialEffects,
    Boolean isPublic
) {}