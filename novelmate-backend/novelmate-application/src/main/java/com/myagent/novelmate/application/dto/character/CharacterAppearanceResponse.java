package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.CharacterAppearance;
import java.time.Instant;

public record CharacterAppearanceResponse(
    Long id,
    Long characterId,
    Long chapterId,
    Integer chapterNumber,
    String chapterTitle,
    String appearanceType,
    String plotSummary,
    Integer appearanceCount,
    String keyActions,
    Instant createdAt
) {
    public static CharacterAppearanceResponse fromEntity(CharacterAppearance ca) {
        return new CharacterAppearanceResponse(
                ca.getId(),
                ca.getCharacter().getId(),
                ca.getChapter().getId(),
                ca.getChapter().getChapterNumber(),
                ca.getChapter().getTitle(),
                ca.getAppearanceType(),
                ca.getPlotSummary(),
                ca.getAppearanceCount(),
                ca.getKeyActions(),
                ca.getCreatedAt()
        );
    }
}