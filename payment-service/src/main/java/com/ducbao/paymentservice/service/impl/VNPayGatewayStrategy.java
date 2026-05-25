package com.ducbao.paymentservice.service.impl;

import com.ducbao.paymentservice.model.enums.PaymentMethod;
import com.ducbao.paymentservice.service.PaymentGatewayStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class VNPayGatewayStrategy implements PaymentGatewayStrategy {

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.VNPAY;
    }

    @Override
    public void charge(String orderId, String correlationId, BigDecimal amount) {
        log.info("[VNPAY] charge orderId={}, correlationId={}, amount={}",
                orderId, correlationId, amount);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("[VNPAY] Invalid amount");
        }
        // Logic
        log.info("[VNPAY] charge success orderId={}", orderId);    }

    @Override
    public void refund(String orderId, String correlationId, BigDecimal amount) {
        log.info("[VNPAY] refund orderId={}, correlationId={}",
                orderId, correlationId);
        // Logic
    }
}
