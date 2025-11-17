package com.kobil.ssms.kernel.logic.jgroups.server.core;

import com.kobil.ssms.kernel.logic.jmx.DescriptionJmx;

public interface EvictionSamplerMBean {
	
	@DescriptionJmx("Allows the user to enable or disable eviction monitoring.")
	boolean isEnabled();
	void setEnabled(boolean value);
	
	@DescriptionJmx("Resets monitoring counters to zero.")
	void reset();

	@DescriptionJmx("Number of all cache eviction operations")
	long getTotalCount();
}
