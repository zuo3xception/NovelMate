package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.interest.CharacterInterestRelation;
import com.myagent.novelmate.domain.interest.RelationType;
import com.myagent.novelmate.domain.interest.StrengthLevel;
import com.myagent.novelmate.domain.interest.StabilityLevel;

import java.time.Instant;

public record InterestRelationResponse(
    Long id,
    Long character1Id,
    String character1Name,
    Long character2Id,
    String character2Name,
    RelationType relationType,
    StrengthLevel strength,
    StabilityLevel stability,
    String description,
    Long conflictId,
    Instant createdAt
) {
    public static InterestRelationResponse fromEntity(CharacterInterestRelation relation) {
        return new InterestRelationResponse(
            relation.getId(),
            relation.getCharacter1().getId(),
            relation.getCharacter1().getName(),
            relation.getCharacter2().getId(),
            relation.getCharacter2().getName(),
            relation.getRelationType(),
            relation.getStrength(),
            relation.getStability(),
            relation.getDescription(),
            relation.getConflict() != null ? relation.getConflict().getId() : null,
            relation.getCreatedAt()
        );
    }
}