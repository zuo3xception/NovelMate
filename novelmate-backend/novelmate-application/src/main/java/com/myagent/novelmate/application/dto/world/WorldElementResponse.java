package com.myagent.novelmate.application.dto.world;

import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.domain.world.WorldElementType;

import java.time.Instant;

public record WorldElementResponse(
    Long id,
    Long novelId,
    WorldElementType type,
    String name,
    String description,
    String metadata,
    String imageUrl,
    Instant createdAt,
    Instant updatedAt
) {
    public static WorldElementResponse fromEntity(WorldElement element) {
        return new WorldElementResponse(
            element.getId(),
            element.getNovel().getId(),
            element.getType(),
            element.getName(),
            element.getDescription(),
            element.getMetadata(),
            element.getImageUrl(),
            element.getCreatedAt(),
            element.getUpdatedAt()
        );
    }
}