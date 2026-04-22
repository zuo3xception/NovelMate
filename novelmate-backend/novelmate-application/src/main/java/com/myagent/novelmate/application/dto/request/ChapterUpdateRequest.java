package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.Size;

public record ChapterUpdateRequest(
    @Size(min = 1, max = 200, message = "标题长度必须在1-200字符之间")
    String title,

    String content,

    String changeSummary,

    Boolean createVersion
) {
    public ChapterUpdateRequest(String title, String content, String changeSummary) {
        this(title, content, changeSummary, true);
    }
}