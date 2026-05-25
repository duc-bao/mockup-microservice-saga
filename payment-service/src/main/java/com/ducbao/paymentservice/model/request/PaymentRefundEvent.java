package com.ducbao.paymentservice.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRefundEvent {
    private String correlationId;
    private String orderId;
    private String reason;
    private String paymentId;
}
