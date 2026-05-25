package com.ducbao.paymentservice.service;

import com.ducbao.paymentservice.model.enums.PaymentMethod;

import java.math.BigDecimal;

public interface PaymentGatewayStrategy {
    PaymentMethod getPaymentMethod();

    void charge(String orderId, String correlationId, BigDecimal amount);

    void refund(String orderId, String correlationId, BigDecimal amount);
}
