package com.kobil.ssms.kernel.logic.monitor;

import java.lang.management.ManagementFactory;
import jakarta.enterprise.context.ApplicationScoped;
import javax.management.MBeanServer;
import javax.management.ObjectName;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.jmx.AnnotatedStandardMXBean;

@ApplicationScoped
public class SsmsMonitorManager {
	
	private static final Logger logger = LogManager.getLogger(SsmsMonitorManager.class);
	
	public <T> boolean registerNewJmxMetric(SsmsJmxMetricMBean jmxMBean, Class<T> clazz) {
		try {
			MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
			ObjectName mBeanName = jmxMBean.getMBeanName();
			AnnotatedStandardMXBean annotatedStandardMXBean = new AnnotatedStandardMXBean(clazz.cast(jmxMBean), clazz);
			mBeanServer.registerMBean(annotatedStandardMXBean, mBeanName);
		} catch (Exception e) {
			logger.warn("Failed to register MBean for " + jmxMBean.getName() + "+ : ", e);
			return false;
		}
		return true;
	}
	
	public void unregisterJmxMetric(ObjectName mBeanName) {
		try {
			MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
			mBeanServer.unregisterMBean(mBeanName);
		} catch (Exception e) {
			logger.warn("Failed to unregister MBean for " + mBeanName.toString() + "+ : ", e);
		}
	}	
	
}
