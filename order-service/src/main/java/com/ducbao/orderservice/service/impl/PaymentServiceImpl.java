package com.ducbao.orderservice.service.impl;

import com.ducbao.orderservice.dto.enums.ErrorCode;
import com.ducbao.orderservice.dto.response.OrderResponse;
import com.ducbao.orderservice.entity.Order;
import com.ducbao.orderservice.exception.BusinessException;
import com.ducbao.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl {
    private final OrderRepository orderRepository;

    public Order checkOrderStatus(String correlationId) {

        try {
            return null;
        } catch (Exception e) {
            log.error("Exception occurred while checking order status", e);
            throw new RuntimeException("Exception occurred while checking order status", e);
        }
    }
}
