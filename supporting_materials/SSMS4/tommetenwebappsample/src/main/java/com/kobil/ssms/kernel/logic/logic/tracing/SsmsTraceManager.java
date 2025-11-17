package com.kobil.ssms.kernel.logic.logic.tracing;

import com.google.common.annotations.VisibleForTesting;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tracing.exporter.TraceExporter;
import com.kobil.ssms.kernel.logic.logic.tracing.exporter.TraceExporterType;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import io.opencensus.implcore.trace.RecordEventsSpanImpl;
import io.opencensus.trace.*;
import io.opencensus.trace.config.TraceConfig;
import io.opencensus.trace.config.TraceParams;
import io.opencensus.trace.export.SpanData;
import io.opencensus.trace.propagation.TextFormat;
import io.opencensus.trace.propagation.TextFormat.Setter;
import io.opencensus.trace.samplers.Samplers;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class SsmsTraceManager implements TraceManager {

	private static final Logger logger = LogManager.getLogger(SsmsTraceManager.class);

	private Tracer tracer; // instantiated during PostConstruct of this instance
	
	private boolean isTracingEnable;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	SpanInformationLogicKernel spanInfoLogic;

	private static final String SEPARATOR = "~";

	private static final String APPLICATION_NAME = "SSMS";
	
	private static final String  TENANT_PREFIX = "ssms.tenantId";
	
	private String traceSettingsStr;

	private TraceExporter curTraceExporter;

	private final Setter<ServletResponse> servletRespPropagator = new TextFormat.Setter<ServletResponse>() {
		@Override
		public void put(ServletResponse carrier, String key, String value) {
			((HttpServletResponse) carrier).addHeader(key, value);
		}
	};

	@PostConstruct
	public void init() {
		try {
			configureTracer();
		} catch (RuntimeException e) {
			logger.warn("Could not initilize SSMS-Trace.", e);
		}
	}

	private void configureTracer() {
		synchronized (SsmsTraceManager.class) {
			try {
				if (configureTraceExporter()) {
					configureTraceSampler();
	
					logger.info(String.format("Initialized SSMS-Trace with exporter[%s], sampler[%s] and Url[%s]",
							kernelSettings.getTraceExporter(), kernelSettings.getTraceSampler(),
							kernelSettings.getTraceExporterUrl()));
					
					this.isTracingEnable = true;
				} else {
					this.isTracingEnable = false;
				}
	
				this.traceSettingsStr = getTraceSettingsStr();
			} catch (RuntimeException e) {
				this.isTracingEnable = false;
				throw e;
			} finally {
				this.tracer = Tracing.getTracer();
			}
		}	
	}

	/**
	 * Listens for changes in KERNEL settings, when SSMS is running.
	 * 
	 * @param kernelSettings
	 */
	public void listenKernelSettings(@Observes KernelSettings kernelSettings) {

		if (!getTraceSettingsStr().equals(this.traceSettingsStr)) {
			synchronized (SsmsTraceManager.class) {
				unregisterTracer();
				configureTracer();
			}
		}
	}

	private void unregisterTracer() {
		if (curTraceExporter != null) {
			curTraceExporter.unregister();
		}
	}

	@Override
	public void shutdown() {
		unregisterTracer();
		Tracing.getExportComponent().shutdown();
	}

	private String getTraceSettingsStr() {
		StringBuilder stBuilder = new StringBuilder();

		stBuilder.append(kernelSettings.getTraceExporter()).append(SEPARATOR).append(kernelSettings.getTraceSampler())
				.append(SEPARATOR).append(kernelSettings.getTraceExporterUrl()).append(SEPARATOR)
				.append(kernelSettings.getProbability()).append(SEPARATOR);

		return stBuilder.toString();
	}

	@VisibleForTesting
	boolean configureTraceExporter() {
		TraceExporterType traceExporterType = TraceExporterType.fromName(kernelSettings.getTraceExporter());

		if (traceExporterType == null) {
			throw new IllegalArgumentException("Invalid Trace Exporter.");
		}

		String exporterUrl = kernelSettings.getTraceExporterUrl();

		if (traceExporterType != TraceExporterType.NONE && (exporterUrl == null || exporterUrl.trim().isEmpty())) {
			throw new IllegalArgumentException("Invalid Trace Exporter URL.");
		}

		String serviceName = APPLICATION_NAME + "_" + localConfigProvider.getLocalNodeID() + "_"
				+ SettingsProducer.getNodeType();

		Optional<TraceExporter> traceExporter = traceExporterType.getTraceExporter();

		if (traceExporter.isPresent()) {
			traceExporter.get().createAndRegister(exporterUrl, serviceName);
			this.curTraceExporter = traceExporter.get();
			return true;
		} else {
			this.curTraceExporter = null;
			return false;
		}
	}

	@VisibleForTesting
	void configureTraceSampler() {

		TraceSamplerType traceSampler = TraceSamplerType.fromName(kernelSettings.getTraceSampler());

		if (traceSampler == null) {
			throw new IllegalArgumentException("Invalid Trace Sampler.");
		}

		double probability = kernelSettings.getProbability();

		Sampler theSampler = null;

		switch (traceSampler) {
		case ALWAYS:
			theSampler = Samplers.alwaysSample();
			break;
		case PROBABILISTIC:
			theSampler = Samplers.probabilitySampler(probability);
			break;
		case NEVER:
			theSampler = Samplers.neverSample();
			break;
		default:
			throw new IllegalArgumentException("Invalid Trace Sampler.");
		}

		TraceConfig traceConfig = Tracing.getTraceConfig();
		TraceParams activeTraceParams = traceConfig.getActiveTraceParams();
		traceConfig.updateActiveTraceParams(activeTraceParams.toBuilder().setSampler(theSampler).build());
	}
	
	@Override
	public boolean isTracingEnable() {
		return isTracingEnable;
	}

	@Override
	public void addAnnotation(Supplier<String> description, Supplier<Map<String, AttributeValue>> attributesSupplier) {
		if (!isTracingEnable()) {
			return;
		}
		
		tracer.getCurrentSpan().addAnnotation(description.get(), attributesSupplier.get());
		putTenantIdIfNotExist();
	}

	@Override
	public void addAnnotation(String description) {
		if (!isTracingEnable()) {
			return;
		}
		
		tracer.getCurrentSpan().addAnnotation(description);
		putTenantIdIfNotExist();
	}

	@Override
	public void putAttributes(Supplier<Map<String, AttributeValue>> attributesSupplier) {
		if (!isTracingEnable()) {
			return;
		}
		
		tracer.getCurrentSpan().putAttributes(attributesSupplier.get());
		putTenantIdIfNotExist();
	}

	@Override
	public void putAttribute(String key, AttributeValue value) {
		if (!isTracingEnable()) {
			return;
		}
		tracer.getCurrentSpan().putAttribute(key, value);
		putTenantIdIfNotExist();
	}

	@Override
	public void setStatus(Status status) {
		if (isTracingEnable()) {
			tracer.getCurrentSpan().setStatus(status);
		}
	}

//	@Override
//	public Tracer getTracer() {
//		return tracer;
//	}

	public void propagateSpanContext(SpanContext contextToInject, ServletResponse servletResponse) {
		if (!isTracingEnable()) {
			return;
		}

		SpanContext ctx = Optional.ofNullable(contextToInject).orElseGet(this::determineCurrentContext);
		if (ctx != null) {
			Tracing.getPropagationComponent().getTraceContextFormat().inject(ctx, servletResponse,
					servletRespPropagator);
		}
	}

	private SpanContext determineCurrentContext() {
		return getCurrentSpan().getContext();
	}
	
	private void putTenantIdIfNotExist() {
		TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);

		Span span = tracer.getCurrentSpan();
		if(span instanceof RecordEventsSpanImpl) {
			SpanData spanData = ((RecordEventsSpanImpl)span).toSpanData();
			if(!spanData.getAttributes().getAttributeMap().containsKey(TENANT_PREFIX)) {
				tracer.getCurrentSpan().putAttribute(TENANT_PREFIX,
						AttributeValue.stringAttributeValue(tenantCtx.getTenantId()));
			}
		}
	}
}
