package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.system.ArtifactRecipe;
import java.time.Instant;

public record ArtifactRecipeResponse(
    Long id,
    Long artifactId,
    Long novelId,
    String method,
    String materials,
    String steps,
    Integer requiredDays,
    Integer successRate,
    String failureConsequence,
    String prerequisites,
    Instant createdAt
) {
    public static ArtifactRecipeResponse fromEntity(ArtifactRecipe r) {
        return new ArtifactRecipeResponse(
                r.getId(),
                r.getArtifactId(),
                r.getNovelId(),
                r.getMethod(),
                r.getMaterials(),
                r.getSteps(),
                r.getRequiredDays(),
                r.getSuccessRate(),
                r.getFailureConsequence(),
                r.getPrerequisites(),
                r.getCreatedAt()
        );
    }
}