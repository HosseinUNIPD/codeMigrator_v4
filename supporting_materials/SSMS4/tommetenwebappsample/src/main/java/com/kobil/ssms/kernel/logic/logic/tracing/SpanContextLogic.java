package com.kobil.ssms.kernel.logic.logic.tracing;

import jakarta.enterprise.context.RequestScoped;

import io.opencensus.trace.SpanContext;

@RequestScoped
public class SpanContextLogic extends SpanInformationLogic {

	private SpanContext retainedSpanOcCtx;

	/**
	 * Call this method if you need to store your current {@link io.opencensus.trace.SpanContext}.
	 * This can be useful if you switched contexts, and need to come back to one of it later. 
	 */
	public void retainCurrentSpanContext() {
		retainedSpanOcCtx = traceManager.getCurrentSpan().getContext();
	}

	/**
	 * @return The {@link io.opencensus.trace.SpanContext} which was retained at a previous point of time,
	 * or {@code null} if no span was retained. 
	 */
	public SpanContext getRetainedOcSpanContext() {
		return retainedSpanOcCtx;
	}
}
