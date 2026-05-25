package com.ducbao.paymentservice.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.math.BigDecimal;

@Converter(autoApply = false)
public class BooleanToNumberConverter implements AttributeConverter<Boolean, BigDecimal> {
    @Override
    public BigDecimal convertToDatabaseColumn(Boolean attribute) {
        if (attribute == null) {
            return BigDecimal.ZERO;
        }
        return attribute ? BigDecimal.ONE : BigDecimal.ZERO;
    }

    @Override
    public Boolean convertToEntityAttribute(BigDecimal dbData) {
        if (dbData == null) {
            return false;
        }
        return dbData.compareTo(BigDecimal.ZERO) != 0;
    }
}
