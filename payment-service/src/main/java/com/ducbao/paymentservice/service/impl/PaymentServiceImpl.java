package com.ducbao.paymentservice.service.impl;

import com.ducbao.common.event.OrderCreatedEvent;
import com.ducbao.paymentservice.entity.Payment;
import com.ducbao.paymentservice.entity.PaymentStatus;
import com.ducbao.paymentservice.messaging.InventoryCreateProducer;
import com.ducbao.paymentservice.model.enums.PaymentMethod;
import com.ducbao.paymentservice.model.event.OrderCancelEvent;
import com.ducbao.paymentservice.repository.PaymentRepository;
import com.ducbao.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final InventoryCreateProducer inventoryCreateProducer;
    private final PaymentPersistService paymentPersistService;
    private final PaymentGatewayClient paymentGatewayClient;


    @Override
    public void createPaymentFromOrderEvent(OrderCreatedEvent event) {
        Payment payment = paymentPersistService.save(event);
        log.info("Created payment id={} for orderId={} correlationId={}, status ={}", payment.getId(), payment.getOrderId(), payment.getCorrelationId(), payment.getStatus());

        if (payment.getStatus() == PaymentStatus.PAID) {
            log.info("Payment already paid, skip");

        }
        if (payment.getStatus() == PaymentStatus.FAILED) {
            log.info("Payment failed, skip");
        }
        if (payment.getStatus() == PaymentStatus.PENDING) {
            log.info("Payment pending, skip");

        }

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            log.info("Payment refunded, skip");

        }
        try {
            if (true == true) {
                throw new RuntimeException("test");
            }
            paymentGatewayClient.charge(
                    PaymentMethod.MOMO,
                    payment.getOrderId(),
                    payment.getCorrelationId(),
                    payment.getAmount()
            );

            paymentPersistService.markPaid(payment.getOrderId());
        } catch (Exception e) {
            log.error("Failed to charge payment", e);
            paymentPersistService.markFailed(payment.getOrderId(), e.getMessage());
        }
    }

    @Override
    public void refundPayment(OrderCancelEvent event) {
        log.info("refundPayment with event ={}", event.toString());
        try {
            paymentGatewayClient.refund(
                    PaymentMethod.MOMO,
                    event.getOrderId(),
                    event.getCorrelationId(),
                    BigDecimal.valueOf(10)
            );
            log.info("refundPayment success");
        } catch (Exception e) {
            log.error("Failed to refund payment", e);
        }
    }

    @Override
    public boolean isPaymentExist(String messageId) {
        return paymentRepository.existsByCorrelationId(messageId);
    }


}
