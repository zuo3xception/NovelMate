package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ReferenceWorkCreateRequest(
    @NotBlank(message = "作品标题不能为空")
    @Size(max = 200, message = "作品标题长度不能超过200字符")
    String title,

    @Size(max = 100, message = "作者名称长度不能超过100字符")
    String author,

    @Size(max = 50, message = "题材类型长度不能超过50字符")
    String genre,

    String description,

    List<String> styleTags,

    String sampleText,

    Boolean isPublic
) {}