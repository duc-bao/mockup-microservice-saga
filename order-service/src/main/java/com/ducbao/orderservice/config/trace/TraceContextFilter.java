package com.ducbao.orderservice.config.trace;

import com.ducbao.common.trace.TraceHeaders;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String traceId = firstNonBlank(
                request.getHeader(TraceHeaders.TRACE_ID),
                request.getHeader("X-Trace-Id"),
                UUID.randomUUID().toString().replace("-", "")
        );
        String spanId = firstNonBlank(
                request.getHeader(TraceHeaders.SPAN_ID),
                UUID.randomUUID().toString().replace("-", "").substring(0, 16)
        );
        String correlationId = firstNonBlank(
                request.getHeader(TraceHeaders.CORRELATION_ID),
                request.getHeader("X-Correlation-Id"),
                null
        );
        String requestId = firstNonBlank(
                request.getHeader(TraceHeaders.REQUEST_ID),
                request.getHeader("X-Request-Id"),
                UUID.randomUUID().toString()
        );

        MDC.put(TraceHeaders.TRACE_ID, traceId);
        MDC.put(TraceHeaders.SPAN_ID, spanId);
        MDC.put(TraceHeaders.REQUEST_ID, requestId);
        if (isNotBlank(correlationId)) {
            MDC.put(TraceHeaders.CORRELATION_ID, correlationId);
        }

        response.setHeader(TraceHeaders.TRACE_ID, traceId);
        response.setHeader(TraceHeaders.REQUEST_ID, requestId);
        if (isNotBlank(correlationId)) {
            response.setHeader(TraceHeaders.CORRELATION_ID, correlationId);
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TraceHeaders.TRACE_ID);
            MDC.remove(TraceHeaders.SPAN_ID);
            MDC.remove(TraceHeaders.CORRELATION_ID);
            MDC.remove(TraceHeaders.REQUEST_ID);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (isNotBlank(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
