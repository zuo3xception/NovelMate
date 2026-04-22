package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.infoboundary.InfoSharing;

import java.time.Instant;
import java.time.LocalDateTime;

public record InfoSharingResponse(
    Long id,
    Long fromCharacterId,
    String fromCharacterName,
    Long toCharacterId,
    String toCharacterName,
    Long infoBoundaryId,
    LocalDateTime sharedAt,
    String method,
    Instant createdAt
) {
    public static InfoSharingResponse fromEntity(InfoSharing sharing) {
        return new InfoSharingResponse(
            sharing.getId(),
            sharing.getFromCharacter().getId(),
            sharing.getFromCharacter().getName(),
            sharing.getToCharacter().getId(),
            sharing.getToCharacter().getName(),
            sharing.getInfoBoundary().getId(),
            sharing.getSharedAt(),
            sharing.getMethod(),
            sharing.getCreatedAt()
        );
    }
}