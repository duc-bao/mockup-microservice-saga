package com.ducbao.common.util;

import com.ducbao.common.trace.TraceHeaders;
import com.ducbao.common.trace.TraceInfo;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import org.slf4j.MDC;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TraceInfoFactory {
    private TraceInfoFactory() {
    }

    public static TraceInfo fromCurrentContext(String service, String workflow, String step) {
        SpanContext spanContext = Span.current().getSpanContext();

        String traceId = spanContext.isValid() ? spanContext.getTraceId() : getMdc(TraceHeaders.TRACE_ID);
        String spanId = spanContext.isValid() ? spanContext.getSpanId() : getMdc(TraceHeaders.SPAN_ID);

        return TraceInfo.builder()
                .traceId(traceId)
                .spanId(spanId)
                .parentSpanId(getMdc(TraceHeaders.PARENT_SPAN_ID))
                .correlationId(getMdc(TraceHeaders.CORRELATION_ID))
                .sagaId(getMdc(TraceHeaders.SAGA_ID))
                .workflow(workflow)
                .step(step)
                .service(service)
                .requestId(getMdc(TraceHeaders.REQUEST_ID))
                .build();
    }

    public static Map<String, String> toKafkaHeaders(TraceInfo traceInfo) {
        Map<String, String> headers = new LinkedHashMap<>();
        putIfNotBlank(headers, TraceHeaders.TRACE_ID, traceInfo.getTraceId());
        putIfNotBlank(headers, TraceHeaders.SPAN_ID, traceInfo.getSpanId());
        putIfNotBlank(headers, TraceHeaders.PARENT_SPAN_ID, traceInfo.getParentSpanId());
        putIfNotBlank(headers, TraceHeaders.CORRELATION_ID, traceInfo.getCorrelationId());
        putIfNotBlank(headers, TraceHeaders.SAGA_ID, traceInfo.getSagaId());
        putIfNotBlank(headers, TraceHeaders.WORKFLOW, traceInfo.getWorkflow());
        putIfNotBlank(headers, TraceHeaders.STEP, traceInfo.getStep());
        putIfNotBlank(headers, TraceHeaders.SERVICE, traceInfo.getService());
        putIfNotBlank(headers, TraceHeaders.REQUEST_ID, traceInfo.getRequestId());
        return headers;
    }

    public static String currentTraceId() {
        SpanContext spanContext = Span.current().getSpanContext();
        if (spanContext.isValid()) {
            return spanContext.getTraceId();
        }
        return getMdc(TraceHeaders.TRACE_ID);
    }

    private static String getMdc(String key) {
        return MDC.get(key);
    }

    private static void putIfNotBlank(Map<String, String> headers, String key, String value) {
        if (value != null && !value.isBlank()) {
            headers.put(key, value);
        }
    }
}
