package com.myagent.novelmate.application.dto.analysis;

import com.myagent.novelmate.domain.analysis.CharacterArcAnalysis;
import java.time.Instant;

public record CharacterArcAnalysisResponse(
    Long characterId,
    String characterName,
    String arcType,
    String initialState,
    String turningPoints,
    String finalState,
    String growthAnalysis,
    String keyEvents,
    Instant analyzedAt
) {
    public static CharacterArcAnalysisResponse fromEntity(CharacterArcAnalysis a) {
        return new CharacterArcAnalysisResponse(
                a.getCharacter().getId(),
                a.getCharacter().getName(),
                a.getArcType(),
                a.getInitialState(),
                a.getTurningPoints(),
                a.getFinalState(),
                a.getGrowthAnalysis(),
                a.getKeyEvents(),
                a.getAnalyzedAt()
        );
    }
}