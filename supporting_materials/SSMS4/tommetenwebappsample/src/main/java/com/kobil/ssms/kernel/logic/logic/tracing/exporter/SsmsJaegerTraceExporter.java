package com.kobil.ssms.kernel.logic.logic.tracing.exporter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.opencensus.exporter.trace.jaeger.JaegerExporterConfiguration;
import io.opencensus.exporter.trace.jaeger.JaegerTraceExporter;

/**
 * 
 * @author Tarana Desai
 *
 */
public class SsmsJaegerTraceExporter implements TraceExporter {
	
	private static final Logger logger = LogManager.getLogger(SsmsJaegerTraceExporter.class);
	
	@Override
	public void createAndRegister(String exporterUrl, String serviceName) {
		JaegerExporterConfiguration jaegerExporterConfiguration = JaegerExporterConfiguration.builder()
				.setThriftEndpoint(exporterUrl).setServiceName(serviceName).build();
		JaegerTraceExporter.createAndRegister(jaegerExporterConfiguration);
	}

	@Override
	public void unregister() {
		try {
			JaegerTraceExporter.unregister();
		} catch (IllegalStateException e) {
			logger.warn(e.getMessage());
		}
	}
}
