package com.ducbao.orderservice.service.impl;

import com.ducbao.orderservice.dto.enums.ErrorCode;
import com.ducbao.orderservice.dto.mapstruct.OrderMapstruct;
import com.ducbao.orderservice.dto.request.OrderSearchCursorRequest;
import com.ducbao.orderservice.dto.response.OrderResponse;
import com.ducbao.orderservice.entity.Order;
import com.ducbao.orderservice.exception.BusinessException;
import com.ducbao.orderservice.messaging.OrderEventProducer;
import com.ducbao.orderservice.repository.OrderRepository;
import com.ducbao.orderservice.repository.UserRepository;
import com.ducbao.orderservice.utils.CursorCodecUtils;
import org.hibernate.query.SortDirection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplCursorTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderMapstruct orderMapstruct;

    @Mock
    private OrderEventProducer orderEventProducer;

    @Mock
    private OrderBatchPersistenceService orderBatchPersistenceService;

    @Mock
    private CursorCodecUtils cursorCodecUtils;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void searchOrdersByCursor_firstPage_queriesDataAndReturnsContent() {
        Instant endDate = Instant.now().minus(1, ChronoUnit.DAYS);
        Instant startDate = endDate.minus(10, ChronoUnit.DAYS);

        Order order = Order.builder()
                .id("order-1")
                .customerName("Alice")
                .build();
        order.setCreatedAt(endDate.minus(1, ChronoUnit.HOURS));
        OrderResponse response = OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .createdAt(order.getCreatedAt())
                .build();

        when(orderRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapstruct.mapToOrderResponse(order)).thenReturn(response);

        OrderSearchCursorRequest request = new OrderSearchCursorRequest();
        request.setSize(10);
        request.setOrder("desc");
        request.setSort("createdAt");
        request.setDirection("NEXT");
        request.setStartDate(startDate.toString());
        request.setEndDate(endDate.toString());

        var result = orderService.searchOrdersByCursor(request);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderRepository).findAll(any(Specification.class), pageableCaptor.capture());

        assertEquals(1, result.getData().size());
        assertEquals("order-1", result.getData().getFirst().getId());
        assertEquals(10, result.getSize());
        assertFalse(result.isHasNext());
        assertFalse(result.isHasPrev());
        assertNull(result.getNextCursor());
        assertNull(result.getPrevCursor());
        assertEquals(11, pageableCaptor.getValue().getPageSize());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
    }

    @Test
    void searchOrdersByCursor_invalidCursorSortDirectionIsRejected() {
        Instant endDate = Instant.now().minus(1, ChronoUnit.DAYS);
        Instant startDate = endDate.minus(10, ChronoUnit.DAYS);

        OrderSearchCursorRequest request = new OrderSearchCursorRequest();
        request.setSize(10);
        request.setOrder("desc");
        request.setSort("createdAt");
        request.setDirection("NEXT");
        request.setStartDate(startDate.toString());
        request.setEndDate(endDate.toString());
        request.setCursor("invalid-cursor");

        when(cursorCodecUtils.decode("invalid-cursor"))
                .thenThrow(new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR));

        BusinessException exception = assertThrows(BusinessException.class, () -> orderService.searchOrdersByCursor(request));
        assertEquals(ErrorCode.ORDER_DATE_SEARCH_ERROR, exception.getErrorCode());
    }
}
