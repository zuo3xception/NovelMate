package com.myagent.novelmate.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * LLM 客户端 Mock 实现
 * 用于开发和测试环境，不依赖真实的 LLM API
 * 仅在 app.llm.mock=true 时启用
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.llm.mock", havingValue = "true", matchIfMissing = false)
public class MockLlmClient implements LlmClient {

    private static final String PROVIDER = "mock";
    private static final String MODEL = "mock-model";

    @Override
    public String generate(String prompt) {
        log.debug("Mock generating for prompt length: {}", prompt.length());
        return generateMockContent(prompt, null);
    }

    @Override
    public String generate(String prompt, GenerationOptions options) {
        log.debug("Mock generating for prompt length: {}, format: {}", prompt.length(), options.responseFormat());
        return generateMockContent(prompt, options);
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt) {
        return CompletableFuture.supplyAsync(() -> generate(prompt));
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt, GenerationOptions options) {
        return CompletableFuture.supplyAsync(() -> generate(prompt, options));
    }

    @Override
    public List<String> generateMultiple(List<String> prompts) {
        return prompts.stream()
            .map(this::generate)
            .toList();
    }

    @Override
    public CompletableFuture<List<String>> generateMultipleAsync(List<String> prompts) {
        return CompletableFuture.supplyAsync(() -> generateMultiple(prompts));
    }

    @Override
    public String chat(List<ChatMessage> messages, GenerationOptions options) {
        StringBuilder context = new StringBuilder();
        for (ChatMessage msg : messages) {
            context.append(msg.role()).append(": ").append(msg.content()).append("\n");
        }
        return "这是模拟的 AI 回复。\n\n" +
               "（注意：当前使用 MockLlmClient，请配置真实的 LLM 服务）";
    }

    @Override
    public String getModelName() {
        return MODEL;
    }

    @Override
    public String getProviderName() {
        return PROVIDER;
    }

    @Override
    public int estimateTokens(String text) {
        if (text == null) return 0;
        // 中文约 1.5 字/token，英文约 4 字符/token
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long otherChars = text.length() - chineseChars;
        return (int) (chineseChars / 1.5 + otherChars / 4);
    }

    private String generateMockContent(String prompt, GenerationOptions options) {
        // 根据请求格式返回不同内容
        if (options != null && "json".equals(options.responseFormat())) {
            return generateMockJson(prompt);
        }
        // 返回模拟文本内容
        return """
            这是模拟的 AI 生成内容。

            当前使用 MockLlmClient 进行开发测试。

            要启用真实的 AI 生成功能，请：
            1. 配置 LLM API 密钥（OpenAI/Claude/通义千问等）
            2. 在 application.yml 中设置 spring.ai 配置
            3. 切换到真实的 LlmClient 实现

            模拟内容结束。
            """;
    }

    private String generateMockJson(String prompt) {
        // 根据prompt内容判断返回什么类型的JSON
        if (prompt.contains("大纲") || prompt.contains("outline")) {
            return """
                {
                  "suggestions": [
                    {
                      "type": "剧情建议",
                      "title": "引入关键转折点",
                      "description": "在这一章节安排一个意外的转折，增加剧情张力。可以是主角遭遇挫折、发现隐藏的秘密，或者遇到重要配角。",
                      "reason": "当前大纲节奏较为平缓，适当的转折可以提升读者阅读兴趣"
                    },
                    {
                      "type": "角色互动",
                      "title": "深化角色关系",
                      "description": "设计主角与关键配角之间的互动场景，展现角色性格特征和关系发展。",
                      "reason": "参与角色之间缺乏深入互动，有助于读者理解角色动机"
                    },
                    {
                      "type": "冲突设计",
                      "title": "构建矛盾冲突",
                      "description": "在这一章节设置内部或外部冲突，推动剧情发展。可以是价值观冲突、利益冲突或情感冲突。",
                      "reason": "冲突是推动故事发展的核心动力，当前章节缺少明确的冲突点"
                    }
                  ]
                }
                """;
        }
        // 默认返回通用JSON
        return """
            {
              "result": "这是模拟的 AI 分析结果",
              "message": "当前使用 MockLlmClient 进行开发测试"
            }
            """;
    }
}