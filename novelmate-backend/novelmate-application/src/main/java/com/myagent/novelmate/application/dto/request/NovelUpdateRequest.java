package com.myagent.novelmate.application.dto.request;

import com.myagent.novelmate.domain.novel.NovelStatus;
import jakarta.validation.constraints.Size;

public record NovelUpdateRequest(
    @Size(min = 1, max = 200, message = "标题长度必须在1-200字符之间")
    String title,

    String genre,

    String synopsis,

    Integer targetWordCount,

    NovelStatus status,

    String coverImage
) {}