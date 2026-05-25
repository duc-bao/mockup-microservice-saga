package com.ducbao.common.event;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.Objects;

@JsonDeserialize(builder = PaymentCreatedEvent.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentCreatedEvent {
    private final String correlationId;
    private final String sku;
    private final Integer quantity;

    public PaymentCreatedEvent(String correlationId, String sku, Integer quantity) {
        this.correlationId = correlationId;
        this.sku = sku;
        this.quantity = quantity;
    }
    public static PaymentCreatedEvent.Builder builder() {
        return new PaymentCreatedEvent.Builder();
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    private PaymentCreatedEvent(PaymentCreatedEvent.Builder builder) {
        this.sku = builder.sku;
        this.quantity = builder.quantity;
        this.correlationId = builder.correlationId;
    }

    @JsonPOJOBuilder(withPrefix = "")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Builder {
        private String correlationId;
        private String sku;
        private Integer quantity;

        private Builder() {
        }

        public PaymentCreatedEvent.Builder sku(String sku) {
            this.sku = sku;
            return this;
        }

        public PaymentCreatedEvent.Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public PaymentCreatedEvent.Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public PaymentCreatedEvent build() {
            return new PaymentCreatedEvent(this);
        }
    }
}
