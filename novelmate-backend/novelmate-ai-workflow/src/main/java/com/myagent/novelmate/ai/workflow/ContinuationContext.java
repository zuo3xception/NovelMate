package com.myagent.novelmate.ai.workflow;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 续写工作流上下文
 * 在状态机各状态之间传递的数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContinuationContext {

    // 基本信息
    private Long novelId;
    private Long chapterId;
    private Long userId;

    // 输入参数
    private String currentContent;          // 当前章节内容
    private int targetWordCount;            // 目标字数
    private String stylePreference;         // 风格偏好

    // 中间结果
    private String analyzedContext;         // 分析后的上下文
    private List<String> retrievedKnowledge; // 检索到的知识
    private List<String> retrievedMarketData; // 检索到的市场数据
    private String assembledPrompt;         // 组装好的 Prompt

    // 最终结果
    private String generatedContent;        // 生成的文本
    private double qualityScore;            // 质量评分
    private String qualityFeedback;         // 质量反馈

    // 错误信息
    private String errorMessage;
    private Exception exception;

    // 元数据
    private long startTime;
    private long endTime;
    private Map<String, Object> metadata;
}