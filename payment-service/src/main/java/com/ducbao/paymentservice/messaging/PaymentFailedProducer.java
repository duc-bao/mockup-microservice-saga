package com.ducbao.paymentservice.messaging;

import com.ducbao.common.event.PaymentFailedEvent;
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
public class PaymentFailedProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.payment-event-failed.name}")
    private String topic;

    public void publish(Payment event, String reason) {
        com.ducbao.common.event.PaymentFailedEvent failedEvent = com.ducbao.common.event.PaymentFailedEvent.builder()
                .orderId(event.getOrderId())
                .correlationId(event.getCorrelationId())
                .reason(reason)
                .build();

        KafkaPublishRequest<PaymentFailedEvent> request = KafkaPublishRequest.<PaymentFailedEvent>builder()
                .topic(topic)
                .key(event.getCorrelationId())
                .eventType("PAYMENT_CREATED")
                .aggregateType("PAYMENT")
                .aggregateId(event.getId())
                .version(1)
                .producerService("payment-service")
                .businessAction("CREATE_ORDER")
                .workflow("order-workflow")
                .step("order-created")
                .data(failedEvent)
                .attributes(Map.of("correlationId", event.getCorrelationId()))
                .build();

        KafkaMessage<PaymentFailedEvent> message = KafkaMessages.create(request);
        kafkaTemplate.send(topic, event.getCorrelationId(), message);
        log.info("Published PAYMENT_FAILED event. traceId={}, correlationId={}, orderId={}",
                message.getPayload().getTrace() == null ? null : message.getPayload().getTrace().getTraceId(),
                event.getCorrelationId(),
                event.getOrderId()
        );
    }
}
