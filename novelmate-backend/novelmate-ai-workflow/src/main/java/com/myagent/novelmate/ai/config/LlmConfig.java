package com.myagent.novelmate.ai.config;

import com.myagent.novelmate.ai.adapter.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.List;

/**
 * LLM 配置
 */
@Slf4j
@Configuration
public class LlmConfig {

    @Value("${llm.provider:mock}")
    private String provider;

    @Bean
    @ConditionalOnMissingBean(LlmAdapter.class)
    public LlmAdapter mockLlmAdapter(ObjectMapper objectMapper) {
        log.info("Using Mock LLM Adapter - configure a real LLM provider for production");
        return new MockLlmAdapter(objectMapper);
    }

    @Bean
    @Primary
    public LlmRouter llmRouter(LlmAdapter primaryAdapter, List<LlmAdapter> allAdapters) {
        // 从所有适配器中排除主适配器作为降级选项
        List<LlmAdapter> fallbacks = new ArrayList<>();
        for (LlmAdapter adapter : allAdapters) {
            if (adapter != primaryAdapter && !(adapter instanceof LlmRouter)) {
                fallbacks.add(adapter);
            }
        }
        return new LlmRouter(primaryAdapter, fallbacks);
    }
}