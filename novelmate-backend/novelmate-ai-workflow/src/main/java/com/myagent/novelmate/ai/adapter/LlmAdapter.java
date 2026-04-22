package com.myagent.novelmate.ai.adapter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * LLM 适配器接口
 * 定义与大语言模型交互的标准接口
 */
public interface LlmAdapter {

    /**
     * 同步生成文本
     */
    String generate(String prompt);

    /**
     * 带选项的同步生成
     */
    String generate(String prompt, LlmOptions options);

    /**
     * 异步生成文本
     */
    CompletableFuture<String> generateAsync(String prompt);

    /**
     * 带选项的异步生成
     */
    CompletableFuture<String> generateAsync(String prompt, LlmOptions options);

    /**
     * 批量生成
     */
    List<String> generateMultiple(List<String> prompts);

    /**
     * 批量异步生成
     */
    CompletableFuture<List<String>> generateMultipleAsync(List<String> prompts);

    /**
     * 对话模式生成
     */
    String chat(List<ChatMessage> messages, LlmOptions options);

    /**
     * 获取提供商名称
     */
    String getProviderName();

    /**
     * 获取模型名称
     */
    String getModelName();

    /**
     * 估算 token 数量
     */
    int estimateTokens(String text);
}