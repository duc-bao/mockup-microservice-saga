package com.ducbao.paymentservice.service.impl;

import com.ducbao.paymentservice.model.enums.PaymentMethod;
import com.ducbao.paymentservice.service.PaymentGatewayStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PaymentGatewayFactory {
    private final Map<PaymentMethod, PaymentGatewayStrategy> strategiesMap;

    public PaymentGatewayFactory(List<PaymentGatewayStrategy> strategies) {
        this.strategiesMap = strategies.stream().collect(
                Collectors.collectingAndThen(
                        Collectors.toMap(  // List thành cái Map
                                PaymentGatewayStrategy::getPaymentMethod, // Lấy cái gì làm Key?
                                Function.identity(), // Lấy cái gì làm Value?
                                (existing, replacement) -> {
                                    throw new IllegalStateException("Duplicate key " + existing);
                                },
                                () -> new EnumMap<>(PaymentMethod.class) // phải xài EnumMap chứ không xài HashMap mặc định).
                        ),
                        Collections::unmodifiableMap // Việc cuối cùng: Collections::unmodifiableMap (Bọc kết quả lại để khóa/đóng băng nó
                )
        );
    }

    public PaymentGatewayStrategy getStrategy(PaymentMethod paymentMethod) {
        PaymentGatewayStrategy strategy = strategiesMap.get(paymentMethod);

        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        }

        return strategy;
    }
}
