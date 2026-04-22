package com.myagent.novelmate.ai.workflow;

/**
 * 续写工作流事件
 */
public enum ContinuationEvent {
    SUBMIT,             // 提交
    ANALYSIS_DONE,      // 分析完成
    RETRIEVAL_DONE,     // 检索完成
    PROMPT_READY,       // Prompt 就绪
    GENERATION_DONE,    // 生成完成
    EVAL_DONE,          // 评估完成
    ERROR               // 错误
}