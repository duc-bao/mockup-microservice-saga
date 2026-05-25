package com.ducbao.common.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.math.BigDecimal;
import java.util.Objects;

@JsonDeserialize(builder = OrderCreatedEvent.Builder.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class OrderCreatedEvent {
    private final String orderId;
    private final String correlationId;
    private final String customerName;
    private final String sku;
    private final Integer quantity;
    private final BigDecimal totalAmount;
    private final String status;

    private OrderCreatedEvent(Builder builder) {
        this.orderId = builder.orderId;
        this.correlationId = builder.correlationId;
        this.customerName = builder.customerName;
        this.sku = builder.sku;
        this.quantity = builder.quantity;
        this.totalAmount = builder.totalAmount;
        this.status = builder.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    @JsonPOJOBuilder(withPrefix = "")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Builder {
        private String orderId;
        private String correlationId;
        private String customerName;
        private String sku;
        private Integer quantity;
        private BigDecimal totalAmount;
        private String status;

        private Builder() {
        }

        public Builder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder sku(String sku) {
            this.sku = sku;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public OrderCreatedEvent build() {
            Objects.requireNonNull(orderId, "orderId must not be null");
            Objects.requireNonNull(correlationId, "correlationId must not be null");
            Objects.requireNonNull(sku, "sku must not be null");
            Objects.requireNonNull(quantity, "quantity must not be null");
            return new OrderCreatedEvent(this);
        }
    }
}
