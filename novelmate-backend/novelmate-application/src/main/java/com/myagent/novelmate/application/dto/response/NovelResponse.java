package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.novel.NovelStatus;

import java.time.Instant;

public record NovelResponse(
    Long id,
    Long userId,
    String title,
    String genre,
    String synopsis,
    Integer targetWordCount,
    Integer currentWordCount,
    NovelStatus status,
    String coverImage,
    Instant createdAt,
    Instant updatedAt
) {
    public static NovelResponse fromEntity(Novel novel) {
        return new NovelResponse(
            novel.getId(),
            novel.getUser() != null ? novel.getUser().getId() : null,
            novel.getTitle(),
            novel.getGenre(),
            novel.getSynopsis(),
            novel.getTargetWordCount(),
            novel.getCurrentWordCount(),
            novel.getStatus(),
            novel.getCoverImage(),
            novel.getCreatedAt(),
            novel.getUpdatedAt()
        );
    }
}