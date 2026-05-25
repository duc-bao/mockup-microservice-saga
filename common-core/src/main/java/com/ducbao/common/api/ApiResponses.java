package com.ducbao.common.api;

import com.ducbao.common.util.TraceInfoFactory;

public final class ApiResponses {
    private ApiResponses() {
    }

    public static <T> ApiResponse<T> ok(String code, String description, String statusCode, T data) {
        return ApiResponse.<T>builder()
                .code(code)
                .description(description)
                .statusCode(statusCode)
                .traceId(TraceInfoFactory.currentTraceId())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> ok(
            String code,
            String description,
            String statusCode,
            T data,
            ApiResponse.MetaData metaData
    ) {
        return ApiResponse.<T>builder()
                .code(code)
                .description(description)
                .statusCode(statusCode)
                .traceId(TraceInfoFactory.currentTraceId())
                .metaData(metaData)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> fail(String code, String description, String statusCode) {
        return fail(code, description, statusCode, null);
    }

    public static <T> ApiResponse<T> fail(String code, String description, String statusCode, T data) {
        return ApiResponse.<T>builder()
                .code(code)
                .description(description)
                .statusCode(statusCode)
                .traceId(TraceInfoFactory.currentTraceId())
                .data(data)
                .build();
    }
}
