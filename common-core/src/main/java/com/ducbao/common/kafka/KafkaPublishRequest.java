package com.ducbao.common.kafka;

import java.util.Map;
import java.util.Objects;

public final class KafkaPublishRequest<T> {
    private final String topic;
    private final String key;
    private final String eventType;
    private final String aggregateType;
    private final String aggregateId;
    private final int version;
    private final String producerService;
    private final String businessAction;
    private final String workflow;
    private final String step;
    private final T data;
    private final Map<String, String> attributes;

    private KafkaPublishRequest(Builder<T> builder) {
        this.topic = builder.topic;
        this.key = builder.key;
        this.eventType = builder.eventType;
        this.aggregateType = builder.aggregateType;
        this.aggregateId = builder.aggregateId;
        this.version = builder.version;
        this.producerService = builder.producerService;
        this.businessAction = builder.businessAction;
        this.workflow = builder.workflow;
        this.step = builder.step;
        this.data = builder.data;
        this.attributes = builder.attributes;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public String getTopic() { return topic; }
    public String getKey() { return key; }
    public String getEventType() { return eventType; }
    public String getAggregateType() { return aggregateType; }
    public String getAggregateId() { return aggregateId; }
    public int getVersion() { return version; }
    public String getProducerService() { return producerService; }
    public String getBusinessAction() { return businessAction; }
    public String getWorkflow() { return workflow; }
    public String getStep() { return step; }
    public T getData() { return data; }
    public Map<String, String> getAttributes() { return attributes; }

    public static final class Builder<T> {
        private String topic;
        private String key;
        private String eventType;
        private String aggregateType;
        private String aggregateId;
        private int version;
        private String producerService;
        private String businessAction;
        private String workflow;
        private String step;
        private T data;
        private Map<String, String> attributes;

        private Builder() {}

        public Builder<T> topic(String topic) { this.topic = topic; return this; }
        public Builder<T> key(String key) { this.key = key; return this; }
        public Builder<T> eventType(String eventType) { this.eventType = eventType; return this; }
        public Builder<T> aggregateType(String aggregateType) { this.aggregateType = aggregateType; return this; }
        public Builder<T> aggregateId(String aggregateId) { this.aggregateId = aggregateId; return this; }
        public Builder<T> version(int version) { this.version = version; return this; }
        public Builder<T> producerService(String producerService) { this.producerService = producerService; return this; }
        public Builder<T> businessAction(String businessAction) { this.businessAction = businessAction; return this; }
        public Builder<T> workflow(String workflow) { this.workflow = workflow; return this; }
        public Builder<T> step(String step) { this.step = step; return this; }
        public Builder<T> data(T data) { this.data = data; return this; }
        public Builder<T> attributes(Map<String, String> attributes) { this.attributes = attributes; return this; }

        public KafkaPublishRequest<T> build() {
            Objects.requireNonNull(topic, "topic must not be null");
            Objects.requireNonNull(eventType, "eventType must not be null");
            Objects.requireNonNull(aggregateType, "aggregateType must not be null");
            Objects.requireNonNull(aggregateId, "aggregateId must not be null");
            Objects.requireNonNull(producerService, "producerService must not be null");
            Objects.requireNonNull(businessAction, "businessAction must not be null");
            return new KafkaPublishRequest<>(this);
        }
    }
}
