package com.myagent.novelmate.application.dto.ai;

import com.myagent.novelmate.domain.ai.ReferenceWork;

import java.time.Instant;
import java.util.List;

public record ReferenceWorkResponse(
    Long id,
    Long userId,
    String title,
    String author,
    String genre,
    String description,
    List<String> styleTags,
    String sampleText,
    Boolean isPublic,
    Instant createdAt
) {
    public static ReferenceWorkResponse fromEntity(ReferenceWork work) {
        return new ReferenceWorkResponse(
            work.getId(),
            work.getUserId(),
            work.getTitle(),
            work.getAuthor(),
            work.getGenre(),
            work.getDescription(),
            parseStyleTags(work.getStyleTags()),
            work.getSampleText(),
            work.getIsPublic(),
            work.getCreatedAt()
        );
    }

    private static List<String> parseStyleTags(String json) {
        if (json == null || json.isEmpty()) return List.of();
        try {
            // 简单解析 JSON 数组
            json = json.trim();
            if (json.startsWith("[") && json.endsWith("]")) {
                json = json.substring(1, json.length() - 1);
                if (json.isEmpty()) return List.of();
                return java.util.Arrays.stream(json.split(","))
                    .map(s -> s.trim().replace("\"", ""))
                    .filter(s -> !s.isEmpty())
                    .toList();
            }
        } catch (Exception e) {
            // ignore
        }
        return List.of();
    }
}