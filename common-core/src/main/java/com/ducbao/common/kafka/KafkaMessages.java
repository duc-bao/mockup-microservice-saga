package com.ducbao.common.kafka;

import com.ducbao.common.trace.TraceInfo;
import com.ducbao.common.util.TraceInfoFactory;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class KafkaMessages {
    private KafkaMessages() {
    }

    public static <T> KafkaMessage<T> create(
            String topic,
            String key,
            String eventType,
            String aggregateType,
            String aggregateId,
            int version,
            String producerService,
            String businessAction,
            String workflow,
            String step,
            T data,
            Map<String, String> attributes
    ) {
        TraceInfo trace = TraceInfoFactory.fromCurrentContext(producerService, workflow, step);

        KafkaPayload<T> payload = KafkaPayload.<T>builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .version(version)
                .occurredAt(Instant.now())
                .producerService(producerService)
                .businessAction(businessAction)
                .trace(trace)
                .data(data)
                .attributes(attributes == null ? Map.of() : attributes)
                .build();

        return KafkaMessage.<T>builder()
                .topic(topic)
                .key(key)
                .timestamp(Instant.now().toEpochMilli())
                .headers(TraceInfoFactory.toKafkaHeaders(trace))
                .payload(payload)
                .build();
    }

    public static <T> KafkaMessage<T> create(KafkaPublishRequest<T> request) {
        return create(
                request.getTopic(),
                request.getKey(),
                request.getEventType(),
                request.getAggregateType(),
                request.getAggregateId(),
                request.getVersion(),
                request.getProducerService(),
                request.getBusinessAction(),
                request.getWorkflow(),
                request.getStep(),
                request.getData(),
                request.getAttributes()
        );
    }
}
