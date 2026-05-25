package com.ducbao.paymentservice.messaging;

import com.ducbao.common.event.OrderCreatedEvent;
import com.ducbao.common.event.PaymentCreatedEvent;
import com.ducbao.common.kafka.KafkaMessage;
import com.ducbao.common.kafka.KafkaMessages;
import com.ducbao.common.kafka.KafkaPublishRequest;
import com.ducbao.paymentservice.entity.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryCreateProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.payment-event.name}")
    private String paymentTopic;

    public void pushInventory(Payment payment) {
        PaymentCreatedEvent event = PaymentCreatedEvent.builder()
                .sku(payment.getDescription())
                .correlationId(payment.getCorrelationId())
                .quantity(payment.getAmount().intValue())
                .build();
        KafkaPublishRequest<PaymentCreatedEvent> request = KafkaPublishRequest.<PaymentCreatedEvent>builder()
                .topic(paymentTopic)
                .key(payment.getCorrelationId())
                .eventType("PAYMENT_CREATED")
                .aggregateType("PAYMENT")
                .aggregateId(payment.getId())
                .version(1)
                .producerService("payment-service")
                .businessAction("CREATE_ORDER")
                .workflow("order-workflow")
                .step("order-created")
                .data(event)
                .attributes(Map.of("correlationId", payment.getCorrelationId()))
                .build();

        KafkaMessage<PaymentCreatedEvent> message = KafkaMessages.create(request);

        kafkaTemplate.send(paymentTopic, message);

        log.info(
                "Published payment event. traceId={}, correlationId={}, orderId={}",
                message.getPayload().getTrace() == null ? null : message.getPayload().getTrace().getTraceId(),
                payment.getCorrelationId(),
                payment.getId()
        );
    }
}
