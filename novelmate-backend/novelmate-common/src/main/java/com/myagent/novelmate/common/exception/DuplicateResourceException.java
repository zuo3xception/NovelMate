package com.myagent.novelmate.common.exception;

/**
 * 重复资源异常
 */
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }
}