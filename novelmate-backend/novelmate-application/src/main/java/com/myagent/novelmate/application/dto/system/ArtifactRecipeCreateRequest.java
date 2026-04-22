package com.myagent.novelmate.application.dto.system;

public record ArtifactRecipeCreateRequest(
    Long artifactId,
    Long novelId,
    String method,
    String materials,
    String steps,
    Integer requiredDays,
    Integer successRate,
    String failureConsequence,
    String prerequisites
) {}