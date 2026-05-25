package com.ducbao.common.trace;

public final class TraceHeaders {
    public static final String TRACE_ID = "traceId";
    public static final String SPAN_ID = "spanId";
    public static final String PARENT_SPAN_ID = "parentSpanId";
    public static final String CORRELATION_ID = "correlationId";
    public static final String SAGA_ID = "sagaId";
    public static final String WORKFLOW = "workflow";
    public static final String STEP = "step";
    public static final String SERVICE = "service";
    public static final String REQUEST_ID = "requestId";

    private TraceHeaders() {
    }
}
