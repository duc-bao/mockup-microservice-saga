package com.ducbao.common.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(builder = ApiResponse.ApiResponseBuilder.class)
public class ApiResponse<T> {
    private String code;
    private String description;
    private String statusCode;
    private String traceId;
    private MetaData metaData;
    private T data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonDeserialize(builder = MetaData.MetaDataBuilder.class)
    public static class MetaData {
        private Integer page;
        private Integer size;
        private Long totalElements;
        private Integer totalPages;

        @JsonPOJOBuilder(withPrefix = "")
        public static class MetaDataBuilder {
        }
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class ApiResponseBuilder<T> {
    }
}
