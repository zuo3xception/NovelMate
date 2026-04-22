package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.infoboundary.InfoStatus;
import com.myagent.novelmate.domain.infoboundary.CharacterInfoBoundary;

import java.time.Instant;
import java.time.LocalDateTime;

public record InfoBoundaryResponse(
    Long id,
    Long characterId,
    String characterName,
    String infoType,
    String infoContent,
    InfoStatus infoStatus,
    LocalDateTime acquiredAt,
    String source,
    Instant createdAt
) {
    public static InfoBoundaryResponse fromEntity(CharacterInfoBoundary boundary) {
        return new InfoBoundaryResponse(
            boundary.getId(),
            boundary.getCharacter().getId(),
            boundary.getCharacter().getName(),
            boundary.getInfoType(),
            boundary.getInfoContent(),
            boundary.getInfoStatus(),
            boundary.getAcquiredAt(),
            boundary.getSource(),
            boundary.getCreatedAt()
        );
    }
}