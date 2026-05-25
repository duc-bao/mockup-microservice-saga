package com.ducbao.orderservice.utils;

import com.ducbao.orderservice.dto.enums.ErrorCode;
import com.ducbao.orderservice.dto.request.CursorRequest;
import com.ducbao.orderservice.exception.BusinessException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Component
@RequiredArgsConstructor
public class CursorCodecUtils {
    private final ObjectMapper objectMapper;

    public String encode(CursorRequest object) {
        try {
            String json = objectMapper.writeValueAsString(object);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException e) {
            log.error("Error encoding cursor request: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
    }

    public CursorRequest decode(String encoded) {
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(encoded);
            String json = new String(decodedBytes, StandardCharsets.UTF_8);
            CursorRequest cursorRequest = objectMapper.readValue(json, CursorRequest.class);
            if (cursorRequest.getCreatedAt() == null || !StringUtils.hasText(cursorRequest.getId())) {
                log.error("Invalid cursor request: {}", json);
                throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
            }
            return cursorRequest;
        } catch (BusinessException e) {
            throw e;
        } catch (IllegalArgumentException | JsonProcessingException e) {
            log.error("Error decoding cursor request: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.ORDER_DATE_SEARCH_ERROR);
        }
    }
}
