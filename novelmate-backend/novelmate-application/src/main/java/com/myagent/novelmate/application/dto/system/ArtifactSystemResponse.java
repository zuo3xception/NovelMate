package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.artifact.ArtifactSystem;

import java.time.Instant;

public record ArtifactSystemResponse(
    Long id,
    Long novelId,
    String name,
    String gradeSystem,
    String description,
    Instant createdAt
) {
    public static ArtifactSystemResponse fromEntity(ArtifactSystem system) {
        return new ArtifactSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getName(),
            system.getGradeSystem(),
            system.getDescription(),
            system.getCreatedAt()
        );
    }
}