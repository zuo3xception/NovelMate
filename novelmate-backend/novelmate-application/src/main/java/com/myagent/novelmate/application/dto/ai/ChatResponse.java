package com.myagent.novelmate.application.dto.ai;

import java.time.Instant;

public record ChatResponse(
    Long characterId,
    String characterName,
    String response,
    String contextSummary,
    Instant createdAt
) {}