package com.ducbao.orderservice.repository;

import com.ducbao.orderservice.dto.enums.OrderStatus;
import com.ducbao.orderservice.dto.projection.OrderSearchProjection;
import com.ducbao.orderservice.entity.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {
    boolean existsByCorrelationId(String correlationId);


    @Query(
            value = """
                    select o.id as id,
                           o.customerName as customerName,
                           o.userId as userId,
                           o.status as orderStatus,
                           o.correlationId as correlationId,
                           o.totalAmount as totalAmount,
                           o.createdAt as createdAt,
                           c.name as companyName,
                           t.name as customerType
                    from Order o inner join User u on o.userId = u.id
                    left join Company c on u.companyId = c.id
                    left join CustomerType t on u.customerTypeId = t.id
                    where ((o.createdAt <= :endDate and o.createdAt >= :startDate))
                    """, nativeQuery = false)
    List<OrderSearchProjection> findOrderByCriteria(
            @Param("keyword") String keyword,
            @Param("orderStatus") OrderStatus orderStatus,
            @Param("userId") String userId,
            @Param("customerTypeId") String customerTypeId,
            @Param("companyId") String companyId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            Pageable pageable
    );

    @Query(
            value = """
                    select count(o.id)
                    from Order o inner join User u on o.userId = u.id
                    left join Company c on u.companyId = c.id
                    left join CustomerType t on u.customerTypeId = t.id
                    where (:startDate is null or :endDate is null or (o.createdAt <= :endDate and o.createdAt >= :startDate))
                    and (:userId is null or o.userId = :userId)
                    and (:orderStatus is null or o.status = :orderStatus)
                    and (:customerTypeId is null or u.customerTypeId = :customerTypeId)
                    and (:companyId is null or u.companyId = :companyId)
                    and (:keyword is null or o.customerName like concat(:keyword, '%') or o.userId like concat(:keyword, '%')
                    or c.name like concat(:keyword, '%') or o.correlationId = :keyword)
                    """, nativeQuery = false)
    Long countOrderByCriteria(
            @Param("keyword") String keyword,
            @Param("orderStatus") OrderStatus orderStatus,
            @Param("userId") String userId,
            @Param("customerTypeId") String customerTypeId,
            @Param("companyId") String companyId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );
}
