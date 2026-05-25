package com.ducbao.common.kafka;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

@JsonDeserialize(builder = KafkaMessage.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class KafkaMessage<T> {
    private final String topic;
    private final String key;
    private final Integer partition;
    private final Long timestamp;
    private final Map<String, String> headers;
    private final KafkaPayload<T> payload;

    private KafkaMessage(Builder<T> builder) {
        this.topic = builder.topic;
        this.key = builder.key;
        this.partition = builder.partition;
        this.timestamp = builder.timestamp;
        this.headers = builder.headers == null ? Map.of() : Collections.unmodifiableMap(builder.headers);
        this.payload = builder.payload;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public String getTopic() {
        return topic;
    }

    public String getKey() {
        return key;
    }

    public Integer getPartition() {
        return partition;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public KafkaPayload<T> getPayload() {
        return payload;
    }

    @JsonPOJOBuilder(withPrefix = "")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Builder<T> {
        private String topic;
        private String key;
        private Integer partition;
        private Long timestamp;
        private Map<String, String> headers;
        private KafkaPayload<T> payload;

        private Builder() {
        }

        public Builder<T> topic(String topic) {
            this.topic = topic;
            return this;
        }

        public Builder<T> key(String key) {
            this.key = key;
            return this;
        }

        public Builder<T> partition(Integer partition) {
            this.partition = partition;
            return this;
        }

        public Builder<T> timestamp(Long timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder<T> headers(Map<String, String> headers) {
            this.headers = headers;
            return this;
        }

        public Builder<T> payload(KafkaPayload<T> payload) {
            this.payload = payload;
            return this;
        }

        public KafkaMessage<T> build() {
            Objects.requireNonNull(topic, "topic must not be null");
            Objects.requireNonNull(timestamp, "timestamp must not be null");
            Objects.requireNonNull(payload, "payload must not be null");
            return new KafkaMessage<>(this);
        }
    }

    public static <T> KafkaMessage<T> of(String topic, String key, Map<String, String> headers, KafkaPayload<T> payload) {
        return KafkaMessage.<T>builder()
                .topic(topic)
                .key(key)
                .timestamp(Instant.now().toEpochMilli())
                .headers(headers)
                .payload(payload)
                .build();
    }
}
