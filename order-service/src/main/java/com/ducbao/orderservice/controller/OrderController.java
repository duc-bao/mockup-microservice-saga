package com.ducbao.orderservice.controller;

import com.ducbao.common.api.ApiResponse;
import com.ducbao.common.api.ApiResponses;
import com.ducbao.orderservice.dto.projection.OrderSearchProjection;
import com.ducbao.orderservice.dto.request.BatchInsertOrderRequest;
import com.ducbao.orderservice.dto.request.CreateOrderRequest;
import com.ducbao.orderservice.dto.request.OrderSearchCursorRequest;
import com.ducbao.orderservice.dto.request.OrderSearchRequest;
import com.ducbao.orderservice.dto.response.BatchInsertOrderResponse;
import com.ducbao.orderservice.dto.response.CursorResponse;
import com.ducbao.orderservice.dto.response.OrderResponse;
import com.ducbao.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @RequestBody @Valid CreateOrderRequest request
    ) {
        ApiResponse<OrderResponse> orderResp = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.CREATED.name(), orderService.createOrder(request)
        );
        return ResponseEntity.ok(orderResp);
    }

    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<BatchInsertOrderResponse>> batchInsertOrders(
            @RequestBody @Valid BatchInsertOrderRequest request
    ) {
        ApiResponse<BatchInsertOrderResponse> response = ApiResponses.ok(
                "200", "Thanh cong", HttpStatus.CREATED.name(), orderService.insertOrdersInBatch(request)
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<OrderSearchProjection>>> searchOrders(
            @RequestBody @Valid OrderSearchRequest request
    ) {
        Page<OrderSearchProjection> page = orderService.getOrders(request);
        ApiResponse.MetaData metaData = ApiResponse.MetaData.builder()
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .size(page.getSize())
                .page(page.getNumber())
                .build();
        return ResponseEntity.ok(ApiResponses.ok("200", "Thanh cong", HttpStatus.OK.name(), page.getContent(), metaData));
    }

    @PostMapping("/search/v2")
    public ResponseEntity<ApiResponse<List<OrderSearchProjection>>> searchOrdersV2(
            @RequestBody @Valid OrderSearchRequest request
    ) {
        Page<OrderSearchProjection> page = orderService.getOrders(request);
        ApiResponse.MetaData metaData = ApiResponse.MetaData.builder()
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .size(page.getSize())
                .page(page.getNumber())
                .build();
        return ResponseEntity.ok(ApiResponses.ok("200", "Thanh cong", HttpStatus.OK.name(), page.getContent(), metaData));
    }

    @PostMapping("/search/cursor")
    public ResponseEntity<ApiResponse<CursorResponse<List<OrderResponse>>>> searchOrdersByCursor(
            @RequestBody @Valid OrderSearchCursorRequest request
    ) {
        CursorResponse<List<OrderResponse>> response = orderService.searchOrdersByCursor(request);
        return ResponseEntity.ok(ApiResponses.ok("200", "Thanh cong", HttpStatus.OK.name(), response));
    }

    @PostMapping("/search/cursor/v2")
    public ResponseEntity<ApiResponse<CursorResponse<List<OrderResponse>>>> searchOrdersByCursorV2(
            @RequestBody @Valid OrderSearchCursorRequest request
    ) {
        CursorResponse<List<OrderResponse>> response = orderService.searchOrdersByCursorV2(request);
        return ResponseEntity.ok(ApiResponses.ok("200", "Thanh cong", HttpStatus.OK.name(), response));
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable("id") String orderId
    ) {
        OrderResponse orderResp = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(ApiResponses.ok("200", "Thanh cong", HttpStatus.OK.name(), orderResp));
    }
}
