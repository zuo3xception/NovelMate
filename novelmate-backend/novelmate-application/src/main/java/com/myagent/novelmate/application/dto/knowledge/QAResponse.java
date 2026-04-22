package com.myagent.novelmate.application.dto.knowledge;

import java.util.List;
import java.util.Map;

/**
 * AI问答响应DTO
 */
public record QAResponse(
    String answer,
    List<Map<String, Object>> sources,
    Double confidence
) {}