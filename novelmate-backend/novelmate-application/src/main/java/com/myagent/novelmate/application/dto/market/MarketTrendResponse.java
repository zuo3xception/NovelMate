package com.myagent.novelmate.application.dto.market;

import com.myagent.novelmate.domain.market.MarketTrend;

import java.time.Instant;
import java.util.List;

/**
 * 市场趋势响应
 */
public record MarketTrendResponse(
    Long id,
    String genre,
    Double trendScore,
    Integer heatValue,
    Double weekChange,
    Double monthChange,
    String description,
    List<String> keywords,
    Instant dataDate,
    Instant createdAt
) {
    public static MarketTrendResponse fromEntity(MarketTrend entity) {
        List<String> keywordList = entity.getKeywords() != null
            ? parseJsonArray(entity.getKeywords())
            : List.of();

        return new MarketTrendResponse(
            entity.getId(),
            entity.getGenre(),
            entity.getTrendScore(),
            entity.getHeatValue(),
            entity.getWeekChange(),
            entity.getMonthChange(),
            entity.getDescription(),
            keywordList,
            entity.getDataDate(),
            entity.getCreatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}