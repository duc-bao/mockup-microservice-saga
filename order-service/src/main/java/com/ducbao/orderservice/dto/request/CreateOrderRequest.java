package com.ducbao.orderservice.dto.request;

import com.ducbao.orderservice.dto.enums.OrderStatus;
import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderRequest {
    @NotBlank(message = "Ma SKU khong duoc de trong")
    private String sku;

    @NotNull(message = "So luong khong duoc de trong")
    @Min(value = 1, message = "So luong mua phai lon hon hoac bang 1")
    private Integer quantity;

    @NotNull(message = "Don gia khong duoc de trong")
    @DecimalMin(value = "0.0", message = "Don gia khong hop le")
    private BigDecimal unitPrice;

    @Column(name = "customer_name", length = 150)
    private String customerName;

    private String userId;

    private OrderStatus status;

    private String correlationId;

    private BigDecimal totalAmount;

    private BigDecimal lineTotal;
}
