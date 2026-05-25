package com.ducbao.paymentservice.model.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class KafkaMessageBuilder {
    public static <T> KafkaMessage<T> build(T data, String eventType, String aggregateId, int version, Map<String, String> attributes) {
        KafkaMessage<T> kafkaMessage = new KafkaMessage<>();
        kafkaMessage.setData(data);
        kafkaMessage.setMessageId(UUID.randomUUID().toString());
        kafkaMessage.setTimestamp(Instant.now().toEpochMilli());
        kafkaMessage.setCorrelationId(UUID.randomUUID().toString());
        kafkaMessage.setAggregateId(aggregateId);
        kafkaMessage.setEventType(eventType);
        return kafkaMessage;
    }
}
