package com.myagent.novelmate.domain.user;

/**
 * LLM服务提供商枚举
 */
public enum LLMProvider {

    OPENAI("openai"),
    ANTHROPIC("anthropic"),
    QWEN("qwen"),
    DEEPSEEK("deepseek"),
    OLLAMA("ollama");

    private final String value;

    LLMProvider(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}