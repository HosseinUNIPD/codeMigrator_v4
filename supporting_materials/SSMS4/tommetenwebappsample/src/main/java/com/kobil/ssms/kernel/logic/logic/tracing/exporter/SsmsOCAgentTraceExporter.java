package com.kobil.ssms.kernel.logic.logic.tracing.exporter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.opencensus.exporter.trace.ocagent.OcAgentTraceExporter;
import io.opencensus.exporter.trace.ocagent.OcAgentTraceExporterConfiguration;

/**
 * 
 * @author Tarana Desai
 *
 */
public class SsmsOCAgentTraceExporter  implements TraceExporter {
	
	private static final Logger logger = LogManager.getLogger(SsmsOCAgentTraceExporter.class);
	
	@Override
	public void createAndRegister(String exporterUrl, String serviceName) {
		
//		try {
//			SslContext ctx = GrpcSslContexts.forClient()
//					.build();
			
			OcAgentTraceExporterConfiguration ocAgentConfig = OcAgentTraceExporterConfiguration.builder()
					.setEndPoint(exporterUrl).setServiceName(serviceName).setUseInsecure(true)
//					.setSslContext(ctx)
					.setEnableConfig(false).build();
			
			OcAgentTraceExporter.createAndRegister(ocAgentConfig);
//		} catch (SSLException e) {
//			logger.error("Could not register OC-Agent Exporter", e);
//		}
	}
		

	@Override
	public void unregister() {
		OcAgentTraceExporter.unregister();
	}
}

