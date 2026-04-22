package com.myagent.novelmate.application.dto.analysis;

import com.myagent.novelmate.domain.analysis.FileFormat;
import com.myagent.novelmate.domain.analysis.ImportStatus;
import com.myagent.novelmate.domain.analysis.ImportedNovel;

import java.time.Instant;

/**
 * 导入小说响应
 */
public record ImportNovelResponse(
    Long id,
    Long userId,
    String originalFileName,
    FileFormat fileFormat,
    ImportStatus status,
    String novelTitle,
    Integer totalChapters,
    Integer totalWords,
    Instant createdAt
) {
    public static ImportNovelResponse fromEntity(ImportedNovel entity) {
        return new ImportNovelResponse(
            entity.getId(),
            entity.getUserId(),
            entity.getOriginalFileName(),
            entity.getFileFormat(),
            entity.getStatus(),
            entity.getNovelTitle(),
            entity.getTotalChapters(),
            entity.getTotalWords(),
            entity.getCreatedAt()
        );
    }
}