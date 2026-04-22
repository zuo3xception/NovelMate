package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.LearningPath;
import com.myagent.novelmate.common.util.JsonUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * 学习路径响应DTO
 */
public record LearningPathResponse(
    Long id,
    String name,
    String description,
    String targetAudience,
    Integer estimatedHours,
    List<Map<String, Object>> steps,
    Instant createdAt,
    Instant updatedAt
) {
    @SuppressWarnings("unchecked")
    public static LearningPathResponse fromEntity(LearningPath entity) {
        return new LearningPathResponse(
            entity.getId(),
            entity.getName(),
            entity.getDescription(),
            entity.getTargetAudience(),
            entity.getEstimatedHours(),
            parseJsonSteps(entity.getSteps()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> parseJsonSteps(String json) {
        if (json == null || json.isBlank()) return List.of();
        // 使用 JsonUtils 解析，但需要特殊处理
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(
                json, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}