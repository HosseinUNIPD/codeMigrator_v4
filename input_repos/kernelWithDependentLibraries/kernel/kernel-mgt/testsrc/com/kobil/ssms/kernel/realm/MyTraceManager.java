package com.kobil.ssms.kernel.realm;

import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.tracing.TraceManager;

import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.SpanContext;
import io.opencensus.trace.Status;

/**
 * 
 * @author Joiachim Frank
 *
 */
@ApplicationScoped
public class MyTraceManager implements TraceManager {

	private static final Logger logger = LogManager.getLogger(MyTraceManager.class);

	@PostConstruct
	public void init() {
		logger.info("Initialized ssms test trace manager");
	}

	@Override
	public boolean isTracingEnable() {
		return false;
	}

	@Override
	public void addAnnotation(Supplier<String> description, Supplier<Map<String, AttributeValue>> attributesSupplier) {
	}

	@Override
	public void addAnnotation(String description) {
	}

	@Override
	public void putAttributes(Supplier<Map<String, AttributeValue>> attributes) {
	}

	@Override
	public void putAttribute(String key, AttributeValue value) {
	}

	@Override
	public void setStatus(Status status) {
	}

	@Override
	public void shutdown() {
	}

	@Override
	public void propagateSpanContext(SpanContext contextToInject, ServletResponse servletResponse) {
	}
}
