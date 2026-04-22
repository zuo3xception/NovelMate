package com.myagent.novelmate.application.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * LLM 客户端接口
 * 定义与 LLM 服务交互的标准接口
 * 实现可以对接 OpenAI、Claude、通义千问、DeepSeek、Ollama 等
 */
public interface LlmClient {

    /**
     * 同步生成
     */
    String generate(String prompt);

    /**
     * 带参数生成
     */
    String generate(String prompt, GenerationOptions options);

    /**
     * 异步生成
     */
    CompletableFuture<String> generateAsync(String prompt);

    /**
     * 带参数异步生成
     */
    CompletableFuture<String> generateAsync(String prompt, GenerationOptions options);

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
    String chat(List<ChatMessage> messages, GenerationOptions options);

    /**
     * 获取当前使用的模型名称
     */
    String getModelName();

    /**
     * 获取提供商名称
     */
    String getProviderName();

    /**
     * 计算 token 数量估算
     */
    int estimateTokens(String text);

    /**
     * 生成选项
     */
    record GenerationOptions(
        Double temperature,
        Integer maxTokens,
        String responseFormat,
        Map<String, Object> extraParams
    ) {
        public static GenerationOptions defaultOptions() {
            return new GenerationOptions(0.7, 2000, null, null);
        }

        public static GenerationOptions jsonOutput() {
            return new GenerationOptions(0.3, 2000, "json", null);
        }
    }

    /**
     * 对话消息
     */
    record ChatMessage(
        String role, // system, user, assistant
        String content
    ) {}
}