package com.myagent.novelmate.application.dto.request;

import com.myagent.novelmate.domain.novel.NovelStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NovelCreateRequest(
    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 200, message = "标题长度必须在1-200字符之间")
    String title,

    @Size(max = 50, message = "类型长度不能超过50字符")
    String genre,

    String synopsis,

    Integer targetWordCount,

    NovelStatus status,

    String coverImage
) {}