package com.kobil.ssms.kernel.logic.jgroups.server;

import com.kobil.ssms.kernel.logic.jmx.DescriptionJmx;

public interface RpcSamplerMBean {
	
	@DescriptionJmx("Allows the user to enable or disable rpc calls monitoring.")
	boolean isEnabled();
	void setEnabled(boolean value);
	
	@DescriptionJmx("Resets monitoring counters to zero.")
	void reset();

	@DescriptionJmx("Number of all rpc calls")
	long getTotalCount();
}
