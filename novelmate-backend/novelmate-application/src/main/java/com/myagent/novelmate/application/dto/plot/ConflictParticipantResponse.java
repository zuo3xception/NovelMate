package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.conflict.ConflictParticipant;
import com.myagent.novelmate.domain.conflict.ParticipantSide;

public record ConflictParticipantResponse(
    Long id,
    Long conflictId,
    Long characterId,
    String characterName,
    ParticipantSide side
) {
    public static ConflictParticipantResponse fromEntity(ConflictParticipant participant) {
        return new ConflictParticipantResponse(
            participant.getId(),
            participant.getConflict().getId(),
            participant.getCharacter() != null ? participant.getCharacter().getId() : null,
            participant.getCharacter() != null ? participant.getCharacter().getName() : null,
            participant.getSide()
        );
    }
}