package com.ducbao.orderservice.service;

import com.ducbao.orderservice.dto.projection.OrderSearchProjection;
import com.ducbao.orderservice.dto.request.BatchInsertOrderRequest;
import com.ducbao.orderservice.dto.request.CreateOrderRequest;
import com.ducbao.orderservice.dto.request.OrderSearchCursorRequest;
import com.ducbao.orderservice.dto.request.OrderSearchRequest;
import com.ducbao.orderservice.dto.response.BatchInsertOrderResponse;
import com.ducbao.orderservice.dto.response.CursorResponse;
import com.ducbao.orderservice.dto.response.OrderResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderService {
    OrderResponse getOrder(String orderId);

    OrderResponse createOrder(CreateOrderRequest createOrderRequest);

    BatchInsertOrderResponse insertOrdersInBatch(BatchInsertOrderRequest request);

    Page<OrderSearchProjection> getOrders(OrderSearchRequest request);

    OrderResponse updateOrderStatus(String orderId, String status);

    CursorResponse<List<OrderResponse>> searchOrdersByCursor(OrderSearchCursorRequest request);

    CursorResponse<List<OrderResponse>> searchOrdersByCursorV2(OrderSearchCursorRequest request);

    OrderResponse cancelOrder(String orderId);
}
