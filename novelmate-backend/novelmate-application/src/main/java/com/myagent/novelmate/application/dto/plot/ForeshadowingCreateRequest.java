package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.foreshadowing.ImportanceLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForeshadowingCreateRequest(
    @NotBlank(message = "伏笔名称不能为空")
    @Size(max = 200, message = "伏笔名称长度不能超过200字符")
    String name,

    @NotBlank(message = "伏笔类型不能为空")
    @Size(max = 50, message = "伏笔类型长度不能超过50字符")
    String foreshadowingType,

    @NotBlank(message = "伏笔内容不能为空")
    String content,

    ForeshadowingStatus status,

    ImportanceLevel importance,

    Long plantedChapterId,

    Long expectedRevealChapterId,

    Integer reminderThresholdChapter,

    String notes
) {}