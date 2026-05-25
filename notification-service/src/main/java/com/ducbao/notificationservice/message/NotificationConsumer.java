package com.ducbao.notificationservice.message;

import com.ducbao.common.event.InventoryCreateEvent;
import com.ducbao.common.event.NotificationEvent;
import com.ducbao.common.kafka.KafkaMessage;
import com.ducbao.common.trace.TraceHeaders;
import com.ducbao.notificationservice.service.NotificationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.KafkaListeners;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${app.kafka.topics.notification}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "singleFactory"
    )
    public void consumer(ConsumerRecord<String, String> record, Acknowledgment ack) {
        log.info("Consumer Kafka in Notification Service with record Key={}, value={}, topic={}, offset={}, partition={}, header={}", record.key(), record.value(), record.topic(), record.offset(),
                record.partition(), record.headers());
        try {
            KafkaMessage<InventoryCreateEvent> notificationEventKafkaMessage = objectMapper.readValue(
                    record.value(),
                    new TypeReference<KafkaMessage<InventoryCreateEvent>>() {
                    }
            );

            if (notificationEventKafkaMessage == null || notificationEventKafkaMessage.getPayload().getData() == null) {
                log.error("Invalid ORDER_CREATED message payload");
                return;
            }

            String headerTraceId = headerValue(record, TraceHeaders.TRACE_ID);
            String headerCorrelationId = headerValue(record, TraceHeaders.CORRELATION_ID);
            String traceId = StringUtils.hasText(headerTraceId) ? headerTraceId : (notificationEventKafkaMessage.getPayload().getTrace() == null ? null : notificationEventKafkaMessage.getPayload().getTrace().getTraceId());
            String correlationId = StringUtils.hasText(headerCorrelationId) ? headerCorrelationId : notificationEventKafkaMessage.getPayload().getData().getCorrelationId();
            if (traceId != null) {
                MDC.put(TraceHeaders.TRACE_ID, traceId);
            }
            if (correlationId != null) {
                MDC.put(TraceHeaders.CORRELATION_ID, correlationId);
            }

            notificationService.getNotification("notif-order-created");
            log.info("Consumed ORDER_CREATED event. traceId={}, correlationId={}, orderId={}, headerTraceId={}", traceId, correlationId, notificationEventKafkaMessage.getPayload().getData().getCorrelationId(), headerTraceId);
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to consume ORDER_CREATED event, key={}", record.key(), ex);
            ack.acknowledge();
            throw new RuntimeException(ex);
        }

    }

    private String headerValue(
            ConsumerRecord<String, String> record, String key
    ) {
        Header header = record.headers().lastHeader(key);
        if (header == null || header.value() == null || header.value().length == 0) {
            return null;
        }
        return new String(header.value(), StandardCharsets.UTF_8);
    }
}
