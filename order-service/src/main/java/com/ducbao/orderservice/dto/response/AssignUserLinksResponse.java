package com.ducbao.orderservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignUserLinksResponse {
    private Integer totalUsers;
    private Integer updatedUsers;
    private Integer customerTypePoolSize;
    private Integer companyPoolSize;
    private Long durationMs;
}
