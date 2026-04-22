package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.artifact.Artifact;
import com.myagent.novelmate.domain.character.Character;

import java.time.Instant;

public record ArtifactResponse(
    Long id,
    Long novelId,
    Long artifactSystemId,
    String name,
    String grade,
    String artifactType,
    String effects,
    String requirements,
    Long ownerId,
    String ownerName,
    Instant createdAt,
    Instant updatedAt
) {
    public static ArtifactResponse fromEntity(Artifact artifact) {
        Character owner = artifact.getOwner();
        return new ArtifactResponse(
            artifact.getId(),
            artifact.getNovel().getId(),
            artifact.getArtifactSystem() != null ? artifact.getArtifactSystem().getId() : null,
            artifact.getName(),
            artifact.getGrade(),
            artifact.getArtifactType(),
            artifact.getEffects(),
            artifact.getRequirements(),
            owner != null ? owner.getId() : null,
            owner != null ? owner.getName() : null,
            artifact.getCreatedAt(),
            artifact.getUpdatedAt()
        );
    }
}