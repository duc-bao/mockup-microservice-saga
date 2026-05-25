package com.ducbao.orderservice.service.impl;

import com.ducbao.orderservice.entity.Order;
import com.ducbao.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderBatchPersistenceService {
    private final OrderRepository orderRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveBatch(List<Order> orders) {
        orderRepository.saveAll(orders);
    }
}
