package com.ducbao.orderservice.dto.mapstruct;

import com.ducbao.orderservice.dto.request.CreateOrderRequest;
import com.ducbao.orderservice.dto.response.OrderItemResponse;
import com.ducbao.orderservice.dto.response.OrderResponse;
import com.ducbao.orderservice.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.Collections;
import java.util.List;

// 1. unmappedTargetPolicy = ReportingPolicy.IGNORE:
// Tắt các cảnh báo đỏ lòm lúc build khi có trường ở DTO không có trong Entity
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapstruct {

    @Mapping(target = "customerName", source = "sku")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "items", source = "order", qualifiedByName = "wrapItemToList")
        // 1. Đổi tên trường đơn giản
    OrderResponse mapToOrderResponse(Order order);

    // MAPPING PHỤ: TỪ ORDER -> ORDER ITEM RESPONSE
    // ==========================================
    // Do Entity Order đang chứa sẵn sku, quantity, unitPrice...
    // Nên ta map thẳng nó thành OrderItemResponse
    OrderItemResponse mapToOrderItemResp(Order order);

    @Named("wrapItemToList")
    default List<OrderItemResponse> wrapItemToList(Order order) {
        if (order == null) return Collections.emptyList();
        // Gọi lại hàm mapping phụ ở trên để tạo ra 1 item
        OrderItemResponse item = mapToOrderItemResp(order);

        // Bọc nó vào trong 1 cái List (vì bảng Order của bạn thiết kế gộp 1-1)
        return Collections.singletonList(item);
    }


    Order mapToCreateOrderRequest(CreateOrderRequest createOrderRequest);
}
