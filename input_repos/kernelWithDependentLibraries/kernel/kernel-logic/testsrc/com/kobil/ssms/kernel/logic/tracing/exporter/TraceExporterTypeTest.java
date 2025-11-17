package com.kobil.ssms.kernel.logic.tracing.exporter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class TraceExporterTypeTest {
	
	@Test
	public void testFromNameForJaeger() {
		TraceExporterType type = TraceExporterType.fromName("Jaeger");
		
		assertNotNull(type);
		
		assertEquals(TraceExporterType.JAEGER, type);
	}
	
	@Test
	public void testFromNameForZipkin() {
		TraceExporterType type = TraceExporterType.fromName("Zipkin");
		
		assertNotNull(type);
		
		assertEquals(TraceExporterType.ZIPKIN, type);
	}
	
	@Test
	public void testFromNameForOCAgent() {
		TraceExporterType type = TraceExporterType.fromName("OpenCensus Service");
		
		assertNotNull(type);
		
		assertEquals(TraceExporterType.OPENCENSUS_SERVICE, type);
	}

	@Test
	public void testFromNameForNone() {
		TraceExporterType type = TraceExporterType.fromName("None");
		
		assertNotNull(type);
		
		assertEquals(TraceExporterType.NONE, type);
	}
	


}
