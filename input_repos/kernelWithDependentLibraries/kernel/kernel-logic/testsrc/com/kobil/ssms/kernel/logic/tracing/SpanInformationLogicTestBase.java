package com.kobil.ssms.kernel.logic.tracing;

import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;

import io.opencensus.trace.AttributeValue;

public abstract class SpanInformationLogicTestBase {
	protected static final String VALUE_NOT_FOUND = "Added was not found under expected key.";
	protected static final String WRONG_VALUE_FOUND = "Stored value is of wrong type or was semantically changed.";

	@Mock
	protected TraceManager traceManager;

	@Captor
	protected ArgumentCaptor<AttributeValue> attrVal;

	protected boolean letMeFail(Object o) {
		return false;
	}
}
