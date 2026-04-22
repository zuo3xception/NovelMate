package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.conflict.ConflictChapter;
import com.myagent.novelmate.domain.conflict.ConflictPhase;

public record ConflictChapterResponse(
    Long id,
    Long conflictId,
    Long chapterId,
    String chapterTitle,
    ConflictPhase phase
) {
    public static ConflictChapterResponse fromEntity(ConflictChapter cc) {
        return new ConflictChapterResponse(
            cc.getId(),
            cc.getConflict().getId(),
            cc.getChapter().getId(),
            cc.getChapter().getTitle(),
            cc.getPhase()
        );
    }
}