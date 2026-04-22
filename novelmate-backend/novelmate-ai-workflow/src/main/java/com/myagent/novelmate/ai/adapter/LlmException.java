package com.myagent.novelmate.ai.adapter;

/**
 * LLM 调用异常
 */
public class LlmException extends RuntimeException {

    public LlmException(String message) {
        super(message);
    }

    public LlmException(String message, Throwable cause) {
        super(message, cause);
    }

    public LlmException(Throwable cause) {
        super(cause);
    }
}