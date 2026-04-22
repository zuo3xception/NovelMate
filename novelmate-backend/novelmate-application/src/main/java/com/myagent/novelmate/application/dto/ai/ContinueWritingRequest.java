package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;

public record ContinueWritingRequest(
    @Min(value = 100, message = "目标字数至少为 100")
    @Max(value = 5000, message = "目标字数最多为 5000")
    Integer targetWordCount,

    String stylePreference,

    boolean enableKnowledgeEnhance,

    boolean enableMarketEnhance,

    Double temperature,

    /** 参与续写的角色ID列表（可选，用于限定出场人物） */
    List<Long> participatingCharacterIds,

    /** 续写剧情梗概/方向提示（可选） */
    String plotSummary
) {
    public ContinueWritingRequest {
        if (targetWordCount == null) targetWordCount = 500;
        if (temperature == null) temperature = 0.7;
    }
}