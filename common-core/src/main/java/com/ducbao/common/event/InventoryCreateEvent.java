package com.ducbao.common.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.Objects;

@JsonDeserialize(builder = InventoryCreateEvent.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryCreateEvent {
    private final String correlationId;
    private final String sku;
    private final Integer quantity;

    public InventoryCreateEvent(String correlationId, String sku, Integer quantity) {
        this.correlationId = correlationId;
        this.sku = sku;
        this.quantity = quantity;
    }

    public static InventoryCreateEvent.Builder builder() {
        return new InventoryCreateEvent.Builder();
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

    private InventoryCreateEvent(InventoryCreateEvent.Builder builder) {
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

        public InventoryCreateEvent.Builder sku(String sku) {
            this.sku = sku;
            return this;
        }

        public InventoryCreateEvent.Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public InventoryCreateEvent.Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public InventoryCreateEvent build() {
            Objects.requireNonNull(sku, "sku must not be null");
            Objects.requireNonNull(quantity, "quantity must not be null");
            Objects.requireNonNull(correlationId, "correlationId must not be null");
            return new InventoryCreateEvent(this);
        }
    }
}
