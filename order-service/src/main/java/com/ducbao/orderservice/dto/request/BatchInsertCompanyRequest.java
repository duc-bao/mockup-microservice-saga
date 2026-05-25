package com.ducbao.orderservice.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchInsertCompanyRequest {
    @Min(value = 1, message = "totalCompanies phai lon hon hoac bang 1")
    @Max(value = 1000000, message = "totalCompanies toi da la 1000000")
    private Integer totalCompanies = 1000;

    @Min(value = 1, message = "batchSize phai lon hon hoac bang 1")
    @Max(value = 10000, message = "batchSize toi da la 10000")
    private Integer batchSize = 500;
}
