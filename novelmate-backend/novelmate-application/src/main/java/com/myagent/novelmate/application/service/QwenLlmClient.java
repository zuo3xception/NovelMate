package com.myagent.novelmate.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 通义千问 LLM 客户端实现
 * 直接调用 Dashscope OpenAI兼容模式 API
 * 仅在 app.llm.mock=false 或未设置时启用
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.llm.mock", havingValue = "false", matchIfMissing = true)
@RequiredArgsConstructor
public class QwenLlmClient implements LlmClient {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model:qwen-plus}")
    private String modelName;

    private final ObjectMapper objectMapper;

    private RestClient getRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public String generate(String prompt) {
        log.debug("Qwen generating for prompt length: {}", prompt.length());
        return generate(prompt, GenerationOptions.defaultOptions());
    }

    @Override
    public String generate(String prompt, GenerationOptions options) {
        try {
            RestClient client = getRestClient();

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);
            requestBody.put("messages", messages);

            if (options.maxTokens() != null) {
                requestBody.put("max_tokens", options.maxTokens());
            }
            if (options.temperature() != null) {
                requestBody.put("temperature", options.temperature());
            }

            String response = client.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            // 解析响应
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                return choices.get(0).path("message").path("content").asText();
            }

            log.warn("Unexpected response format: {}", response);
            return "生成失败: 响应格式异常";

        } catch (Exception e) {
            log.error("Qwen generation failed: {}", e.getMessage(), e);
            return "AI生成失败: " + e.getMessage();
        }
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
        try {
            RestClient client = getRestClient();

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);

            List<Map<String, String>> formattedMessages = new ArrayList<>();
            for (ChatMessage msg : messages) {
                Map<String, String> formattedMsg = new HashMap<>();
                formattedMsg.put("role", msg.role());
                formattedMsg.put("content", msg.content());
                formattedMessages.add(formattedMsg);
            }
            requestBody.put("messages", formattedMessages);

            if (options.maxTokens() != null) {
                requestBody.put("max_tokens", options.maxTokens());
            }
            if (options.temperature() != null) {
                requestBody.put("temperature", options.temperature());
            }

            String response = client.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                return choices.get(0).path("message").path("content").asText();
            }

            return "对话生成失败: 响应格式异常";

        } catch (Exception e) {
            log.error("Qwen chat failed: {}", e.getMessage(), e);
            return "对话生成失败: " + e.getMessage();
        }
    }

    @Override
    public String getModelName() {
        return modelName;
    }

    @Override
    public String getProviderName() {
        return "qwen-dashscope";
    }

    @Override
    public int estimateTokens(String text) {
        if (text == null) return 0;
        // 中文约 1.5 字/token，英文约 4 字符/token
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long otherChars = text.length() - chineseChars;
        return (int) (chineseChars / 1.5 + otherChars / 4);
    }
}