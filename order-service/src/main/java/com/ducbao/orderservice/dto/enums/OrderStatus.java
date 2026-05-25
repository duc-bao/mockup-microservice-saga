package com.ducbao.orderservice.dto.enums;

import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
public enum OrderStatus {

    PENDING("P", "Chờ thanh toán"),
    PROCESSING("PR", "Đang xử lý"),
    PAID("S", "Đã thanh toán"),
    SHIPPED("SH", "Đang giao hàng"),
    CANCELLED("C", "Đã hủy");

    private final String value;
    private final String description;
    private static final Map<String, OrderStatus> CODE_MAP;

    static {
        Map<String, OrderStatus> map = new HashMap<>();
        for (OrderStatus status : values()) {
            map.put(status.getValue(), status);
        }
        CODE_MAP = Collections.unmodifiableMap(map);
    }

    OrderStatus(final String value, final String description) {
        this.value = value;
        this.description = description;
    }

    public static OrderStatus fromValue(String code) {
        OrderStatus orderStatus = CODE_MAP.get(code);
        if (orderStatus == null) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + code);
        }
        return orderStatus;
    }
}
