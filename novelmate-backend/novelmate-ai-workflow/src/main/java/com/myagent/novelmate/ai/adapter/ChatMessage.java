package com.myagent.novelmate.ai.adapter;

/**
 * 对话消息
 */
public record ChatMessage(
    String role,  // system, user, assistant
    String content
) {
    public static ChatMessage system(String content) {
        return new ChatMessage("system", content);
    }

    public static ChatMessage user(String content) {
        return new ChatMessage("user", content);
    }

    public static ChatMessage assistant(String content) {
        return new ChatMessage("assistant", content);
    }
}