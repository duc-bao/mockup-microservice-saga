package com.ducbao.orderservice.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class SearchRequest {
    private String keyword;

    @Builder.Default
    private String sort = "createdAt";
    @Builder.Default
    @Pattern(regexp = "^(asc|desc|ASC|DESC)$", message = "Order must be 'asc' or 'desc'")
    private String order = "desc";
    @Min(value = 1, message = "Page phai lon hon hoac bang 1")
    @Max(value = 200, message = "Page toi da 200")
    @Builder.Default
    private Integer page = 1;
    @Min(value = 1, message = "Size phai lon hon hoac bang 1")
    @Max(value = 100, message = "Size toi da 100")
    @Builder.Default
    private Integer size = 10;

    public Pageable pageable() {
        int jpaPage = (this.page != null && this.page > 0) ? this.page - 1 : 0;
        int jpaSize = (this.size != null && this.size > 0) ? this.size : 10;

        Sort.Direction direction = this.order.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortProperty = StringUtils.hasText(this.sort) ? this.sort : "createdAt";
        return PageRequest.of(jpaPage, jpaSize, Sort.by(direction, sortProperty));
    }

    public String getKeyword() {
        return StringUtils.hasText(this.keyword) ? this.keyword.trim() : null;
    }
}

