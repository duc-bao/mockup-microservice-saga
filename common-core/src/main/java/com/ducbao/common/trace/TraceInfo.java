package com.ducbao.common.trace;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Objects;

@JsonDeserialize(builder = TraceInfo.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class TraceInfo {
    private final String traceId;
    private final String spanId;
    private final String parentSpanId;
    private final String correlationId;
    private final String sagaId;
    private final String workflow;
    private final String step;
    private final String service;
    private final String requestId;
    private final Instant capturedAt;

    private TraceInfo(Builder builder) {
        this.traceId = builder.traceId;
        this.spanId = builder.spanId;
        this.parentSpanId = builder.parentSpanId;
        this.correlationId = builder.correlationId;
        this.sagaId = builder.sagaId;
        this.workflow = builder.workflow;
        this.step = builder.step;
        this.service = builder.service;
        this.requestId = builder.requestId;
        this.capturedAt = builder.capturedAt == null ? Instant.now() : builder.capturedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getTraceId() {
        return traceId;
    }

    public String getSpanId() {
        return spanId;
    }

    public String getParentSpanId() {
        return parentSpanId;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public String getSagaId() {
        return sagaId;
    }

    public String getWorkflow() {
        return workflow;
    }

    public String getStep() {
        return step;
    }

    public String getService() {
        return service;
    }

    public String getRequestId() {
        return requestId;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }

    @JsonPOJOBuilder(withPrefix = "")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Builder {
        private String traceId;
        private String spanId;
        private String parentSpanId;
        private String correlationId;
        private String sagaId;
        private String workflow;
        private String step;
        private String service;
        private String requestId;
        private Instant capturedAt;

        private Builder() {
        }

        public Builder traceId(String traceId) {
            this.traceId = traceId;
            return this;
        }

        public Builder spanId(String spanId) {
            this.spanId = spanId;
            return this;
        }

        public Builder parentSpanId(String parentSpanId) {
            this.parentSpanId = parentSpanId;
            return this;
        }

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder sagaId(String sagaId) {
            this.sagaId = sagaId;
            return this;
        }

        public Builder workflow(String workflow) {
            this.workflow = workflow;
            return this;
        }

        public Builder step(String step) {
            this.step = step;
            return this;
        }

        public Builder service(String service) {
            this.service = service;
            return this;
        }

        public Builder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public Builder capturedAt(Instant capturedAt) {
            this.capturedAt = capturedAt;
            return this;
        }

        public TraceInfo build() {
            Objects.requireNonNull(service, "service must not be null");
            return new TraceInfo(this);
        }
    }
}
