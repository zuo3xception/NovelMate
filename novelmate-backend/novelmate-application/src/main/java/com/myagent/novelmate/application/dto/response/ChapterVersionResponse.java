package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.chapter.ChapterVersion;

import java.time.Instant;

public record ChapterVersionResponse(
    Long id,
    Long chapterId,
    Integer versionNumber,
    String content,
    Integer wordCount,
    String changeSummary,
    Instant createdAt
) {
    public static ChapterVersionResponse fromEntity(ChapterVersion version) {
        return new ChapterVersionResponse(
            version.getId(),
            version.getChapter() != null ? version.getChapter().getId() : null,
            version.getVersionNumber(),
            version.getContentSnapshot(),
            version.getWordCount(),
            version.getNote(),
            version.getCreatedAt()
        );
    }
}