package com.ducbao.paymentservice.model.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KafkaMessage<T> {
    /**
     * Unique id của message/event.
     * Dùng để idempotency, trace, debug.
     */
    private String messageId;

    private T data;
    /**
     * Tên event nghiệp vụ.
     * Ví dụ: ORDER_CREATED, PAYMENT_FAILED
     */
    private String eventType;

    private long timestamp;

    private String correlationId;

    private String aggregateId;

    private Map<String, String> attributes;
}
