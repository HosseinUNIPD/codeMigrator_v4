package com.kobil.ssms.kernel.logic.monitor;

import javax.management.MalformedObjectNameException;
import javax.management.ObjectName;

import org.apache.commons.lang.StringUtils;

public abstract class SsmsJmxMetricMBean {
	
	public static final String DEF_PREFIX = "com.kobil.ssms.";
	
	public abstract String getName();
	public abstract String getPostfix();
	public abstract String getType();
	public abstract String getSampledNode();

	public ObjectName getMBeanName() throws MalformedObjectNameException {
		return new ObjectName(DEF_PREFIX + getPostfix() + ":type=" + getType()
				+ (StringUtils.isNotBlank(getSampledNode()) ? ",sampledNode=" + getSampledNode() : StringUtils.EMPTY)
				+ ",name=" + getName());
	}
}
