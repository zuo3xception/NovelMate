package com.myagent.novelmate.ai.workflow;

/**
 * 续写工作流状态
 */
public enum ContinuationState {
    START,              // 开始
    ANALYZE_CONTEXT,    // 上下文分析
    RETRIEVE_KNOWLEDGE, // 知识库检索
    RETRIEVE_MARKET,    // 热点检索
    ASSEMBLE_PROMPT,    // Prompt 组装
    LLM_GENERATE,       // LLM 生成
    QUALITY_EVAL,       // 质量评估
    COMPLETE,           // 完成
    ERROR               // 错误
}