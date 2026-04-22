package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChapterCreateRequest(
    @NotBlank(message = "章节标题不能为空")
    @Size(min = 1, max = 200, message = "标题长度必须在1-200字符之间")
    String title,

    String content,

    String changeSummary,

    Long volumeId  // 所属卷ID，可为空
) {}