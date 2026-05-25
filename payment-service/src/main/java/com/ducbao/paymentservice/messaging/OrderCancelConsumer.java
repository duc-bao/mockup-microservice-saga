package com.ducbao.paymentservice.messaging;

import com.ducbao.paymentservice.config.exception.BusinessException;
import com.ducbao.paymentservice.model.event.KafkaMessage;
import com.ducbao.paymentservice.model.event.OrderCancelEvent;
import com.ducbao.paymentservice.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCancelConsumer {
    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    @KafkaListener(
            topics = "${app.kafka.topics.order-cancel-event.name}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "singleStringFactory"
    )
    public void orderCancelConsumer(KafkaMessage<OrderCancelEvent> message, Acknowledgment acknowledgment) {
        try {
            log.info("Consumer Kafka in Payment Service with message={}, aggregateId={}, eventType={}", message.getMessageId(), message.getAggregateId(), message.getEventType());
            if (!paymentService.isPaymentExist(message.getData().getCorrelationId())) {
                acknowledgment.acknowledge();
                return;
            }
            paymentService.refundPayment(message.getData());
            acknowledgment.acknowledge();
            log.info("OrderCancelConsumer success with message={}, aggregateId={}, eventType={}", message.getMessageId(), message.getAggregateId(), message.getEventType());
        } catch (BusinessException e) {
            log.error("Failed to consume ORDER_CANCELLED event, key={}", message.getMessageId(), e);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Failed to consume ORDER_CANCELLED event, key={}", message.getMessageId(), e);
            throw new RuntimeException(e);
        }


    }
}
