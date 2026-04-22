package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 创建术语请求DTO
 */
public record TermCreateRequest(
    @NotBlank(message = "术语名称不能为空")
    @Size(max = 100, message = "术语名称不能超过100字符")
    String term,

    @NotBlank(message = "术语定义不能为空")
    String definition,

    @Size(max = 2000, message = "示例不能超过2000字符")
    String example,

    List<String> relatedTerms,

    @Size(max = 50, message = "分类不能超过50字符")
    String category
) {}