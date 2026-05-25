package com.ducbao.orderservice.dto.response;

import com.ducbao.orderservice.dto.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    private String id;
    private String customerName;
    private String userId;
    private OrderStatus status;
    private String correlationId;
    private BigDecimal totalAmount;
    private Instant createdAt;
    private List<OrderItemResponse> items;
    private String customerTypeId;
    private String companyId;
    private String companyName;
}
