package com.ducbao.paymentservice.config.exception;


import com.ducbao.paymentservice.model.enums.ErrorCode;

public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(final ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
    // Constructor dùng khi bắt một Exception khác và wrap nó lại bằng BusinessException
    public BusinessException(final ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause); // Truyền cause lên class cha RuntimeException
        this.errorCode = errorCode;
    }
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
