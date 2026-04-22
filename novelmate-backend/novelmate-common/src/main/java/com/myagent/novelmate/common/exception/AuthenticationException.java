package com.myagent.novelmate.common.exception;

/**
 * 认证异常
 */
public class AuthenticationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}