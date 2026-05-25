package com.ducbao.orderservice.messaging;

import com.ducbao.common.event.PaymentFailedEvent;
import com.ducbao.common.kafka.KafkaMessage;
import com.ducbao.common.trace.TraceHeaders;
import com.ducbao.orderservice.dto.enums.OrderStatus;
import com.ducbao.orderservice.service.OrderService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderFailedConsumer {
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${app.kafka.topics.payment-failed}",
            containerFactory = "singleFactory",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeOrderFailed(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            log.info("Consumer Kafka in Order Service failed  with record Key={}, value={}, topic={}, offset={}, partition={}, header={}", record.key(), record.value(), record.topic(), record.offset(), record.partition(), record.headers());
            KafkaMessage<PaymentFailedEvent> message = objectMapper.readValue(
                    record.value(),
                    new TypeReference<KafkaMessage<PaymentFailedEvent>>() {
                    }
            );

            if (message == null || message.getPayload() == null || message.getPayload().getData() == null) {
                throw new IllegalArgumentException("Invalid ORDER_FAILED message payload");
            }
            String headerTraceId = headerValue(record, TraceHeaders.TRACE_ID);
            String headerCorrelationId = headerValue(record, TraceHeaders.CORRELATION_ID);
            String traceId = hasText(headerTraceId) ? headerTraceId :
                    (message.getPayload().getTrace() == null ? null : message.getPayload().getTrace().getTraceId());
            String correlationId = hasText(headerCorrelationId) ? headerCorrelationId :
                    message.getPayload().getData().getCorrelationId();

            if (traceId != null) {
                MDC.put(TraceHeaders.TRACE_ID, traceId);
            }
            if (correlationId != null) {
                MDC.put(TraceHeaders.CORRELATION_ID, correlationId);
            }
            PaymentFailedEvent paymentFailedEvent = message.getPayload().getData();
            orderService.updateOrderStatus(paymentFailedEvent.getOrderId(), OrderStatus.CANCELLED.getValue());
            log.info("Consumed ORDER_FAILED event. traceId={}, correlationId={}, orderId={}, headerTraceId={}", traceId, correlationId, paymentFailedEvent.getOrderId(), headerTraceId);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Exception occurred while processing order failed event", e);
            throw new RuntimeException(e);
        }


    }

    private String headerValue(ConsumerRecord<String, String> record, String key) {
        Header header = record.headers().lastHeader(key);
        if (header == null || header.value() == null || header.value().length == 0) {
            return null;
        }
        return new String(header.value(), StandardCharsets.UTF_8);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
