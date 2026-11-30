package com.boardinghousebot.exception;

/**
 * Biểu diễn lỗi nghiệp vụ để tầng bot có thể phản hồi lý do cho người dùng.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
