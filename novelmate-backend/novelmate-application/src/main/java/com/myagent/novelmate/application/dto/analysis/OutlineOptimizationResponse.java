package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record OutlineOptimizationResponse(
    List<OutlineIssue> issues,
    List<OutlineImprovement> improvements,
    String overallSuggestion
) {
    public record OutlineIssue(
        String type,
        String location,
        String description,
        String severity
    ) {}

    public record OutlineImprovement(
        String location,
        String current,
        String suggested,
        String reason
    ) {}
}