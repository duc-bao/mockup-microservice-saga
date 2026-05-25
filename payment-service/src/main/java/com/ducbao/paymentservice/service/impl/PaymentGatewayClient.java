package com.ducbao.paymentservice.service.impl;

import com.ducbao.paymentservice.model.enums.PaymentMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentGatewayClient {
    private final PaymentGatewayFactory paymentGatewayFactory;

    public void charge(
            PaymentMethod paymentMethod,
            String orderId,
            String correlationId,
            BigDecimal amount
    ) {
        paymentGatewayFactory.getStrategy(paymentMethod).charge(orderId, correlationId, amount);
    }

    public void refund(
            PaymentMethod paymentMethod,
            String orderId,
            String correlationId,
            BigDecimal amount
    ) {
        paymentGatewayFactory.getStrategy(paymentMethod).refund(orderId, correlationId, amount);
    }
}
