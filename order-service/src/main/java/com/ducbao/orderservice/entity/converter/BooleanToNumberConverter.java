package com.ducbao.orderservice.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.math.BigDecimal;

@Converter(autoApply = false)
public class BooleanToNumberConverter implements AttributeConverter<Boolean, BigDecimal> {
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Override
    public BigDecimal convertToDatabaseColumn(Boolean attribute) {
        if (attribute == null) {
            return ZERO;
        }
        return attribute ? ONE : ZERO;
    }

    @Override
    public Boolean convertToEntityAttribute(BigDecimal dbData) {
        if (dbData == null) {
            return false;
        }
        return dbData.compareTo(BigDecimal.ZERO) != 0;
    }
}
