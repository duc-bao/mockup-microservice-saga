package com.ducbao.orderservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchInsertReferenceResponse {
    private Integer requested;
    private Integer inserted;
    private Integer batchSize;
    private Long durationMs;
}
