package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 大纲节点AI建议响应
 */
public record OutlineNodeSuggestionResponse(
    List<Suggestion> suggestions
) {
    /**
     * 单条建议
     */
    public record Suggestion(
        String type,          // 建议类型：剧情建议、角色互动、冲突设计、节奏调整
        String title,         // 建议标题
        String description,   // 详细描述
        String reason         // 建议理由
    ) {}
}