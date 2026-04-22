package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 大纲节点AI建议请求
 */
public record OutlineNodeSuggestionRequest(
    Long outlineId,           // 当前大纲ID（新建时为null）
    Long volumeId,            // 关联卷ID
    String currentTitle,      // 当前标题
    String currentContent,    // 当前内容梗概
    Integer startChapter,     // 起始章节
    Integer endChapter,       // 结束章节
    List<Long> characterIds,  // 参与角色ID列表
    List<SiblingOutline> siblingOutlines // 同卷其他大纲节点
) {
    /**
     * 同卷其他大纲节点信息
     */
    public record SiblingOutline(
        Long id,
        String title,
        Integer startChapter,
        Integer endChapter,
        String content
    ) {}
}