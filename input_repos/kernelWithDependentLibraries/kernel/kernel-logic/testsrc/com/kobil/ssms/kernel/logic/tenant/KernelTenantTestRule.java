package com.kobil.ssms.kernel.logic.tenant;

import org.junit.rules.TestWatcher;
import org.junit.runner.Description;




/*
* please keep in mind that execution order;
* starting
* setup
* tearDown
* finished
*/

public class KernelTenantTestRule extends TestWatcher {

	@Override
	public void starting(Description description) { }


	@Override
	protected void finished(Description description) { }
}
