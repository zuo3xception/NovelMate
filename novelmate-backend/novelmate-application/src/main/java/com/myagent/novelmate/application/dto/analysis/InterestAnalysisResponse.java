package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record InterestAnalysisResponse(
    Long characterId,
    String characterName,
    List<InterestAlignment> alignments,
    String overallAnalysis,
    boolean hasIssue
) {
    public record InterestAlignment(
        String interestType,
        String characterGoal,
        String observedBehavior,
        String alignmentStatus,  // aligned, misaligned, neutral
        String suggestion
    ) {}
}