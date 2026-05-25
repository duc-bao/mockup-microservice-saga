package com.ducbao.orderservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CursorRequest {
    private Instant createdAt;
    private String id;
    private String sortValue;
    private String sortField;
    private String sortDirection;
    private String filterHash;
}
