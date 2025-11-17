package com.kobil.ssms.kernel.logic.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import io.opencensus.common.Scope;
import io.opencensus.trace.Tracing;

@RunWith(MockitoJUnitRunner.class)
public class SpanContextLogicTest extends SpanInformationLogicTestBase {

	@InjectMocks
	SpanContextLogic spanContextLogic;

//	@Test
//	public void returnedContextIsCorrect_TracingEnabled() {
//		//when(traceManager.getTracer()).thenReturn(Tracing.getTracer());
//		when(traceManager.isTracingEnable()).thenReturn(true);
//
//		try (Scope s = Tracing.getTracer().spanBuilder("Unimportant").startScopedSpan()) {
//			spanContextLogic.retainCurrentSpanContext();
//			assertEquals("Returned context is wrong", Tracing.getTracer().getCurrentSpan().getContext(),
//					spanContextLogic.getRetainedOcSpanContext());
//		}
//	}

	@Test
	public void returnedContextIsNull_TracingDisabled() {
		when(traceManager.getCurrentSpan()).thenReturn(Tracing.getTracer().getCurrentSpan());
		when(traceManager.isTracingEnable()).thenReturn(false);

		try (Scope s = Tracing.getTracer().spanBuilder("Unimportant").startScopedSpan()) {
			spanContextLogic.retainCurrentSpanContext();
			assertNotNull("Context should not be retained when tracing is disabled.",
					spanContextLogic.getRetainedOcSpanContext());
			assertEquals("0000000000000000", spanContextLogic.getRetainedOcSpanContext().getSpanId().toLowerBase16());
			assertEquals("00000000000000000000000000000000", spanContextLogic.getRetainedOcSpanContext().getTraceId().toLowerBase16());
			assertFalse(spanContextLogic.getRetainedOcSpanContext().getTraceOptions().isSampled());
		}
	}
}
