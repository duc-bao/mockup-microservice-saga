package com.ducbao.orderservice.utils;

import com.ducbao.orderservice.dto.enums.ErrorCode;
import com.ducbao.orderservice.dto.request.CursorRequest;
import com.ducbao.orderservice.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CursorCodecUtilsTests {

    private final CursorCodecUtils cursorCodecUtils = new CursorCodecUtils(new ObjectMapper().findAndRegisterModules());

    @Test
    void decode_invalidBase64_returnsOrderDateSearchError() {
        BusinessException exception = assertThrows(BusinessException.class, () -> cursorCodecUtils.decode("not-a-cursor"));

        assertEquals(ErrorCode.ORDER_DATE_SEARCH_ERROR, exception.getErrorCode());
    }

    @Test
    void encodeAndDecode_roundTripsCursorPayload() {
        CursorRequest request = CursorRequest.builder()
                .createdAt(Instant.parse("2026-05-09T10:00:00Z"))
                .id("order-1")
                .sortValue("Alice")
                .sortField("NAME")
                .sortDirection("ASCENDING")
                .filterHash("hash")
                .build();

        String encoded = cursorCodecUtils.encode(request);
        CursorRequest decoded = cursorCodecUtils.decode(encoded);

        assertEquals(request.getCreatedAt(), decoded.getCreatedAt());
        assertEquals(request.getId(), decoded.getId());
        assertEquals(request.getSortValue(), decoded.getSortValue());
        assertEquals(request.getSortField(), decoded.getSortField());
        assertEquals(request.getSortDirection(), decoded.getSortDirection());
        assertEquals(request.getFilterHash(), decoded.getFilterHash());
    }
}
