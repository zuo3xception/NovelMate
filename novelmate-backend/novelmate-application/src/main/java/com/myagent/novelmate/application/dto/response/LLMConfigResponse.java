package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.user.LLMConfig;

import java.time.Instant;

public record LLMConfigResponse(
    Long id,
    String provider,
    String modelName,
    String apiBase,
    Boolean isDefault,
    String configJson,
    Instant createdAt
) {
    public static LLMConfigResponse fromEntity(LLMConfig config) {
        return new LLMConfigResponse(
            config.getId(),
            config.getProvider().getValue(),
            config.getModelName(),
            config.getApiBase(),
            config.getIsDefault(),
            config.getConfigJson(),
            config.getCreatedAt()
        );
    }
}