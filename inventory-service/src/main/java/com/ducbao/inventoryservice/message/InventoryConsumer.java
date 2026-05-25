package com.ducbao.inventoryservice.message;

import com.ducbao.common.event.PaymentCreatedEvent;
import com.ducbao.common.kafka.KafkaMessage;
import com.ducbao.common.trace.TraceHeaders;
import com.ducbao.inventoryservice.service.InventoryService;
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
public class InventoryConsumer {
    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;


    @KafkaListener(
            topics = "${app.kafka.topics.payment-created}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "singleStringFactory"
    )
    public void consumer(ConsumerRecord<String, String> record, Acknowledgment ack) {
        log.info("Consumer Kafka in Inventory Service with record Key={}, value={}, topic={}, offset={}, partition={}, header={}", record.key(), record.value(), record.topic(), record.offset(),
                record.partition(), record.headers());
        try {
            KafkaMessage<PaymentCreatedEvent> message = objectMapper.readValue(
                    record.value(),
                    new TypeReference<KafkaMessage<PaymentCreatedEvent>>() {
                    });
            if (message == null || message.getPayload() == null || message.getPayload().getData() == null) {
                throw new IllegalArgumentException("Invalid ORDER_CREATED message payload");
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
            inventoryService.getInventory(message.getPayload().getData().getSku());
            if (headerTraceId != null
                    && message.getPayload().getTrace() != null
                    && message.getPayload().getTrace().getTraceId() != null
                    && !headerTraceId.equals(message.getPayload().getTrace().getTraceId())) {
                log.warn(
                        "Trace mismatch between header and payload. headerTraceId={}, payloadTraceId={}, orderId={}",
                        headerTraceId,
                        message.getPayload().getTrace().getTraceId(),
                        message.getPayload().getData().getCorrelationId()
                );
            }
            ack.acknowledge();

        } catch (Exception ex) {
            log.error("Failed to consume ORDER_CREATED event, key={}", record.key(), ex);
            throw new RuntimeException(ex);
        } finally {
            MDC.remove(TraceHeaders.TRACE_ID);
            MDC.remove(TraceHeaders.CORRELATION_ID);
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
