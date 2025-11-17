package com.kobil.ssms.kernel.logic.logic.tracing.exporter;

import java.util.HashMap;
import java.util.Optional;

/**
 * Types of Trace Exporter supported by SSMS.
 *  
 * @author Tarana Desai
 *
 */
public enum TraceExporterType {

	NONE("None", null), 
	JAEGER("Jaeger", new SsmsJaegerTraceExporter()), 
	ZIPKIN("Zipkin", new SsmsZipkinTraceExporter()), 
	OPENCENSUS_SERVICE("OpenCensus Service", new SsmsOCAgentTraceExporter());

	private String displayName;
	
	private TraceExporter traceExporter;

	private static final HashMap<String, TraceExporterType> EXPORTERS;

	static {
		HashMap<String, TraceExporterType> elements = new HashMap<>();
		for (TraceExporterType exporter : TraceExporterType.values()) {
			if (elements.putIfAbsent(exporter.getDisplayName(), exporter) != null) {
				throw new IllegalStateException(
						"TraceExporter '" + exporter.getDisplayName() + "' has already been defined.");
			}
		}

		EXPORTERS = elements;
	}

	private TraceExporterType(String displayName, TraceExporter traceExporter) {
		this.displayName = displayName;
		this.traceExporter = traceExporter;
	}

	public static TraceExporterType fromName(String displayName) {
		return EXPORTERS.get(displayName);
	}

	public String getDisplayName() {
		return this.displayName;
	}
	
	public Optional<TraceExporter> getTraceExporter() {
		return Optional.ofNullable(this.traceExporter);
	}
}