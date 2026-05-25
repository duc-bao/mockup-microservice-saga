package com.ducbao.orderservice.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderCancelEvent {
    private String orderId;
    private String userId;
    private String reason;
    private String correlationId;
    private String status;
}
