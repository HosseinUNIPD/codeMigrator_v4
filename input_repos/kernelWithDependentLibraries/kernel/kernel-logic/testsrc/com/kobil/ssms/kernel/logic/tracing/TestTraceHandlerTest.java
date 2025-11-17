package com.kobil.ssms.kernel.logic.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

import io.opencensus.common.Scope;
import io.opencensus.trace.Annotation;
import io.opencensus.trace.Tracer;
import io.opencensus.trace.Tracing;
import io.opencensus.trace.config.TraceConfig;
import io.opencensus.trace.export.SpanData;
import io.opencensus.trace.export.SpanData.TimedEvent;
import io.opencensus.trace.samplers.Samplers;

public class TestTraceHandlerTest {
	
	TraceTestHandler traceHandler = null;
    
	@Before
	public void setup() {
		traceHandler = new TraceTestHandler();
		traceHandler.init();
		
        // For test purposes, we'll always sample
        TraceConfig traceConfig = Tracing.getTraceConfig();
        traceConfig.updateActiveTraceParams(
                traceConfig.getActiveTraceParams().toBuilder().setSampler(Samplers.alwaysSample()).build());
	}
	
	@Test
	public void testCustomTraceHandler() {
		
		Tracer tracer = Tracing.getTracer();
		
        // Do some work
        for (int i = 0; i < 5; i++) {
            String name = String.format("sample-%d", i);
            Scope ss = tracer.spanBuilder(name).startScopedSpan();
            tracer.getCurrentSpan().addAnnotation("This annotation is for " + name);
            ss.close();
        }
        
        List<SpanData> data = traceHandler.waitForExport(5);
        assertNotNull(data);
        assertEquals(5, data.size());
        
        // check traces in recorded span data in container named {@link SsmsTraceContainer}
        int counter = 0; 
        for(SpanData spanData : data) {
        	String name = String.format("sample-%d", counter);
        	assertEquals(name, spanData.getName());
        	TimedEvent<Annotation> annotation = spanData.getAnnotations().getEvents().get(0);
        	assertEquals("This annotation is for " + name, annotation.getEvent().getDescription());
        	counter++;
        }
	}

}
