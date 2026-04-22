package com.myagent.novelmate.ai.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * LLM 智能路由器
 * 根据配置和负载情况选择合适的 LLM 适配器
 * 支持负载均衡、降级、重试
 */
@Slf4j
@Component
public class LlmRouter implements LlmAdapter {

    private final LlmAdapter primaryAdapter;
    private final List<LlmAdapter> fallbackAdapters;

    @Value("${llm.router.enable-fallback:true}")
    private boolean enableFallback;

    @Value("${llm.router.max-retries:2}")
    private int maxRetries;

    public LlmRouter(LlmAdapter primaryAdapter, List<LlmAdapter> fallbackAdapters) {
        this.primaryAdapter = primaryAdapter;
        this.fallbackAdapters = fallbackAdapters;
        log.info("LlmRouter initialized with primary: {}, fallbacks: {}",
                primaryAdapter != null ? primaryAdapter.getProviderName() : "none",
                fallbackAdapters != null ? fallbackAdapters.size() : 0);
    }

    @Override
    public String generate(String prompt) {
        return generate(prompt, LlmOptions.defaultOptions());
    }

    @Override
    public String generate(String prompt, LlmOptions options) {
        return executeWithFallback(() -> primaryAdapter.generate(prompt, options));
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt) {
        return generateAsync(prompt, LlmOptions.defaultOptions());
    }

    @Override
    public CompletableFuture<String> generateAsync(String prompt, LlmOptions options) {
        return CompletableFuture.supplyAsync(() -> generate(prompt, options));
    }

    @Override
    public List<String> generateMultiple(List<String> prompts) {
        return executeWithFallback(() -> primaryAdapter.generateMultiple(prompts));
    }

    @Override
    public CompletableFuture<List<String>> generateMultipleAsync(List<String> prompts) {
        return CompletableFuture.supplyAsync(() -> generateMultiple(prompts));
    }

    @Override
    public String chat(List<ChatMessage> messages, LlmOptions options) {
        return executeWithFallback(() -> primaryAdapter.chat(messages, options));
    }

    @Override
    public String getProviderName() {
        return primaryAdapter != null ? primaryAdapter.getProviderName() : "router";
    }

    @Override
    public String getModelName() {
        return primaryAdapter != null ? primaryAdapter.getModelName() : "unknown";
    }

    @Override
    public int estimateTokens(String text) {
        return primaryAdapter != null ? primaryAdapter.estimateTokens(text) : 0;
    }

    /**
     * 带降级的执行
     */
    private <T> T executeWithFallback(SupplierWithException<T> supplier) {
        // 尝试主适配器
        LlmException lastException = null;
        for (int retry = 0; retry <= maxRetries; retry++) {
            try {
                if (primaryAdapter != null) {
                    return supplier.get();
                }
            } catch (LlmException e) {
                lastException = e;
                log.warn("Primary LLM adapter failed (attempt {}): {}", retry + 1, e.getMessage());

                if (retry < maxRetries) {
                    try {
                        Thread.sleep(1000 * (retry + 1)); // 指数退避
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        // 尝试降级适配器
        if (enableFallback && fallbackAdapters != null && !fallbackAdapters.isEmpty()) {
            for (LlmAdapter fallback : fallbackAdapters) {
                try {
                    log.info("Trying fallback adapter: {}", fallback.getProviderName());
                    return supplier.get();
                } catch (LlmException e) {
                    log.warn("Fallback adapter {} failed: {}", fallback.getProviderName(), e.getMessage());
                }
            }
        }

        throw new LlmException("All LLM adapters failed", lastException);
    }

    @FunctionalInterface
    private interface SupplierWithException<T> {
        T get() throws LlmException;
    }
}