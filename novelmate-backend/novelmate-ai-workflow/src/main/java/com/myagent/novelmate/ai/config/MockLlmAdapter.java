package com.myagent.novelmate.ai.config;

import com.myagent.novelmate.ai.adapter.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Mock LLM 适配器
 * 用于开发和测试环境，不调用真实 LLM API
 */
@Slf4j
public class MockLlmAdapter implements LlmAdapter {

    private static final String PROVIDER = "mock";
    private static final String MODEL = "mock-model";

    private final ObjectMapper objectMapper;

    public MockLlmAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        log.warn("MockLlmAdapter is being used. Configure a real LLM provider for production.");
    }

    @Override
    public String generate(String prompt) {
        log.debug("Mock generating for prompt length: {}", prompt.length());
        return generateMockContent(prompt);
    }

    @Override
    public String generate(String prompt, LlmOptions options) {
        return generate(prompt);
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt) {
        return CompletableFuture.supplyAsync(() -> generate(prompt));
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt, LlmOptions options) {
        return CompletableFuture.supplyAsync(() -> generate(prompt, options));
    }

    @Override
    public List<String> generateMultiple(List<String> prompts) {
        return prompts.stream().map(this::generate).toList();
    }

    @Override
    public CompletableFuture<List<String>> generateMultipleAsync(List<String> prompts) {
        return CompletableFuture.supplyAsync(() -> generateMultiple(prompts));
    }

    @Override
    public String chat(List<ChatMessage> messages, LlmOptions options) {
        StringBuilder context = new StringBuilder();
        for (ChatMessage msg : messages) {
            context.append(msg.role()).append(": ").append(msg.content()).append("\n");
        }
        return "这是模拟的 AI 回复。\n\n" +
               "（注意：当前使用 MockLlmAdapter，请配置真实的 LLM 服务）";
    }

    @Override
    public String getProviderName() {
        return PROVIDER;
    }

    @Override
    public String getModelName() {
        return MODEL;
    }

    @Override
    public int estimateTokens(String text) {
        if (text == null) return 0;
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long otherChars = text.length() - chineseChars;
        return (int) (chineseChars / 1.5 + otherChars / 4);
    }

    private String generateMockContent(String prompt) {
        // 根据提示内容生成模拟回复
        if (prompt.contains("续写")) {
            return """
                【模拟续写内容】

                阳光透过薄云洒落，为这座古老的城市披上了一层金色的纱幔。

                "你终于来了。"他的声音低沉而沙哑，仿佛穿越了漫长的岁月。

                她轻轻点头，眼中闪烁着复杂的光芒。多少个日日夜夜，她都在想象着这一刻的场景，而当它真正来临时，所有的言语似乎都变得多余。

                "走吧，"他伸出手，"故事才刚刚开始。"

                ---

                注意：当前使用 MockLlmAdapter 进行开发测试。
                要启用真实的 AI 生成功能，请在 application.yml 中配置 LLM 服务。
                """;
        } else if (prompt.contains("扩写")) {
            return """
                【模拟扩写内容】

                原本的简短描述经过扩充，变得更加生动细腻。
                增加了环境描写、人物心理活动、以及更多细节。

                ---

                注意：当前使用 MockLlmAdapter 进行开发测试。
                """;
        } else if (prompt.contains("评估") || prompt.contains("评分")) {
            return """
                {
                  "scores": {
                    "plot": 75,
                    "character": 80,
                    "writing": 72,
                    "consistency": 85
                  },
                  "feedback": {
                    "plot": "情节发展较为合理，悬念设置得当",
                    "character": "角色形象鲜明，对话自然",
                    "writing": "文笔流畅，部分描写可更加生动",
                    "consistency": "整体一致性良好",
                    "suggestions": "建议增加更多环境渲染，增强代入感"
                  }
                }
                """;
        }

        return """
            这是模拟的 AI 生成内容。

            当前使用 MockLlmAdapter 进行开发测试。

            要启用真实的 AI 生成功能，请：
            1. 在 application.yml 中设置 llm.provider 为 openai/claude/deepseek/tongyi
            2. 配置对应的 API 密钥
            3. 重启应用

            模拟内容结束。
            """;
    }
}