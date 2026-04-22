package com.myagent.novelmate.application.dto.inspiration;

import com.myagent.novelmate.domain.inspiration.InspirationSource;
import com.myagent.novelmate.domain.inspiration.InspirationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record InspirationCreateRequest(
    InspirationType type,

    InspirationSource source,

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200字符")
    String title,

    String content,

    Map<String, Object> tags,

    Map<String, Object> metadata,

    @Size(max = 500, message = "图片URL长度不能超过500字符")
    String imageUrl,

    @Size(max = 500, message = "参考URL长度不能超过500字符")
    String referenceUrl
) {}