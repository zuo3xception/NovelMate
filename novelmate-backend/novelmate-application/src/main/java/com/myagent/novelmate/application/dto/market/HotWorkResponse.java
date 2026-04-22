package com.myagent.novelmate.application.dto.market;

import com.myagent.novelmate.domain.market.HotWork;

import java.time.Instant;
import java.util.List;

/**
 * 热门作品响应
 */
public record HotWorkResponse(
    Long id,
    String title,
    String author,
    String genre,
    String platform,
    Integer heatScore,
    Integer wordCount,
    Integer chapterCount,
    String description,
    List<String> tags,
    Integer ranking,
    Instant dataDate,
    Instant createdAt
) {
    public static HotWorkResponse fromEntity(HotWork entity) {
        List<String> tagList = entity.getTags() != null
            ? parseJsonArray(entity.getTags())
            : List.of();

        return new HotWorkResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getAuthor(),
            entity.getGenre(),
            entity.getPlatform(),
            entity.getHeatScore(),
            entity.getWordCount(),
            entity.getChapterCount(),
            entity.getDescription(),
            tagList,
            entity.getRanking(),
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