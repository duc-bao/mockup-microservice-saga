package com.ducbao.orderservice.messaging;

import com.ducbao.orderservice.dto.event.KafkaMessage;
import com.ducbao.orderservice.dto.event.KafkaMessageBuilder;
import com.ducbao.orderservice.dto.event.OrderCancelEvent;
import com.ducbao.orderservice.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCanceledProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.order-cancelled}")
    private String topicOrder;


    public void publishOrderCancelled(Order order) {
        OrderCancelEvent orderCancelEvent = OrderCancelEvent.builder()
                .orderId(order.getId())
                .correlationId(order.getCorrelationId())
                .userId(order.getUserId())
                .status(order.getStatus().name())
                .reason("Order failed")
                .build();

        KafkaMessage<OrderCancelEvent> orderCancelEventKafkaMessage = KafkaMessageBuilder.build(
                orderCancelEvent,
                "ORDER",
                orderCancelEvent.getOrderId(),
                1,
                null
        );

        kafkaTemplate.send(topicOrder, order.getId(), orderCancelEventKafkaMessage).whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Send OK! Offset: {}", result.getRecordMetadata().offset());
            } else {
                log.error("Send FAILED!", ex);
            }
        });
        log.info("Published ORDER_CANCELLED event. traceId={}, correlationId={}, orderId={}", UUID.randomUUID().toString(), order.getCorrelationId(), order.getId());
    }
}
