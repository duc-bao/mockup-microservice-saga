package com.ducbao.orderservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CursorResponse<T> {
    T data;
    int size;
    boolean hasNext;
    String nextCursor;
    String prevCursor;
    boolean hasPrev;
}
