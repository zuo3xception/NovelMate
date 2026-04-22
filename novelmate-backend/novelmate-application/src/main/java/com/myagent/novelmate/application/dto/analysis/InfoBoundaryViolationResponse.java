package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record InfoBoundaryViolationResponse(
    Long characterId,
    String characterName,
    List<ViolationDetail> violations,
    boolean hasViolation
) {}