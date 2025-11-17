package com.kobil.ssms.kernel.logic.logic.tracing;

import jakarta.inject.Inject;

/**
* This class serves as a common platform for other module specific implementations
* to do operations with spans, e.g. adding information.
* 
* @implNote
* Publicly exposed methods should <b>not</b> throw checked exceptions as this would
* heavily pollute other code segments.
* <p>
* Further, as a general rule, we only trace what we is available, i.e. if given input
* equals to {@code null}, we simply move on without adding anything.
* 
* @author Marian Hornschuch
*/
public abstract class SpanInformationLogic {

	@Inject
	protected TraceManager traceManager;
}
