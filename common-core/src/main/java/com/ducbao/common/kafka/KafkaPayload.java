package com.ducbao.common.kafka;

import com.ducbao.common.trace.TraceInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

@JsonDeserialize(builder = KafkaPayload.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class KafkaPayload<T> {
    private final String eventId;
    private final String eventType;
    private final String aggregateType;
    private final String aggregateId;
    private final int version;
    private final Instant occurredAt;
    private final String producerService;
    private final String businessAction;
    private final TraceInfo trace;
    private final T data;
    private final Map<String, String> attributes;

    private KafkaPayload(Builder<T> builder) {
        this.eventId = builder.eventId;
        this.eventType = builder.eventType;
        this.aggregateType = builder.aggregateType;
        this.aggregateId = builder.aggregateId;
        this.version = builder.version;
        this.occurredAt = builder.occurredAt;
        this.producerService = builder.producerService;
        this.businessAction = builder.businessAction;
        this.trace = builder.trace;
        this.data = builder.data;
        this.attributes = builder.attributes == null ? Map.of() : Collections.unmodifiableMap(builder.attributes);
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public int getVersion() {
        return version;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getProducerService() {
        return producerService;
    }

    public String getBusinessAction() {
        return businessAction;
    }

    public TraceInfo getTrace() {
        return trace;
    }

    public T getData() {
        return data;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    @JsonPOJOBuilder(withPrefix = "")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Builder<T> {
        private String eventId;
        private String eventType;
        private String aggregateType;
        private String aggregateId;
        private int version;
        private Instant occurredAt;
        private String producerService;
        private String businessAction;
        private TraceInfo trace;
        private T data;
        private Map<String, String> attributes;

        private Builder() {
        }

        public Builder<T> eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder<T> eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder<T> aggregateType(String aggregateType) {
            this.aggregateType = aggregateType;
            return this;
        }

        public Builder<T> aggregateId(String aggregateId) {
            this.aggregateId = aggregateId;
            return this;
        }

        public Builder<T> version(int version) {
            this.version = version;
            return this;
        }

        public Builder<T> occurredAt(Instant occurredAt) {
            this.occurredAt = occurredAt;
            return this;
        }

        public Builder<T> producerService(String producerService) {
            this.producerService = producerService;
            return this;
        }

        public Builder<T> businessAction(String businessAction) {
            this.businessAction = businessAction;
            return this;
        }

        public Builder<T> trace(TraceInfo trace) {
            this.trace = trace;
            return this;
        }

        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        public Builder<T> attributes(Map<String, String> attributes) {
            this.attributes = attributes;
            return this;
        }

        public KafkaPayload<T> build() {
            Objects.requireNonNull(eventId, "eventId must not be null");
            Objects.requireNonNull(eventType, "eventType must not be null");
            Objects.requireNonNull(aggregateType, "aggregateType must not be null");
            Objects.requireNonNull(aggregateId, "aggregateId must not be null");
            Objects.requireNonNull(occurredAt, "occurredAt must not be null");
            Objects.requireNonNull(producerService, "producerService must not be null");
            Objects.requireNonNull(businessAction, "businessAction must not be null");
            return new KafkaPayload<>(this);
        }
    }
}
