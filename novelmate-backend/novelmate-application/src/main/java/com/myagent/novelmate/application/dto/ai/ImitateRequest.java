package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.Min;

public record ImitateRequest(
    Long referenceWorkId,

    String genre,

    @Min(value = 100, message = "目标字数至少为 100")
    Integer targetWordCount
) {
    public ImitateRequest {
        if (targetWordCount == null) targetWordCount = 500;
    }
}