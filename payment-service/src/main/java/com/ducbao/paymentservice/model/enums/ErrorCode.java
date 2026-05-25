package com.ducbao.paymentservice.model.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    USER_NOT_FOUND("USR-404", "User not found in the system", HttpStatus.NOT_FOUND),
    INSUFFICIENT_BALANCE("TXN-400", "Insufficient balance to process transaction", HttpStatus.BAD_REQUEST),
    EXTERNAL_SERVICE_ERROR("EXT-503", "External service is currently unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    ORDER_NOT_FOUND("ORD-404", "Order not found in the system", HttpStatus.NOT_FOUND),
    ORDER_DATE_SEARCH_ERROR("ORD-400", "Order date search invalid", HttpStatus.BAD_REQUEST),

    ;
    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

}
