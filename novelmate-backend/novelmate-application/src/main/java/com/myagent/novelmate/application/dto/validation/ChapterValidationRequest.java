package com.myagent.novelmate.application.dto.validation;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 章节校验请求
 */
public record ChapterValidationRequest(
    @NotNull
    Long chapterId,

    List<String> validationTypes,

    boolean checkOutline,
    boolean checkCharacter,
    boolean checkWorld,
    boolean checkTimeline,
    boolean checkPlot,

    String customPrompt
) {
    /**
     * 校验类型
     */
    public enum ChapterValidationType {
        OUTLINE_MATCH,
        CHARACTER_CONSISTENCY,
        WORLD_CONSISTENCY,
        TIMELINE_CONSISTENCY,
        PLOT_COHERENCE,
        ALL
    }
}