package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.interest.CharacterInterest;
import com.myagent.novelmate.domain.interest.InterestType;

import java.time.Instant;

public record InterestResponse(
    Long id,
    Long characterId,
    String characterName,
    InterestType interestType,
    String name,
    String description,
    Integer priority,
    Boolean isAchieved,
    Instant createdAt
) {
    public static InterestResponse fromEntity(CharacterInterest interest) {
        return new InterestResponse(
            interest.getId(),
            interest.getCharacter().getId(),
            interest.getCharacter().getName(),
            interest.getInterestType(),
            interest.getName(),
            interest.getDescription(),
            interest.getPriority(),
            interest.getIsAchieved(),
            interest.getCreatedAt()
        );
    }
}