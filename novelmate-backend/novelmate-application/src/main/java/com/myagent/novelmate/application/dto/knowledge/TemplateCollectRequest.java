package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.Size;

/**
 * 模板收藏请求DTO
 */
public record TemplateCollectRequest(
    @Size(max = 500, message = "笔记不能超过500字符")
    String notes
) {}