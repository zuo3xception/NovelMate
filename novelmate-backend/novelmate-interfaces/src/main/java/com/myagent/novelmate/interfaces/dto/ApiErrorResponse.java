package com.myagent.novelmate.interfaces.dto;

public record ApiErrorResponse(
    int status,
    String message,
    String error,
    long timestamp
) {
    public ApiErrorResponse(int status, String message, String error) {
        this(status, message, error, System.currentTimeMillis());
    }
}