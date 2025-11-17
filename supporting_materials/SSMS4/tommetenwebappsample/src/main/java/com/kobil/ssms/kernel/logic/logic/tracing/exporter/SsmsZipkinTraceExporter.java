package com.kobil.ssms.kernel.logic.logic.tracing.exporter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.opencensus.exporter.trace.zipkin.ZipkinExporterConfiguration;
import io.opencensus.exporter.trace.zipkin.ZipkinTraceExporter;

/**
 * 
 * @author Tarana Desai
 *
 */
public class SsmsZipkinTraceExporter implements TraceExporter {

	private static final Logger logger = LogManager.getLogger(SsmsJaegerTraceExporter.class);

	@Override
	public void createAndRegister(String exporterUrl, String serviceName) {
		ZipkinExporterConfiguration zipkinConfig = ZipkinExporterConfiguration.builder().setV2Url(exporterUrl)
				.setServiceName(serviceName).build();
		ZipkinTraceExporter.createAndRegister(zipkinConfig);
	}

	@Override
	public void unregister() {
		try {
			ZipkinTraceExporter.unregister();
		} catch (IllegalStateException e) {
			logger.warn(e.getMessage());
		}
	}
}
