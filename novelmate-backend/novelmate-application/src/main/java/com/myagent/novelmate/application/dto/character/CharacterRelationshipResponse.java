package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.CharacterRelationship;

import java.time.Instant;

public record CharacterRelationshipResponse(
    Long id,
    Long characterId,
    Long relatedCharacterId,
    String relatedCharacterName,
    String relationshipType,
    String description,
    Instant createdAt
) {
    public static CharacterRelationshipResponse fromEntity(CharacterRelationship rel) {
        return new CharacterRelationshipResponse(
            rel.getId(),
            rel.getCharacter().getId(),
            rel.getRelatedCharacter().getId(),
            rel.getRelatedCharacter().getName(),
            rel.getRelationshipType(),
            rel.getDescription(),
            rel.getCreatedAt()
        );
    }
}