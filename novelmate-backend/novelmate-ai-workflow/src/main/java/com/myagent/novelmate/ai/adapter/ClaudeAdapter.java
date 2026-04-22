package com.myagent.novelmate.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Anthropic Claude LLM 适配器
 * 支持 Claude-3.5-Sonnet, Claude-3-Opus 等模型
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "llm.provider", havingValue = "claude")
public class ClaudeAdapter implements LlmAdapter {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String PROVIDER = "claude";

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Value("${llm.claude.api-key:}")
    private String apiKey;

    @Value("${llm.claude.model:claude-3-5-sonnet-20241022}")
    private String model;

    @Value("${llm.claude.max-tokens:4096}")
    private int maxTokens;

    public ClaudeAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }

    @Override
    public String generate(String prompt) {
        return generate(prompt, LlmOptions.defaultOptions());
    }

    @Override
    public String generate(String prompt, LlmOptions options) {
        try {
            Map<String, Object> requestBody = buildRequestBody(prompt, options);

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("x-api-key", apiKey)
                    .addHeader("anthropic-version", "2023-06-01")
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(
                            objectMapper.writeValueAsString(requestBody),
                            MediaType.parse("application/json")
                    ))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                    log.error("Claude API error: {} - {}", response.code(), errorBody);
                    throw new LlmException("Claude API call failed: " + response.code());
                }

                String responseBody = response.body().string();
                return parseResponse(responseBody);
            }
        } catch (IOException e) {
            log.error("Claude API call failed", e);
            throw new LlmException("Claude API call failed", e);
        }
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
        try {
            Map<String, Object> requestBody = buildChatRequestBody(messages, options);

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("x-api-key", apiKey)
                    .addHeader("anthropic-version", "2023-06-01")
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(
                            objectMapper.writeValueAsString(requestBody),
                            MediaType.parse("application/json")
                    ))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new LlmException("Claude chat API failed: " + response.code());
                }
                return parseResponse(response.body().string());
            }
        } catch (IOException e) {
            throw new LlmException("Claude chat API failed", e);
        }
    }

    @Override
    public String getProviderName() {
        return PROVIDER;
    }

    @Override
    public String getModelName() {
        return model;
    }

    @Override
    public int estimateTokens(String text) {
        if (text == null) return 0;
        // Claude 使用类似的估算方式
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long otherChars = text.length() - chineseChars;
        return (int) (chineseChars / 1.5 + otherChars / 4);
    }

    private Map<String, Object> buildRequestBody(String prompt, LlmOptions options) {
        return Map.of(
                "model", options.model() != null ? options.model() : model,
                "max_tokens", options.maxTokens() != null ? options.maxTokens() : maxTokens,
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );
    }

    private Map<String, Object> buildChatRequestBody(List<ChatMessage> messages, LlmOptions options) {
        // Claude 需要分离 system 消息
        String systemPrompt = messages.stream()
                .filter(m -> "system".equals(m.role()))
                .map(ChatMessage::content)
                .findFirst()
                .orElse(null);

        List<Map<String, String>> formattedMessages = messages.stream()
                .filter(m -> !"system".equals(m.role()))
                .map(m -> Map.of("role", m.role(), "content", m.content()))
                .toList();

        Map<String, Object> body = new java.util.HashMap<>();
        body.put("model", options.model() != null ? options.model() : model);
        body.put("max_tokens", options.maxTokens() != null ? options.maxTokens() : maxTokens);
        body.put("messages", formattedMessages);
        if (systemPrompt != null) {
            body.put("system", systemPrompt);
        }
        return body;
    }

    private String parseResponse(String responseBody) throws IOException {
        Map<String, Object> response = objectMapper.readValue(responseBody, Map.class);
        List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
        if (content == null || content.isEmpty()) {
            throw new LlmException("No content in Claude response");
        }
        return (String) content.get(0).get("text");
    }
}