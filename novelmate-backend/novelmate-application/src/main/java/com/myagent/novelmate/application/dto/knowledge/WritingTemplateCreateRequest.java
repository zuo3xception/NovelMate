package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

/**
 * 创建写作模板请求DTO
 */
public record WritingTemplateCreateRequest(
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 200, message = "模板名称不能超过200字符")
    String name,

    @NotBlank(message = "模板分类不能为空")
    @Size(max = 50, message = "模板分类不能超过50字符")
    String category,

    @Size(max = 50, message = "适用题材不能超过50字符")
    String genre,

    String description,

    Map<String, Object> templateStructure,

    String usageGuide,
    String example,
    List<String> tips,

    @Size(max = 20, message = "难度级别不能超过20字符")
    String difficulty,
    Integer estimatedTime
) {}