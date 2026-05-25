package com.ducbao.orderservice.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignUserLinksRequest {
    @NotEmpty(message = "customerTypeIds khong duoc rong")
    private List<String> customerTypeIds;

    @NotEmpty(message = "companyIds khong duoc rong")
    private List<String> companyIds;
}
