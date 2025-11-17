package com.kobil.ssms.kernel.logic.syncservice.client;

import io.opencensus.trace.MessageEvent;
import io.opencensus.trace.Span;
import io.opencensus.trace.Tracing;
import io.opencensus.trace.propagation.TextFormat;

import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.ext.Provider;
import java.util.concurrent.atomic.AtomicLong;

@Provider
public class OcRequestFilter implements ClientRequestFilter {

	private static final AtomicLong messageId = new AtomicLong();
	private static final TextFormat.Setter<ClientRequestContext> setter;

	static {
		setter = new TextFormat.Setter<ClientRequestContext>() {
			public void put(ClientRequestContext request, String key, String value) {
				request.getHeaders().add(key, value);
			}
		};
	}

	@Override
	public void filter(ClientRequestContext requestContext) {
		Span currentSpan = Tracing.getTracer().getCurrentSpan();
		long messageSize = requestContext.getEntity() == null ? 0 : ((String)requestContext.getEntity()).getBytes().length;
		Tracing.getTracer().getCurrentSpan().addMessageEvent(MessageEvent.builder(MessageEvent.Type.SENT, messageId.incrementAndGet())
				.setUncompressedMessageSize(messageSize).build());
		Tracing.getPropagationComponent().getTraceContextFormat().inject(currentSpan.getContext(), requestContext,
				setter);
	}
}
