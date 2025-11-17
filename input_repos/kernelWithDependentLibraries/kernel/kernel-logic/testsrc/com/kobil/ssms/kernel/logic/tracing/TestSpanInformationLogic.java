package com.kobil.ssms.kernel.logic.tracing;

import java.util.HashMap;
import java.util.Map;

import io.opencensus.trace.AttributeValue;

public class TestSpanInformationLogic extends SpanInformationLogic {

	private final Map<String, AttributeValue> spanAttributes = new HashMap<>();

	public Map<String, AttributeValue> getSpanEntries() {
		return spanAttributes;
	}
}
