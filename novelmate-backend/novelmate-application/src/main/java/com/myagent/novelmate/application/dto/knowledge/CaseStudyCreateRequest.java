package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 创建案例研究请求DTO
 */
public record CaseStudyCreateRequest(
    @NotBlank(message = "作品标题不能为空")
    @Size(max = 200, message = "作品标题不能超过200字符")
    String workTitle,

    @Size(max = 100, message = "作者名不能超过100字符")
    String author,

    @NotBlank(message = "题材不能为空")
    @Size(max = 50, message = "题材不能超过50字符")
    String genre,

    @NotBlank(message = "分析类型不能为空")
    @Size(max = 50, message = "分析类型不能超过50字符")
    String analysisType,

    String overview,
    List<String> highlights,
    String techniqueAnalysis,
    List<String> keyTakeaways,
    Double educationalValue,

    @Size(max = 20, message = "难度级别不能超过20字符")
    String difficultyLevel,
    Integer estimatedStudyTime
) {}