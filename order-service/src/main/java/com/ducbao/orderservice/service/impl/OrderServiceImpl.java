package com.ducbao.orderservice.service.impl;

import com.ducbao.orderservice.dto.enums.CursorDirection;
import com.ducbao.orderservice.dto.enums.ErrorCode;
import com.ducbao.orderservice.dto.enums.OrderSortField;
import com.ducbao.orderservice.dto.enums.OrderStatus;
import com.ducbao.orderservice.dto.mapstruct.OrderMapstruct;
import com.ducbao.orderservice.dto.projection.OrderSearchProjection;
import com.ducbao.orderservice.dto.request.*;
import com.ducbao.orderservice.dto.response.BatchInsertOrderResponse;
import com.ducbao.orderservice.dto.response.CursorResponse;
import com.ducbao.orderservice.dto.response.OrderResponse;
import com.ducbao.orderservice.entity.Order;
import com.ducbao.orderservice.exception.BusinessException;
import com.ducbao.orderservice.messaging.OrderEventProducer;
import com.ducbao.orderservice.messaging.OrderCanceledProducer;
import com.ducbao.orderservice.repository.OrderRepository;
import com.ducbao.orderservice.repository.UserRepository;
import com.ducbao.orderservice.service.OrderService;
import com.ducbao.orderservice.utils.CursorCodecUtils;
import com.ducbao.orderservice.utils.HashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.query.SortDirection;
import org.slf4j.MDC;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ducbao.common.trace.TraceHeaders;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapstruct orderMapstruct;
    private final OrderEventProducer orderEventProducer;
    private final OrderBatchPersistenceService orderBatchPersistenceService;
    private final CursorCodecUtils cursorCodecUtils;
    private final OrderCanceledProducer orderCanceledProducer;

    @Override
    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }
        return orderMapstruct.mapToOrderResponse(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(CreateOrderRequest createOrderRequest) {
        String oldCorrelationId = MDC.get(TraceHeaders.CORRELATION_ID);
        if (createOrderRequest.getCorrelationId() != null && !createOrderRequest.getCorrelationId().isBlank()) {
            MDC.put(TraceHeaders.CORRELATION_ID, createOrderRequest.getCorrelationId());
        }
        try {
            if (orderRepository.existsByCorrelationId(createOrderRequest.getCorrelationId())) {
                log.error("Correlation Id {} already exists", createOrderRequest.getCorrelationId());
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            Order order = orderMapstruct.mapToCreateOrderRequest(createOrderRequest);
            Order savedOrder = orderRepository.save(order);
            orderEventProducer.publishOrderCreated(savedOrder);

            return orderMapstruct.mapToOrderResponse(savedOrder);
        } catch (Exception e) {
            log.error("Failed to create order with correlationId={}", createOrderRequest.getCorrelationId(), e);
            if (e instanceof BusinessException businessException) {
                throw businessException;
            }
            throw new BusinessException(ErrorCode.EXTERNAL_SERVICE_ERROR, e);
        } finally {
            if (oldCorrelationId == null) {
                MDC.remove(TraceHeaders.CORRELATION_ID);
            } else {
                MDC.put(TraceHeaders.CORRELATION_ID, oldCorrelationId);
            }
        }
    }

    @Override
    public Page<OrderSearchProjection> getOrders(OrderSearchRequest orderSearchRequest) {
        long searchStartNs = System.nanoTime();
        Pageable pageable = orderSearchRequest.pageable();
        Instant now = Instant.now();
        Instant startDate;
        Instant endDate;
        if (StringUtils.hasText(orderSearchRequest.getEndDate())) {
            endDate = Instant.parse(orderSearchRequest.getEndDate());
        } else {
            endDate = now;
        }
        if (StringUtils.hasText(orderSearchRequest.getStartDate())) {
            startDate = Instant.parse(orderSearchRequest.getStartDate());
        } else {
            startDate = endDate.minus(30, ChronoUnit.DAYS);
        }

        if (endDate.isBefore(startDate)) {
            log.error("End date cannot be before start date");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (startDate.plus(30, ChronoUnit.DAYS).isBefore(endDate)) {
            log.error("Date range cannot be more than 30 days");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (endDate.isAfter(LocalDateTime.now().toInstant(java.time.ZoneOffset.UTC))) {
            log.error("End date cannot be in the future");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        OrderStatus status = resolveOrderStatus(orderSearchRequest.getStatus());

        String keyword = orderSearchRequest.getKeyword();
        String userId = orderSearchRequest.getUserId();
        String customerTypeId = orderSearchRequest.getCustomerTypeId();
        String companyId = orderSearchRequest.getCompanyId();

        long countStartNs = System.nanoTime();
//        Long totalElements = orderRepository.countOrderByCriteria(
//                keyword,
//                status,
//                userId,
//                customerTypeId,
//                companyId,
//                startDate,
//                endDate
//        );
        long countDurationMs = (System.nanoTime() - countStartNs) / 1_000_000;
        log.info("searchOrders count query completed in {} ms", countDurationMs);

        long dataStartNs = System.nanoTime();
        List<OrderSearchProjection> content = orderRepository.findOrderByCriteria(
                keyword,
                status,
                userId,
                customerTypeId,
                companyId,
                startDate,
                endDate,
                pageable
        );
        long dataDurationMs = (System.nanoTime() - dataStartNs) / 1_000_000;
        log.info("searchOrders data query completed in {} ms, page={}, size={}, returned={}", dataDurationMs, pageable.getPageNumber(), pageable.getPageSize(), content.size());

        long totalDurationMs = (System.nanoTime() - searchStartNs) / 1_000_000;
        log.info("searchOrders completed in {} ms", totalDurationMs);

        return new PageImpl<>(content, pageable, 0);

    }

    @Override
    public OrderResponse updateOrderStatus(String orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }
        order.setStatus(OrderStatus.fromValue(status));
        Order savedOrder = orderRepository.save(order);
        return orderMapstruct.mapToOrderResponse(savedOrder);

    }

    @Override
    public CursorResponse<List<OrderResponse>> searchOrdersByCursor(OrderSearchCursorRequest request) {
        long startTime = System.nanoTime();
        log.info("searchOrdersByCursor:start rawRequest={}", request);
        Instant now = Instant.now();
        Instant startDate;
        Instant endDate;
        long phaseStart = System.nanoTime();
        if (StringUtils.hasText(request.getEndDate())) {
            endDate = Instant.parse(request.getEndDate());
        } else {
            endDate = now;
        }
        if (StringUtils.hasText(request.getStartDate())) {
            startDate = Instant.parse(request.getStartDate());
        } else {
            startDate = endDate.minus(30, ChronoUnit.DAYS);
        }
        log.info("searchOrdersByCursor:phase=dateRangeParse tookMs={} startDate={} endDate={}",
                (System.nanoTime() - phaseStart) / 1_000_000, startDate, endDate);

        phaseStart = System.nanoTime();
        if (endDate.isBefore(startDate)) {
            log.error("End date cannot be before start date");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (startDate.plus(30, ChronoUnit.DAYS).isBefore(endDate)) {
            log.error("Date range cannot be more than 30 days");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (endDate.isAfter(LocalDateTime.now().toInstant(java.time.ZoneOffset.UTC))) {
            log.error("End date cannot be in the future");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        log.info("searchOrdersByCursor:phase=dateRangeValidate tookMs={}",
                (System.nanoTime() - phaseStart) / 1_000_000);

        phaseStart = System.nanoTime();
        OrderStatus status = resolveOrderStatus(request.getStatus());
        CursorDirection cursorDirection = resolveCursorDirection(request.getDirection());
        OrderSortField sortField = OrderSortField.getOrderSortField(request.getSort());
        SortDirection sortDirection = resolveSortDirection(request.getOrder());
        boolean isFirstPage = !StringUtils.hasText(request.getCursor());
        log.info("searchOrdersByCursor:phase=resolveEnums tookMs={} resolved status={} cursorDirection={} sortField={} sortDirection={} isFirstPage={}",
                (System.nanoTime() - phaseStart) / 1_000_000, status, cursorDirection, sortField, sortDirection, isFirstPage);

        phaseStart = System.nanoTime();
        String filedHash = buildFilterHash(request, status, sortField, sortDirection, endDate, startDate);
        log.info("searchOrdersByCursor:phase=buildFilterHash tookMs={} filterHash={}",
                (System.nanoTime() - phaseStart) / 1_000_000, filedHash);
        CursorRequest cursorRequest = null;
        if (isFirstPage && CursorDirection.PREV.equals(cursorDirection)) {
            log.error("Cursor direction is PREV, but no cursor is provided");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }

        phaseStart = System.nanoTime();
        if (!isFirstPage) {
            cursorRequest = cursorCodecUtils.decode(request.getCursor());
            validateCursor(cursorRequest, sortField, sortDirection, filedHash);
        }
        log.info("searchOrdersByCursor:phase=decodeAndValidateCursor tookMs={} hasCursorPayload={} cursorPayloadSortField={} cursorPayloadSortDirection={} cursorCreatedAt={} cursorId={}",
                (System.nanoTime() - phaseStart) / 1_000_000,
                cursorRequest != null,
                cursorRequest == null ? null : cursorRequest.getSortField(),
                cursorRequest == null ? null : cursorRequest.getSortDirection(),
                cursorRequest == null ? null : cursorRequest.getCreatedAt(),
                cursorRequest == null ? null : cursorRequest.getId());

        phaseStart = System.nanoTime();
        Sort sort = buildSort(sortField, sortDirection, cursorDirection);
        int pageSize = request.getSize() == null ? 10 : request.getSize();
        Pageable pageable = PageRequest.of(0, pageSize + 1, sort);
        Specification<Order> specificationOrder = OrderSpecification.searchByCursor(
                request,
                status,
                startDate,
                endDate,
                sortField,
                sortDirection,
                cursorDirection,
                cursorRequest
        );
        log.info("searchOrdersByCursor:phase=buildQueryParts tookMs={} pageable={} sort={} keyword={} status={} userId={} customerTypeId={} companyId={}",
                (System.nanoTime() - phaseStart) / 1_000_000,
                pageable, sort, request.getKeyword(), status, request.getUserId(), request.getCustomerTypeId(), request.getCompanyId());

        phaseStart = System.nanoTime();
        List<Order> ordersEntity = orderRepository.findAll(specificationOrder, pageable).getContent();
        log.info("searchOrdersByCursor:phase=dbQuery tookMs={} rowsFetched={} requestedPageSizePlusOne={}",
                (System.nanoTime() - phaseStart) / 1_000_000, ordersEntity.size(), pageSize + 1);

        phaseStart = System.nanoTime();
        boolean hashMore = ordersEntity.size() > pageSize;
        List<Order> pageOrderConsent = new ArrayList<>(
                hashMore ? ordersEntity.subList(0, pageSize) : ordersEntity
        );

        if (CursorDirection.PREV.equals(cursorDirection)) {
            Collections.reverse(pageOrderConsent);
        }
        List<OrderResponse> orderResponseList = pageOrderConsent.stream().map(orderMapstruct::mapToOrderResponse).toList();
        log.info("searchOrdersByCursor:phase=postProcessAndMap tookMs={} hasMore={} resultSize={} cursorDirection={}",
                (System.nanoTime() - phaseStart) / 1_000_000, hashMore, orderResponseList.size(), cursorDirection);

        phaseStart = System.nanoTime();
        boolean hasNext;
        boolean hasPrev;

        if (CursorDirection.NEXT.equals(cursorDirection)) {
            hasNext = hashMore;
            hasPrev = !isFirstPage;
        } else {
            hasNext = !isFirstPage;
            hasPrev = hashMore;
        }

        String nextCursor = null;
        String prevCursor = null;

        if (!orderResponseList.isEmpty()) {
            OrderResponse lastOrder = orderResponseList.get(orderResponseList.size() - 1);
            OrderResponse firstOrder = orderResponseList.getFirst();
            if (hasNext) {
                nextCursor = buildCursor(lastOrder, sortField, sortDirection, filedHash);
            }
            if (hasPrev) {
                prevCursor = buildCursor(firstOrder, sortField, sortDirection, filedHash);
            }
        }
        log.info("searchOrdersByCursor:phase=buildResponseCursors tookMs={} hasNext={} hasPrev={} nextCursorPresent={} prevCursorPresent={}",
                (System.nanoTime() - phaseStart) / 1_000_000, hasNext, hasPrev, nextCursor != null, prevCursor != null);

        log.info("searchOrdersByCursor:done totalMs={}", (System.nanoTime() - startTime) / 1_000_000);
        return CursorResponse.<List<OrderResponse>>builder()
                .data(orderResponseList)
                .size(pageSize)
                .prevCursor(prevCursor)
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .hasPrev(hasPrev)
                .build();
    }

    /**
     * V2: clone từ searchOrdersByCursor nhưng dùng Slice để tránh count query.
     */
    public CursorResponse<List<OrderResponse>> searchOrdersByCursorV2(OrderSearchCursorRequest request) {
        long startTime = System.nanoTime();
        log.info("searchOrdersByCursorV2:start rawRequest={}", request);
        Instant now = Instant.now();
        Instant startDate;
        Instant endDate;
        long phaseStart = System.nanoTime();
        if (StringUtils.hasText(request.getEndDate())) {
            endDate = Instant.parse(request.getEndDate());
        } else {
            endDate = now;
        }
        if (StringUtils.hasText(request.getStartDate())) {
            startDate = Instant.parse(request.getStartDate());
        } else {
            startDate = endDate.minus(30, ChronoUnit.DAYS);
        }
        log.info("searchOrdersByCursorV2:phase=dateRangeParse tookMs={} startDate={} endDate={}",
                (System.nanoTime() - phaseStart) / 1_000_000, startDate, endDate);

        phaseStart = System.nanoTime();
        if (endDate.isBefore(startDate)) {
            log.error("End date cannot be before start date");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (startDate.plus(30, ChronoUnit.DAYS).isBefore(endDate)) {
            log.error("Date range cannot be more than 30 days");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (endDate.isAfter(LocalDateTime.now().toInstant(java.time.ZoneOffset.UTC))) {
            log.error("End date cannot be in the future");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        log.info("searchOrdersByCursorV2:phase=dateRangeValidate tookMs={}",
                (System.nanoTime() - phaseStart) / 1_000_000);

        phaseStart = System.nanoTime();
        OrderStatus status = resolveOrderStatus(request.getStatus());
        CursorDirection cursorDirection = resolveCursorDirection(request.getDirection());
        OrderSortField sortField = OrderSortField.getOrderSortField(request.getSort());
        SortDirection sortDirection = resolveSortDirection(request.getOrder());
        boolean isFirstPage = !StringUtils.hasText(request.getCursor());
        log.info("searchOrdersByCursorV2:phase=resolveEnums tookMs={} resolved status={} cursorDirection={} sortField={} sortDirection={} isFirstPage={}",
                (System.nanoTime() - phaseStart) / 1_000_000, status, cursorDirection, sortField, sortDirection, isFirstPage);

        phaseStart = System.nanoTime();
        String filedHash = buildFilterHash(request, status, sortField, sortDirection, endDate, startDate);
        log.info("searchOrdersByCursorV2:phase=buildFilterHash tookMs={} filterHash={}",
                (System.nanoTime() - phaseStart) / 1_000_000, filedHash);
        CursorRequest cursorRequest = null;
        if (isFirstPage && CursorDirection.PREV.equals(cursorDirection)) {
            log.error("Cursor direction is PREV, but no cursor is provided");
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }

        phaseStart = System.nanoTime();
        if (!isFirstPage) {
            cursorRequest = cursorCodecUtils.decode(request.getCursor());
            validateCursor(cursorRequest, sortField, sortDirection, filedHash);
        }
        log.info("searchOrdersByCursorV2:phase=decodeAndValidateCursor tookMs={} hasCursorPayload={} cursorPayloadSortField={} cursorPayloadSortDirection={} cursorCreatedAt={} cursorId={}",
                (System.nanoTime() - phaseStart) / 1_000_000,
                cursorRequest != null,
                cursorRequest == null ? null : cursorRequest.getSortField(),
                cursorRequest == null ? null : cursorRequest.getSortDirection(),
                cursorRequest == null ? null : cursorRequest.getCreatedAt(),
                cursorRequest == null ? null : cursorRequest.getId());

        phaseStart = System.nanoTime();
        Sort sort = buildSort(sortField, sortDirection, cursorDirection);
        int pageSize = request.getSize() == null ? 10 : request.getSize();
        Pageable pageable = PageRequest.of(0, pageSize + 1, sort);
        Specification<Order> specificationOrder = OrderSpecification.searchByCursor(
                request,
                status,
                startDate,
                endDate,
                sortField,
                sortDirection,
                cursorDirection,
                cursorRequest
        );
        log.info("searchOrdersByCursorV2:phase=buildQueryParts tookMs={} pageable={} sort={} keyword={} status={} userId={} customerTypeId={} companyId={}",
                (System.nanoTime() - phaseStart) / 1_000_000,
                pageable, sort, request.getKeyword(), status, request.getUserId(), request.getCustomerTypeId(), request.getCompanyId());

        phaseStart = System.nanoTime();
        Slice<Order> orderSlice = orderRepository.findBy(
                specificationOrder,
                query -> query.sortBy(sort).slice(PageRequest.of(0, pageSize + 1))
        );
        List<Order> ordersEntity = orderSlice.getContent();
        log.info("searchOrdersByCursorV2:phase=dbQueryWithSlice tookMs={} rowsFetched={} requestedPageSizePlusOne={} hasNextBySlice={}",
                (System.nanoTime() - phaseStart) / 1_000_000, ordersEntity.size(), pageSize + 1, orderSlice.hasNext());

        phaseStart = System.nanoTime();
        boolean hashMore = ordersEntity.size() > pageSize;
        List<Order> pageOrderConsent = new ArrayList<>(
                hashMore ? ordersEntity.subList(0, pageSize) : ordersEntity
        );

        if (CursorDirection.PREV.equals(cursorDirection)) {
            Collections.reverse(pageOrderConsent);
        }
        List<OrderResponse> orderResponseList = pageOrderConsent.stream().map(orderMapstruct::mapToOrderResponse).toList();
        log.info("searchOrdersByCursorV2:phase=postProcessAndMap tookMs={} hasMore={} resultSize={} cursorDirection={}",
                (System.nanoTime() - phaseStart) / 1_000_000, hashMore, orderResponseList.size(), cursorDirection);

        phaseStart = System.nanoTime();
        boolean hasNext;
        boolean hasPrev;

        if (CursorDirection.NEXT.equals(cursorDirection)) {
            hasNext = hashMore;
            hasPrev = !isFirstPage;
        } else {
            hasNext = !isFirstPage;
            hasPrev = hashMore;
        }

        String nextCursor = null;
        String prevCursor = null;

        if (!orderResponseList.isEmpty()) {
            OrderResponse lastOrder = orderResponseList.get(orderResponseList.size() - 1);
            OrderResponse firstOrder = orderResponseList.getFirst();
            if (hasNext) {
                nextCursor = buildCursor(lastOrder, sortField, sortDirection, filedHash);
            }
            if (hasPrev) {
                prevCursor = buildCursor(firstOrder, sortField, sortDirection, filedHash);
            }
        }
        log.info("searchOrdersByCursorV2:phase=buildResponseCursors tookMs={} hasNext={} hasPrev={} nextCursorPresent={} prevCursorPresent={}",
                (System.nanoTime() - phaseStart) / 1_000_000, hasNext, hasPrev, nextCursor != null, prevCursor != null);

        log.info("searchOrdersByCursorV2:done totalMs={}", (System.nanoTime() - startTime) / 1_000_000);
        return CursorResponse.<List<OrderResponse>>builder()
                .data(orderResponseList)
                .size(pageSize)
                .prevCursor(prevCursor)
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .hasPrev(hasPrev)
                .build();
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        if (OrderStatus.PAID.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setVersion(1L);
        orderRepository.save(order);
        orderCanceledProducer.publishOrderCancelled(order);
        return orderMapstruct.mapToOrderResponse(order);
    }

    private void validateCursor(
            CursorRequest payload,
            OrderSortField sortField,
            SortDirection sortDirection,
            String filterHash
    ) {
        if (payload == null) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
        if (!sortField.name().equals(payload.getSortField())) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }

        if (!sortDirection.name().equals(payload.getSortDirection())) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }

        if (!filterHash.equals(payload.getFilterHash())) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
    }

    private String buildCursor(
            OrderResponse item,
            OrderSortField sortField,
            SortDirection sortDirection,
            String filterHash
    ) {
        if (item == null || item.getId() == null || item.getCreatedAt() == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        String sortValue = extractSortValue(item, sortField);

        String sortFieldStr = sortField.name();
        CursorRequest cursorRequest = CursorRequest.builder()
                .sortField(sortFieldStr)
                .sortDirection(sortDirection.name())
                .filterHash(filterHash)
                .createdAt(item.getCreatedAt()).id(item.getId()).sortValue(sortValue).build();
        return cursorCodecUtils.encode(cursorRequest);
    }

    private String extractSortValue(OrderResponse item, OrderSortField sortField) {
        if (sortField == OrderSortField.CREATED_AT) {
            return item.getCreatedAt().toString();
        }

        if (sortField == OrderSortField.NAME) {
            if (item.getCustomerName() == null) {
                return "";
            }

            return item.getCustomerName();
        }

        throw new BusinessException(ErrorCode.USER_NOT_FOUND);
    }

    private String buildFilterHash(
            OrderSearchCursorRequest request,
            OrderStatus orderStatus,
            OrderSortField orderSortField,
            SortDirection sortDirection,
            Instant startDate,
            Instant endDate
    ) {
        String raw = String.join("|",
                orderStatus == null ? "" : orderStatus.name(),
                normalize(request.getUserId()),
                normalize(request.getCustomerTypeId()),
                normalize(request.getCompanyId()),
                normalize(request.getKeyword()),
                startDate.toString(),
                endDate.toString(),
                orderSortField.name(),
                sortDirection.name()
        );
        return HashUtil.sha256(raw);
    }

    private String normalize(String raw) {
        return StringUtils.hasText(raw) ? raw.trim() : "";
    }

    private OrderStatus resolveOrderStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }

        try {
            return OrderStatus.valueOf(status.trim().toUpperCase());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
    }

    private CursorDirection resolveCursorDirection(String direction) {
        if (!StringUtils.hasText(direction)) {
            return CursorDirection.NEXT;
        }

        try {
            return CursorDirection.valueOf(direction.trim().toUpperCase());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
    }

    private SortDirection resolveSortDirection(String order) {
        if (!StringUtils.hasText(order)) {
            return SortDirection.DESCENDING;
        }

        return switch (order.trim().toLowerCase()) {
            case "asc" -> SortDirection.ASCENDING;
            case "desc" -> SortDirection.DESCENDING;
            default -> throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        };
    }

    private Sort buildSort(OrderSortField sortField, SortDirection sortDirection, CursorDirection cursorDirection) {
        SortDirection effectiveDirection = CursorDirection.PREV.equals(cursorDirection) ? sortDirection.reverse() : sortDirection;
        Sort.Direction springDirection = toSpringDirection(effectiveDirection);
        if (sortField == OrderSortField.CREATED_AT) {
            return Sort.by(springDirection, "createdAt").and(Sort.by(springDirection, "id"));
        }

        return Sort.by(springDirection, sortField.getFieldName())
                .and(Sort.by(springDirection, "createdAt"))
                .and(Sort.by(springDirection, "id"));
    }

    private Sort.Direction toSpringDirection(SortDirection sortDirection) {
        return switch (sortDirection) {
            case ASCENDING -> Sort.Direction.ASC;
            case DESCENDING -> Sort.Direction.DESC;
        };
    }

    @Override
    public BatchInsertOrderResponse insertOrdersInBatch(BatchInsertOrderRequest request) {
        int totalOrders = request == null || request.getTotalOrders() == null ? 10000 : request.getTotalOrders();
        int requestedBatchSize = request == null || request.getBatchSize() == null ? 1000 : request.getBatchSize();
        int batchSize = Math.min(requestedBatchSize, totalOrders);
        List<String> userIds = userRepository.findAllActiveUserIds();

        long start = System.currentTimeMillis();
        int inserted = 0;

        while (inserted < totalOrders) {
            int currentBatch = Math.min(batchSize, totalOrders - inserted);
            List<Order> orders = new ArrayList<>(currentBatch);

            for (int i = 0; i < currentBatch; i++) {
                int sequence = inserted + i + 1;
                int quantity = ThreadLocalRandom.current().nextInt(1, 8);
                BigDecimal unitPrice = BigDecimal.valueOf(ThreadLocalRandom.current().nextLong(5_000, 500_000), 2);
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

                Order order = Order.builder()
                        .customerName("bulk-customer-" + (sequence % 5000))
                        .userId(userIds.isEmpty() ? null : userIds.get((sequence - 1) % userIds.size()))
                        .status(OrderStatus.PENDING)
                        .correlationId("bulk-" + UUID.randomUUID())
                        .totalAmount(lineTotal)
                        .sku("SKU-BULK-" + (sequence % 10000))
                        .quantity(quantity)
                        .unitPrice(unitPrice)
                        .lineTotal(lineTotal)
                        .build();
                orders.add(order);
            }

            orderBatchPersistenceService.saveBatch(orders);
            inserted += currentBatch;
        }

        long durationMs = System.currentTimeMillis() - start;
        return BatchInsertOrderResponse.builder()
                .requested(totalOrders)
                .inserted(inserted)
                .batchSize(batchSize)
                .durationMs(durationMs)
                .build();
    }
}
