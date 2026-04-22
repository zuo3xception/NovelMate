package com.myagent.novelmate.ai.adapter;

import java.util.Map;

/**
 * LLM 生成选项
 */
public record LlmOptions(
    String model,
    Double temperature,
    Integer maxTokens,
    String responseFormat,
    Map<String, Object> extraParams
) {
    public static LlmOptions defaultOptions() {
        return new LlmOptions(null, 0.7, 4096, null, null);
    }

    public static LlmOptions jsonOutput() {
        return new LlmOptions(null, 0.3, 4096, "json", null);
    }

    public static LlmOptions creative() {
        return new LlmOptions(null, 0.9, 4096, null, null);
    }

    public static LlmOptions precise() {
        return new LlmOptions(null, 0.3, 4096, null, null);
    }

    public Builder toBuilder() {
        return new Builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .responseFormat(responseFormat)
                .extraParams(extraParams);
    }

    public static class Builder {
        private String model;
        private Double temperature;
        private Integer maxTokens;
        private String responseFormat;
        private Map<String, Object> extraParams;

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder maxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder responseFormat(String responseFormat) {
            this.responseFormat = responseFormat;
            return this;
        }

        public Builder extraParams(Map<String, Object> extraParams) {
            this.extraParams = extraParams;
            return this;
        }

        public LlmOptions build() {
            return new LlmOptions(model, temperature, maxTokens, responseFormat, extraParams);
        }
    }
}