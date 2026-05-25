package com.ducbao.paymentservice.service;

import com.ducbao.common.event.OrderCreatedEvent;
import com.ducbao.paymentservice.entity.Payment;
import com.ducbao.paymentservice.model.event.OrderCancelEvent;

public interface PaymentService {
    void createPaymentFromOrderEvent(OrderCreatedEvent event);

    void refundPayment(OrderCancelEvent event);

    boolean isPaymentExist(String messageId);
}
