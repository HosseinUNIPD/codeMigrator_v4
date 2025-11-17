package com.kobil.ssms.kernel.logic.jgroups.server.core;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.monitor.SsmsJmxMetricWithNodeMBean;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;

/**
 * Maintains individual samples per entity that is called for being evicted.
 * 
 * Implements {@link EvictionSamplerMBean} and registers itself to MBeanServer.
 * It provides additional functions on the set of sampled entities.
 * 
 * @author Marcus Lippert
 */
public class EvictionSampler extends SsmsJmxMetricWithNodeMBean implements EvictionSamplerMBean {

	private final ConcurrentHashMap<String, EvictionSample> evictionStats = new ConcurrentHashMap<>(50);
	private final AtomicBoolean enabled = new AtomicBoolean(false);
	
	public EvictionSampler(String memberName) {
		super(memberName);
	}

	/**
	 * increases count for given entityName
	 * 
	 * @param entityName
	 *            of entity
	 */
	void inc(final String entityName) {
		if (enabled.get()) {
			if (!evictionStats.containsKey(entityName)) {
				synchronized (evictionStats) {
					if (!evictionStats.containsKey(entityName)) {
						registerNewEntity(entityName);
					}
				}
			}
			evictionStats.get(entityName).increment();
		}
	}

	/**
	 * creates sample for a given entity and an adder. It registers MBean to
	 * MBeanServer.
	 * 
	 * @param entityName
	 *            of entity to be sampled
	 * @param adder
	 *            to hold count
	 * @return created sample.
	 */
	private void registerNewEntity(final String entityName) {
		EvictionSample sample = new EvictionSample(entityName, sampledNode, enabled.get());
		if (CDIUtils.getReference(SsmsMonitorManager.class).registerNewJmxMetric(sample, CacheEvictionMBean.class)) {
			evictionStats.put(entityName, sample);	
		}
	}

	@Override
	public boolean isEnabled() {
		return enabled.get();
	}

	@Override
	public long getTotalCount() {

		long result = 0;

		for (EvictionSample cur : evictionStats.values()) {
			result += cur.getCounter();
		}

		return result;
	}

	@Override
	public void setEnabled(boolean value) {
		enabled.set(value);
		
		for (EvictionSample cur : evictionStats.values()) {
			cur.setEnabled(value);
		}
	}

	@Override
	public void reset() {
		for (EvictionSample cur : evictionStats.values()) {
			cur.reset();
		}
	}

	@Override
	public String getName() {
		return "Sampler";
	}

	@Override
	public String getPostfix() {
		return "evictionStatistics";
	}

	@Override
	public String getType() {
		return "Manager";
	}

}
