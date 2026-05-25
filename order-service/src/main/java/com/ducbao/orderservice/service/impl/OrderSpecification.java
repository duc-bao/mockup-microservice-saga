package com.ducbao.orderservice.service.impl;

import com.ducbao.orderservice.dto.enums.CursorDirection;
import com.ducbao.orderservice.dto.enums.OrderSortField;
import com.ducbao.orderservice.dto.enums.OrderStatus;
import com.ducbao.orderservice.dto.request.CursorRequest;
import com.ducbao.orderservice.dto.request.OrderSearchCursorRequest;
import com.ducbao.orderservice.entity.Order;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.hibernate.query.SortDirection;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {
    public static Specification<Order> searchByCursor(
            OrderSearchCursorRequest request,
            OrderStatus status,
            Instant startDate,
            Instant endDate,
            OrderSortField sortField,
            SortDirection sortDirection,
            CursorDirection cursorDirection,
            CursorRequest cursorRequest
    ) {
        return (Root<Order> rootOrder, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(rootOrder.get("createdAt"), startDate));
            predicates.add(criteriaBuilder.lessThanOrEqualTo(rootOrder.get("createdAt"), endDate));
            if (status != null) {
                predicates.add(criteriaBuilder.equal(rootOrder.get("status"), status));
            }
            if (StringUtils.hasText(request.getUserId())) {
                predicates.add(criteriaBuilder.equal(rootOrder.get("userId"), request.getUserId()));
            }

            if (StringUtils.hasText(request.getCustomerTypeId())) {
                predicates.add(criteriaBuilder.equal(rootOrder.get("customerTypeId"), request.getCustomerTypeId()));
            }

            if (StringUtils.hasText(request.getKeyword())) {
                predicates.add(criteriaBuilder.like(rootOrder.get("customerName"), "%" + request.getKeyword() + "%"));
            }

            if (cursorRequest != null) {
                predicates.add(buildCursorPredicate(rootOrder, criteriaBuilder, sortField, sortDirection, cursorDirection, cursorRequest));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate buildCursorPredicate(
            Root<Order> rootOrder,
            CriteriaBuilder criteriaBuilder,
            OrderSortField sortField,
            SortDirection sortDirection,
            CursorDirection cursorDirection,
            CursorRequest cursorRequest
    ) {
        SortDirection effectiveDirection = CursorDirection.PREV.equals(cursorDirection) ? sortDirection.reverse() : sortDirection;
        if (sortField == OrderSortField.CREATED_AT) {
            return buildCursorCreatePredicate(rootOrder, criteriaBuilder, effectiveDirection, cursorRequest);
        }
        if (sortField == OrderSortField.NAME) {
            return buildCursorNamePridicate(rootOrder, criteriaBuilder, effectiveDirection, cursorRequest);
        }
        return buildStringCursorPredicate(rootOrder, criteriaBuilder, sortField, effectiveDirection, cursorRequest);
    }

    private static Predicate buildCursorCreatePredicate(
            Root<Order> rootOrder,
            CriteriaBuilder criteriaBuilder,
            SortDirection effectiveDirection,
            CursorRequest cursorRequest
    ) {
        Path<Instant> createdPath = rootOrder.get("createdAt");
        Path<String> idPath = rootOrder.get("id");

        Instant cursorCreatedAt = cursorRequest.getCreatedAt();
        if (effectiveDirection == SortDirection.ASCENDING) {
            return criteriaBuilder.or(
                    criteriaBuilder.greaterThan(createdPath, cursorCreatedAt),
                    criteriaBuilder.and(
                            criteriaBuilder.equal(createdPath, cursorCreatedAt),
                            criteriaBuilder.greaterThan(idPath, cursorRequest.getId())
                    )
            );
        }
        return criteriaBuilder.or(
                criteriaBuilder.lessThan(createdPath, cursorCreatedAt),
                criteriaBuilder.and(
                        criteriaBuilder.equal(createdPath, cursorCreatedAt),
                        criteriaBuilder.lessThan(idPath, cursorRequest.getId())
                )
        );
    }

    public static Predicate buildCursorNamePridicate(
            Root<Order> rootOrder,
            CriteriaBuilder criteriaBuilder,
            SortDirection effectiveDirection,
            CursorRequest cursorRequest
    ) {
        Path<String> namePath = rootOrder.get("customerName");
        Path<String> idPath = rootOrder.get("id");
        Path<Instant> createdAtPath = rootOrder.get("createdAt");
        String name = cursorRequest.getSortValue();

        Instant cursorCreatedAt = cursorRequest.getCreatedAt();
        String cursorId = cursorRequest.getId();

        if (effectiveDirection == SortDirection.ASCENDING) {
            return criteriaBuilder.or(
                    criteriaBuilder.greaterThan(namePath, name),
                    criteriaBuilder.and(
                            criteriaBuilder.equal(namePath, name),
                            criteriaBuilder.or(
                                    criteriaBuilder.greaterThan(createdAtPath, cursorCreatedAt),
                                    criteriaBuilder.and(
                                            criteriaBuilder.equal(createdAtPath, cursorCreatedAt),
                                            criteriaBuilder.greaterThan(idPath, cursorId)
                                    )
                            )
                    )
            );
        }
        return criteriaBuilder.or(
                criteriaBuilder.lessThan(namePath, name),
                criteriaBuilder.and(
                        criteriaBuilder.equal(namePath, name),
                        criteriaBuilder.or(
                                criteriaBuilder.lessThan(createdAtPath, cursorCreatedAt),
                                criteriaBuilder.and(
                                        criteriaBuilder.equal(createdAtPath, cursorCreatedAt),
                                        criteriaBuilder.lessThan(idPath, cursorId)
                                )
                        )
                )
        );
    }

    private static Predicate buildStringCursorPredicate(
            Root<Order> rootOrder,
            CriteriaBuilder criteriaBuilder,
            OrderSortField sortFiled,
            SortDirection effectiveDirection,
            CursorRequest cursorRequest
    ) {
        Path<String> sortValuePath = rootOrder.get(sortFiled.getFieldName());
        Path<String> idPath = rootOrder.get("id");
        Path<Instant> createdAtPath = rootOrder.get("createdAt");

        String cursorId = cursorRequest.getId();
        String cursorValue = cursorRequest.getSortValue();
        Instant cursorCreatedAt = cursorRequest.getCreatedAt();
        if (effectiveDirection == SortDirection.ASCENDING) {
            return criteriaBuilder.or(
                    criteriaBuilder.greaterThan(sortValuePath, cursorValue),
                    criteriaBuilder.and(
                            criteriaBuilder.equal(sortValuePath, cursorValue),
                            criteriaBuilder.or(
                                    criteriaBuilder.greaterThan(createdAtPath, cursorCreatedAt),
                                    criteriaBuilder.and(
                                            criteriaBuilder.equal(createdAtPath, cursorCreatedAt),
                                            criteriaBuilder.greaterThan(idPath, cursorId)
                                    )
                            )
                    )
            );
        }
        return criteriaBuilder.or(
                criteriaBuilder.lessThan(sortValuePath, cursorValue),
                criteriaBuilder.and(
                        criteriaBuilder.equal(sortValuePath, cursorValue),
                        criteriaBuilder.or(
                                criteriaBuilder.lessThan(createdAtPath, cursorCreatedAt),
                                criteriaBuilder.and(
                                        criteriaBuilder.equal(createdAtPath, cursorCreatedAt),
                                        criteriaBuilder.lessThan(idPath, cursorId)
                                )
                        )
                )
        );
    }
}
