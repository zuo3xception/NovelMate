package com.myagent.novelmate.application.dto.market;

import com.myagent.novelmate.domain.market.StoryTrope;

import java.time.Instant;
import java.util.List;

/**
 * 故事套路响应
 */
public record StoryTropeResponse(
    Long id,
    String tropeName,
    String category,
    String genre,
    String description,
    Double popularityScore,
    Integer usageCount,
    String trendDirection,
    List<String> exampleWorks,
    List<String> keyElements,
    List<String> variationSuggestions,
    Instant createdAt,
    Instant updatedAt
) {
    public static StoryTropeResponse fromEntity(StoryTrope entity) {
        return new StoryTropeResponse(
            entity.getId(),
            entity.getTropeName(),
            entity.getCategory(),
            entity.getGenre(),
            entity.getDescription(),
            entity.getPopularityScore(),
            entity.getUsageCount(),
            entity.getTrendDirection(),
            parseJsonArray(entity.getExampleWorks()),
            parseJsonArray(entity.getKeyElements()),
            parseJsonArray(entity.getVariationSuggestions()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}