package com.myagent.novelmate.application.dto.analysis;

import com.myagent.novelmate.domain.analysis.FileFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 导入小说请求
 */
public record ImportNovelRequest(
    @NotBlank(message = "小说标题不能为空")
    String novelTitle,

    @NotNull(message = "文件格式不能为空")
    FileFormat fileFormat
) {}