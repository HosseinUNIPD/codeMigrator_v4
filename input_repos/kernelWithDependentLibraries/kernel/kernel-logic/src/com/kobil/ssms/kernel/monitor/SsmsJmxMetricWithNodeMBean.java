package com.kobil.ssms.kernel.monitor;

public abstract class SsmsJmxMetricWithNodeMBean extends SsmsJmxMetricMBean {

	protected String sampledNode;

	public SsmsJmxMetricWithNodeMBean() {
		
	}

	public SsmsJmxMetricWithNodeMBean(String sampledNode) {
		this.sampledNode = sampledNode;
	}

	@Override
	public String getSampledNode() {
		return sampledNode;
	}

}
