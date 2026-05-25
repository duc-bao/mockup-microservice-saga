package com.ducbao.orderservice.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchInsertOrderRequest {
    @Min(value = 1, message = "totalOrders phai lon hon hoac bang 1")
    @Max(value = 10000000, message = "totalOrders toi da la 1000000")
    private Integer totalOrders = 1000000;

    @Min(value = 1, message = "batchSize phai lon hon hoac bang 1")
    @Max(value = 50000, message = "batchSize toi da la 10000")
    private Integer batchSize = 1000;
}
