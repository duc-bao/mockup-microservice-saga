package com.ducbao.orderservice.exception;

import com.ducbao.common.api.ApiResponse;
import com.ducbao.common.api.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class AdvanceException {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> exception(Exception e) {
        log.error("Exception handler caught an error", e);
        ApiResponse<Object> apiResponse = ApiResponses.fail(
                "500",
                e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.name()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);
    }


    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> businessException(BusinessException e) {
        // 2. Nếu bạn MUỐN in toàn bộ Stack Trace để tìm root cause,
        // hãy truyền 'e' vào vị trí cuối cùng KHÔNG kèm placeholder {}.
        log.warn("Business Exception occurred: Code={}, Message={}",
                e.getErrorCode().getCode(),
                e.getErrorCode().getMessage(),
                e);


        ApiResponse<Object> apiResponse = ApiResponses.fail(
                e.getErrorCode().getCode(),
                e.getMessage(),
                e.getErrorCode().getHttpStatus().toString()
        );
        return ResponseEntity.status(e.getErrorCode().getHttpStatus()).body(apiResponse);
    }
}
