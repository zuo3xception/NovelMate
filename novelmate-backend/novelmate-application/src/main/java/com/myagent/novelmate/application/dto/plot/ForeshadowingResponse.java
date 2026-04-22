package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.foreshadowing.Foreshadowing;
import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.foreshadowing.ImportanceLevel;

import java.time.Instant;

public record ForeshadowingResponse(
    Long id,
    Long novelId,
    String name,
    String foreshadowingType,
    String content,
    ForeshadowingStatus status,
    ImportanceLevel importance,
    Long plantedChapterId,
    String plantedChapterTitle,
    Long expectedRevealChapterId,
    String expectedRevealChapterTitle,
    Long actualRevealChapterId,
    String actualRevealChapterTitle,
    Integer reminderThresholdChapter,
    String notes,
    Instant createdAt
) {
    public static ForeshadowingResponse fromEntity(Foreshadowing fw) {
        return new ForeshadowingResponse(
            fw.getId(),
            fw.getNovel().getId(),
            fw.getName(),
            fw.getForeshadowingType(),
            fw.getContent(),
            fw.getStatus(),
            fw.getImportance(),
            fw.getPlantedChapter() != null ? fw.getPlantedChapter().getId() : null,
            fw.getPlantedChapter() != null ? fw.getPlantedChapter().getTitle() : null,
            fw.getExpectedRevealChapter() != null ? fw.getExpectedRevealChapter().getId() : null,
            fw.getExpectedRevealChapter() != null ? fw.getExpectedRevealChapter().getTitle() : null,
            fw.getActualRevealChapter() != null ? fw.getActualRevealChapter().getId() : null,
            fw.getActualRevealChapter() != null ? fw.getActualRevealChapter().getTitle() : null,
            fw.getReminderThresholdChapter(),
            fw.getNotes(),
            fw.getCreatedAt()
        );
    }
}