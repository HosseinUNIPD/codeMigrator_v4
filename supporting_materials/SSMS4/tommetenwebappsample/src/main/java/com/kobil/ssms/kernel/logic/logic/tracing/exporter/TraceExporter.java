package com.kobil.ssms.kernel.logic.logic.tracing.exporter;

/**
 * All type of Trace Exporter supported by SSMS must extends this class and
 * provide the implementation for its methods.
 * 
 * @author Tarana Desai
 *
 */
public interface TraceExporter {
	
	void createAndRegister(String exporterUrl, String serviceName);
	
	void unregister();
}
