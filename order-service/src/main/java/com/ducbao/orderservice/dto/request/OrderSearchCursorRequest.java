package com.ducbao.orderservice.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class OrderSearchCursorRequest extends OrderSearchRequest {
    @Size(message = "Cursor khong hop le", min = 1, max = 1000)
    private String cursor;
    @Pattern(regexp = "^(NEXT|PREV)$", message = "Order must be 'asc' or 'desc'")
    private String direction;
}
