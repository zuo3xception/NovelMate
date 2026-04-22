package com.myagent.novelmate.application.dto.analysis;

import java.time.Instant;
import java.util.List;

public record BattleSceneResponse(
    Long id,
    String generatedContent,
    List<String> participantNames,
    String sceneType,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {}