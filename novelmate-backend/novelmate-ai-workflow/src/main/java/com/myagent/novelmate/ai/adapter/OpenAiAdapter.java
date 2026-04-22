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
 * OpenAI LLM 适配器
 * 支持 GPT-4, GPT-4o, GPT-3.5-turbo 等模型
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "llm.provider", havingValue = "openai")
public class OpenAiAdapter implements LlmAdapter {

    private static final String API_URL = "https://api.openai.com/v1/chat/completions";
    private static final String PROVIDER = "openai";

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Value("${llm.openai.api-key:}")
    private String apiKey;

    @Value("${llm.openai.model:gpt-4o}")
    private String model;

    @Value("${llm.openai.temperature:0.7}")
    private double temperature;

    @Value("${llm.openai.max-tokens:4096}")
    private int maxTokens;

    public OpenAiAdapter(ObjectMapper objectMapper) {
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
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(
                            objectMapper.writeValueAsString(requestBody),
                            MediaType.parse("application/json")
                    ))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                    log.error("OpenAI API error: {} - {}", response.code(), errorBody);
                    throw new LlmException("OpenAI API call failed: " + response.code());
                }

                String responseBody = response.body().string();
                return parseResponse(responseBody);
            }
        } catch (IOException e) {
            log.error("OpenAI API call failed", e);
            throw new LlmException("OpenAI API call failed", e);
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
        return prompts.stream()
                .map(this::generate)
                .toList();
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
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(
                            objectMapper.writeValueAsString(requestBody),
                            MediaType.parse("application/json")
                    ))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new LlmException("OpenAI chat API failed: " + response.code());
                }
                return parseResponse(response.body().string());
            }
        } catch (IOException e) {
            throw new LlmException("OpenAI chat API failed", e);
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
        // 中文约 1.5 字/token，英文约 4 字符/token
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long otherChars = text.length() - chineseChars;
        return (int) (chineseChars / 1.5 + otherChars / 4);
    }

    private Map<String, Object> buildRequestBody(String prompt, LlmOptions options) {
        return Map.of(
                "model", options.model() != null ? options.model() : model,
                "messages", List.of(Map.of("role", "user", "content", prompt)),
                "temperature", options.temperature() != null ? options.temperature() : temperature,
                "max_tokens", options.maxTokens() != null ? options.maxTokens() : maxTokens
        );
    }

    private Map<String, Object> buildChatRequestBody(List<ChatMessage> messages, LlmOptions options) {
        List<Map<String, String>> formattedMessages = messages.stream()
                .map(m -> Map.of("role", m.role(), "content", m.content()))
                .toList();

        return Map.of(
                "model", options.model() != null ? options.model() : model,
                "messages", formattedMessages,
                "temperature", options.temperature() != null ? options.temperature() : temperature,
                "max_tokens", options.maxTokens() != null ? options.maxTokens() : maxTokens
        );
    }

    private String parseResponse(String responseBody) throws IOException {
        Map<String, Object> response = objectMapper.readValue(responseBody, Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new LlmException("No choices in OpenAI response");
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }
}