package com.ducbao.orderservice.messaging;

import com.ducbao.common.event.OrderCreatedEvent;
import com.ducbao.common.kafka.KafkaMessage;
import com.ducbao.common.kafka.KafkaMessages;
import com.ducbao.common.kafka.KafkaPublishRequest;
import com.ducbao.orderservice.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.order-created}")
    private String orderCreatedTopic;

    public void publishOrderCreated(Order order) {
        OrderCreatedEvent data = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .correlationId(order.getCorrelationId())
                .customerName(order.getCustomerName())
                .sku(order.getSku())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus() == null ? null : order.getStatus().name())
                .build();

        KafkaPublishRequest<OrderCreatedEvent> request = KafkaPublishRequest.<OrderCreatedEvent>builder()
                .topic(orderCreatedTopic)
                .key(order.getCorrelationId())
                .eventType("ORDER_CREATED")
                .aggregateType("ORDER")
                .aggregateId(order.getId())
                .version(1)
                .producerService("order-service")
                .businessAction("CREATE_ORDER")
                .workflow("order-workflow")
                .step("order-created")
                .data(data)
                .attributes(Map.of("correlationId", order.getCorrelationId()))
                .build();

        KafkaMessage<OrderCreatedEvent> message = KafkaMessages.create(request);

        kafkaTemplate.send(orderCreatedTopic, order.getCorrelationId(), message);
        log.info(
                "Published ORDER_CREATED event. traceId={}, correlationId={}, orderId={}",
                message.getPayload().getTrace() == null ? null : message.getPayload().getTrace().getTraceId(),
                order.getCorrelationId(),
                order.getId()
        );
    }
}
