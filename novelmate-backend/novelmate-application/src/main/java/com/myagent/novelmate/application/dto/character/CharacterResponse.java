package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.character.Gender;

import java.time.Instant;

public record CharacterResponse(
    Long id,
    Long novelId,
    String name,
    String age,
    Gender gender,
    String identity,
    String personality,
    String appearance,
    String background,
    String avatar,
    Instant createdAt,
    Instant updatedAt
) {
    public static CharacterResponse fromEntity(Character character) {
        return new CharacterResponse(
            character.getId(),
            character.getNovel().getId(),
            character.getName(),
            character.getAge(),
            character.getGender(),
            character.getIdentity(),
            character.getPersonality(),
            character.getAppearance(),
            character.getBackground(),
            character.getAvatar(),
            character.getCreatedAt(),
            character.getUpdatedAt()
        );
    }
}