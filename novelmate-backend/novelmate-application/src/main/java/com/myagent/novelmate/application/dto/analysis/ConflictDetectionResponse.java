package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record ConflictDetectionResponse(
    List<ConflictItem> conflicts,
    String analysisSummary
) {
    public record ConflictItem(
        String conflictName,
        String conflictType,      // PERSON_VS_PERSON, PERSON_VS_ENV, PERSON_VS_SELF, PERSON_VS_SOCIETY
        String description,
        List<String> participants,
        String intensity,         // low, medium, high
        String potentialDevelopment
    ) {}
}