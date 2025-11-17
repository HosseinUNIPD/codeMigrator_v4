package com.kobil.ssms.kernel.logic.jgroups.tracing;

import java.io.Serializable;

import io.opencensus.trace.SpanContext;
import io.opencensus.trace.SpanId;
import io.opencensus.trace.TraceId;
import io.opencensus.trace.TraceOptions;
import io.opencensus.trace.Tracestate;

public class SsmsSpanContext implements Serializable {
    private static final long serialVersionUID = 5147942135542676133L;

    private final byte[] traceId;
    private final byte[] spanId;
    private final byte traceOptions;

    SsmsSpanContext(SpanContext spanContext) {
    	this.traceId = spanContext.getTraceId().getBytes();
        this.spanId = spanContext.getSpanId().getBytes();
        this.traceOptions = spanContext.getTraceOptions().getByte();
    }

    public SpanContext getContext() {
    	TraceId tId = TraceId.fromBytes(this.traceId);
        SpanId sId = SpanId.fromBytes(this.spanId);
        TraceOptions options = TraceOptions.fromByte(traceOptions);
        Tracestate state = Tracestate.builder().build();

        return SpanContext.create(tId, sId, options, state);
    }
}
