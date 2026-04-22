package com.myagent.novelmate.application.dto.outline;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OutlineCreateRequest(
    Long parentId,

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200字符")
    String title,

    String content,

    Integer sortOrder,

    Integer startChapterNumber,

    Integer endChapterNumber,

    Long volumeId,

    List<Long> characterIds
) {}