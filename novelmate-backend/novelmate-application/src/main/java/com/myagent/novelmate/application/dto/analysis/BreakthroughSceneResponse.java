package com.myagent.novelmate.application.dto.analysis;

import java.time.Instant;

public record BreakthroughSceneResponse(
    Long id,
    String generatedContent,
    String characterName,
    String fromRealm,
    String toRealm,
    String breakthroughType,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {}