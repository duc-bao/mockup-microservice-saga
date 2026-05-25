package com.ducbao.paymentservice.model.enums;

import lombok.Getter;

@Getter
public enum PaymentMethod {
    VNPAY("VNPAY", "Thanh toán VNPAY"),
    MOMO("MOMO", "Thanh toán MOMO")
    ;
    private final String type;
    private final String message;

    PaymentMethod(String type, String message) {
        this.type = type;
        this.message = message;
    }
}
