package com.kobil.ssms.kernel.logic.tracing;

import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.utils.ReflectionUtils;

import io.opencensus.common.Duration;
import io.opencensus.implcore.trace.export.ExportComponentImpl;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.SpanContext;
import io.opencensus.trace.Status;
import io.opencensus.trace.Tracer;
import io.opencensus.trace.Tracing;
import io.opencensus.trace.config.TraceConfig;
import io.opencensus.trace.samplers.Samplers;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class TestTraceManager implements TraceManager {

	private static final Logger logger = LogManager.getLogger(TestTraceManager.class);

	private Tracer tracer;

	public static void tweakExporterDelay() {
		String name = "EXPORTER_SCHEDULE_DELAY";
		Object value = Duration.create(0, 1000 * 1000 * 200);
		ReflectionUtils.setPrivateStaticFinalField(ExportComponentImpl.class, name, value);
	}
	
	
	@PostConstruct
	public void init() {
		// For testing purpose, we'll always sample
		TraceConfig traceConfig = Tracing.getTraceConfig();
		traceConfig.updateActiveTraceParams(
				traceConfig.getActiveTraceParams().toBuilder().setSampler(Samplers.alwaysSample()).build());

		tracer = Tracing.getTracer();

		logger.info("Initialized ssms test trace manager");
	}

	@Override
	public boolean isTracingEnable() {
		return true;
	}

	@Override
	public void addAnnotation(Supplier<String> description, Supplier<Map<String, AttributeValue>> attributesSupplier) {
		tracer.getCurrentSpan().addAnnotation(description.get(), attributesSupplier.get());
	}

	@Override
	public void addAnnotation(String description) {
		tracer.getCurrentSpan().addAnnotation(description);
	}

	@Override
	public void putAttributes(Supplier<Map<String, AttributeValue>> attributes) {
		tracer.getCurrentSpan().putAttributes(attributes.get());
	}

	@Override
	public void putAttribute(String key, AttributeValue value) {
		tracer.getCurrentSpan().putAttribute(key, value);
	}

	@Override
	public void setStatus(Status status) {
		tracer.getCurrentSpan().setStatus(status);
	}

	@Override
	public void shutdown() {

	}

	@Override
	public void propagateSpanContext(SpanContext contextToInject, ServletResponse servletResponse) {
		// nothing
	}
}
