package com.kobil.ssms.kernel.logic.logic.tracing;

import java.util.Map;
import java.util.function.Supplier;

import jakarta.annotation.Nullable;
import jakarta.servlet.ServletResponse;

import io.opencensus.common.Scope;
import io.opencensus.implcore.trace.RecordEventsSpanImpl;
import io.opencensus.trace.*;
import io.opencensus.trace.Span.Kind;
import io.opencensus.trace.export.SpanData;

/**
 * 
 * @author Tarana Desai
 *
 */
public interface TraceManager {
	
	/**
	 * Adds annotations description and attributes to current span.
	 * 
	 * @param description - Annotation description supplier
	 * @param attributesSupplier - Annotation attributes supplier
	 * 
	 */
	void addAnnotation(Supplier<String> description, Supplier<Map<String, AttributeValue>> attributesSupplier);

	/**
	 * Adds description to current span.
	 *
	 * @param description - Annotation description
	 *
	 */
	void addAnnotation(String description);

	/**
	 * Puts a set of attributes to the {@code Span}.
	 *
	 * @param attributesSupplier the supplier of attributes that will be added and associated with the {@code Span}.
	 */
	void putAttributes(Supplier<Map<String, AttributeValue>> attributesSupplier);

	/**
	 * Sets an attribute to the {@code Span}. If the {@code Span} previously contained a mapping for
	 * the key, the old value is replaced by the specified value.
	 *
	 * @param key the key for this attribute.
	 * @param value the value for this attribute.
	 */
	void putAttribute(String key, AttributeValue value);

	/**
	 * Sets the {@link Status} to the {@code Span}.
	 *
	 * <p>If used, this will override the default {@code Span} status. Default is {@link Status#OK}.
	 *
	 * <p>Only the value of the last call will be recorded, and implementations are free to ignore
	 * previous calls.
	 *
	 * @param status the {@link Status} to set.
	 */
	void setStatus(Status status);

	/**
	 * Shutdown the Trace Exporter.
	 * 
	 */
	void shutdown();
	
	/**
	 * 
	 * 
	 * @param spanName 
	 * @return Scope - object of {@link Scope}
	 * 
	 */
	default Scope startScopedSpan(String spanName) {
		return Tracing.getTracer().spanBuilder(spanName).startScopedSpan();
	}

	/**
	 * 
	 * 
	 * @param spanName 
	 * @param spanKind
	 * @return Scope - object of {@link Scope}
	 * 
	 */
	default Scope startScopedSpan(String spanName, @Nullable Kind spanKind) {
		return Tracing.getTracer().spanBuilder(spanName).setSpanKind(spanKind).startScopedSpan();
	}
	
	/**
	 * 
	 * 
	 * @param spanName 
	 * @param parent - parent span object
	 * @return Scope - object of {@link Scope}
	 * 
	 */
	default Scope startScopedSpanWithExplicitParent(String spanName, @Nullable Span parent) {
		return Tracing.getTracer().spanBuilderWithExplicitParent(spanName, parent).startScopedSpan();
	}
	
	/**
	 * 
	 * 
	 * @param spanName 
	 * @param spanCtx - Span context
	 * 
	 * @return Scope - object of {@link Scope}
	 * 
	 */		
	default Scope startScopedSpanWithRemoteParent(String spanName, @Nullable SpanContext spanCtx) {
		return Tracing.getTracer().spanBuilderWithRemoteParent(spanName, spanCtx).startScopedSpan();
	}
	
	/**
	 * Returns a {@link Runnable} that runs the given task with the given Span in the current context. 
	 * 
	 * @param span the {@code Span} to be set as current.
	 * @param runnable the {@code Runnable} to withSpan in the {@code Span}.
	 * 
	 * @return the Runnable.
	 */
	default Runnable withSpan(Span span, Runnable runnable) {
		return Tracing.getTracer().withSpan(span, runnable);
	}
	
	default Span getCurrentSpan() {
		if(isTracingEnable()) {
			return Tracing.getTracer().getCurrentSpan();
		} else {
			return BlankSpan.INSTANCE;
		}
	}
	
	default boolean isTracingEnable() {
		return false;
	}

	/**
	 * @return id of the underlying trace for the current span
	 */
	default String getCurrentTraceId() {
		return getCurrentSpan().getContext().getTraceId().toLowerBase16();
	}

	/**
	 * @return id of the current span
	 */
	default String getCurrentSpanId() {
		return getCurrentSpan().getContext().getSpanId().toLowerBase16();
	}

	/**
	 * @return {@code true} if the underlying trace for the current span is sampled, {@code false} otherwise.
	 */
	default boolean isCurrentTraceSampled() {
		return getCurrentSpan().getContext().getTraceOptions().isSampled();
	}

	default void addMessageEvent(MessageEvent messageEvent) {
		getCurrentSpan().addMessageEvent(messageEvent);
	}

	/**
	 * Propagates an {@link SpanContext} instance to the given servlet response.
	 * If the provided context is {@code null}, the context of the currently active span is
	 * used instead. If there's no current context available, no information is propagated.
	 * @param contextToInject
	 * @param servletResponse
	 */
	void propagateSpanContext(SpanContext contextToInject, ServletResponse servletResponse);

	/**
	 * This method return id of parent span and null if parent span does not exist
	 *
	 * @return id of parent span
	 */
	default String getParentSpanId() {
		String result = null;
		Span span = getCurrentSpan();
		if(span instanceof RecordEventsSpanImpl) {
			SpanData spanData = ((RecordEventsSpanImpl)span).toSpanData();
			SpanId spanId = spanData.getParentSpanId();
			if (spanId != null) {
				result = spanId.toLowerBase16();
			}
		}
		return result;
	}
}
