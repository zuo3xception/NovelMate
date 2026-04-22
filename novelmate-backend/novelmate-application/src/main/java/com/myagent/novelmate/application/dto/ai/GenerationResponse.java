package com.myagent.novelmate.application.dto.ai;

import com.myagent.novelmate.domain.ai.AiGenerationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record GenerationResponse(
    Long id,
    Long chapterId,
    String generatedContent,
    AiGenerationType generationType,
    String modelName,
    Integer tokensUsed,
    BigDecimal qualityScore,
    Boolean isAccepted,
    List<String> enhancementSources,
    String referenceWorkTitle,
    Instant createdAt
) {}