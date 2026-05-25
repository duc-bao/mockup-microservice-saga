package com.ducbao.orderservice.dto.enums;

import com.ducbao.orderservice.exception.BusinessException;

public enum OrderSortField {
    CREATED_AT("createdAt"),
    NAME("customerName"),
    ;

    private final String fieldName;

    OrderSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static OrderSortField getOrderSortField(String fieldName) {
        if (fieldName == null) {
            return CREATED_AT;
        }

        String normalized = fieldName.trim().toLowerCase();
        return switch (normalized) {
            case "createdat", "created_at" -> CREATED_AT;
            case "name", "customername", "customer_name" -> NAME;
            default -> throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        };
    }
}
