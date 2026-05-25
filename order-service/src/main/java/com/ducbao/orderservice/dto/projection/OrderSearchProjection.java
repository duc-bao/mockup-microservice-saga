package com.ducbao.orderservice.dto.projection;


import com.ducbao.orderservice.dto.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public interface OrderSearchProjection {
    String getId();

    String getCustomerName();

    String getUserId();

    OrderStatus getOrderStatus();

    String getCorrelationId();

    String getTotalAmount();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    Instant getCreatedAt();

    String getCompanyName();

    String getCustomerType();

}
