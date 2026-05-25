package com.ducbao.paymentservice.repository;

import com.ducbao.paymentservice.entity.Payment;
import com.ducbao.paymentservice.entity.PaymentStatus;
import com.ducbao.paymentservice.model.enums.PaymentMethod;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByCorrelationId(String correlationId);

    boolean existsByCorrelationId(String correlationId);

    @Query(value = "SELECT p FROM Payment p WHERE p.orderId = :orderId")
    Optional<Payment> findByOrderIdByUpdate(@Param("orderId") String orderId);

    @Modifying
    @Query(value = """
                update Payment p 
                set p.status = :status,
                p.description = :description
                where p.orderId =  :orderId
                and p.status = :currentStatus
            """)
    int updatePaymentStatus(@Param("orderId") String orderId, @Param("currentStatus") PaymentStatus currentStatus, @Param("status") PaymentStatus status, @Param("description") String description);
}
