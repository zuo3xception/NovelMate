package com.myagent.novelmate.common.exception;

/**
 * 未授权访问异常
 */
public class UnauthorizedAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}