package com.myagent.novelmate.application.dto.combat;

import java.time.Instant;
import java.util.List;

public record BattleSceneGenerateResponse(
    Long generationId,
    Long novelId,
    String generatedContent,
    String battleType,
    String modelName,
    Integer tokensUsed,
    List<String> usedSkills,
    Instant createdAt
) {}