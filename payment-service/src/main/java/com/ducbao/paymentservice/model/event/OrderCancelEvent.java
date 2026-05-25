package com.ducbao.paymentservice.model.event;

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
    private String reason;
    private String correlationId;
    private String status;
    private String userId;
}
