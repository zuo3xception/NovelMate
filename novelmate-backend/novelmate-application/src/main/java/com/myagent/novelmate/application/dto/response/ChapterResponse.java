package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.chapter.ChapterStatus;

import java.time.Instant;

public record ChapterResponse(
    Long id,
    Long novelId,
    Long volumeId,  // 所属卷ID
    Integer chapterNumber,
    String title,
    String content,
    Integer wordCount,
    ChapterStatus status,
    Instant createdAt,
    Instant updatedAt
) {
    public static ChapterResponse fromEntity(Chapter chapter) {
        return new ChapterResponse(
            chapter.getId(),
            chapter.getNovel() != null ? chapter.getNovel().getId() : null,
            chapter.getVolume() != null ? chapter.getVolume().getId() : null,
            chapter.getChapterNumber(),
            chapter.getTitle(),
            chapter.getContent(),
            chapter.getWordCount(),
            chapter.getStatus(),
            chapter.getCreatedAt(),
            chapter.getUpdatedAt()
        );
    }
}