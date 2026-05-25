package com.ducbao.paymentservice.service.impl;

import com.ducbao.common.event.OrderCreatedEvent;
import com.ducbao.paymentservice.entity.Payment;
import com.ducbao.paymentservice.entity.PaymentStatus;
import com.ducbao.paymentservice.messaging.InventoryCreateProducer;
import com.ducbao.paymentservice.messaging.PaymentFailedProducer;
import com.ducbao.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentPersistService {
    private final PaymentRepository paymentRepository;
    private final InventoryCreateProducer inventoryCreateProducer;
    private final PaymentFailedProducer paymentFailedProducer;

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Payment save(OrderCreatedEvent event) {
        Optional<Payment> existing = paymentRepository.findByOrderIdByUpdate(event.getOrderId());
        if (existing.isPresent()) {
            return existing.get();
        }
        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .correlationId(event.getCorrelationId())
                .amount(BigDecimal.valueOf(10))
                .status(PaymentStatus.PENDING)
                .description("Payment pending")
                .build();

        return paymentRepository.save(payment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markPaid(String orderId) {
        int updated = paymentRepository.updatePaymentStatus(
                orderId,
                PaymentStatus.PENDING,
                PaymentStatus.PAID,
                "Payment Success"
        );
        if (updated == 0) {
            return;
        }

        Payment payment = paymentRepository.findByOrderIdByUpdate(orderId).orElseThrow(() -> new RuntimeException("Payment not found"));
        log.info("Payment status updated: {}", payment);

        // push payment success to inventory
        inventoryCreateProducer.pushInventory(payment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markFailed(String orderId, String reason) {
        int updated = paymentRepository.updatePaymentStatus(
                orderId,
                PaymentStatus.PENDING,
                PaymentStatus.FAILED,
                reason
        );

        if (updated == 0) {
            return;
        }

        Payment payment = paymentRepository.findByOrderIdByUpdate(orderId)
                .orElseThrow();

        paymentFailedProducer.publish(payment, reason);
    }
}
