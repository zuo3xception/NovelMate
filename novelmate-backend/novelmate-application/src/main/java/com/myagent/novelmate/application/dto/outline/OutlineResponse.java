package com.myagent.novelmate.application.dto.outline;

import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.outline.Outline;
import com.myagent.novelmate.domain.outline.OutlineType;

import java.time.Instant;
import java.util.List;

public record OutlineResponse(
    Long id,
    Long novelId,
    Long parentId,
    OutlineType type,
    String title,
    String content,
    Integer sortOrder,
    Integer startChapterNumber,
    Integer endChapterNumber,
    Long volumeId,
    List<Long> characterIds,
    Instant createdAt,
    Instant updatedAt,
    List<OutlineResponse> children
) {
    public static OutlineResponse fromEntity(Outline outline) {
        return new OutlineResponse(
            outline.getId(),
            outline.getNovel().getId(),
            outline.getParent() != null ? outline.getParent().getId() : null,
            outline.getType(),
            outline.getTitle(),
            outline.getContent(),
            outline.getSortOrder(),
            outline.getStartChapterNumber(),
            outline.getEndChapterNumber(),
            outline.getVolume() != null ? outline.getVolume().getId() : null,
            outline.getCharacters().stream().map(Character::getId).toList(),
            outline.getCreatedAt(),
            outline.getUpdatedAt(),
            outline.getChildren().stream()
                .map(OutlineResponse::fromEntity)
                .toList()
        );
    }
}