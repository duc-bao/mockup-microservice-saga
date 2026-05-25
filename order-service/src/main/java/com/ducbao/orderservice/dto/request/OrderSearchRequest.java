package com.ducbao.orderservice.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class OrderSearchRequest extends SearchRequest {
    @Pattern(
            regexp = "^(PENDING|PROCESSING|PAID|SHIPPED|CANCELLED)$",
            message = "Status must be one of: PENDING, PROCESSING, PAID, SHIPPED, CANCELLED"
    )
    private String status;
    private String userId;
    private String customerTypeId;
    private String companyId;

    /**
     * ISO-8601 format.
     * Example: 2026-05-01T00:00:00Z
     */
    private String startDate;

    /**
     * ISO-8601 format.
     * Example: 2026-05-09T23:59:59Z
     */
    private String endDate;
}
