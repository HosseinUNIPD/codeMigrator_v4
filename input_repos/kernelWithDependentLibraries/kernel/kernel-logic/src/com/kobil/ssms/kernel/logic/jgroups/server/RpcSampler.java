package com.kobil.ssms.kernel.logic.jgroups.server;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.monitor.SsmsJmxMetricWithNodeMBean;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;

/**
 * Maintains individual samples per entity that is called for being evicted.
 * 
 * Implements {@link RpcSamplerMBean} and registers itself to MBeanServer.
 * It provides additional functions on the set of sampled entities.
 * 
 * @author Marcus Lippert
 */
public class RpcSampler extends SsmsJmxMetricWithNodeMBean implements RpcSamplerMBean {

	private final ConcurrentHashMap<String, RpcSample> rpcStats = new ConcurrentHashMap<>(50);
	private final AtomicBoolean enabled = new AtomicBoolean(false);
	
	RpcSampler(String memberName) {
		super(memberName);
	}

	/**
	 * increases count for given entityName
	 * 
	 * @param methodName
	 *            of RPC method
	 */
	void inc(final String methodName) {
		if (enabled.get()) {
			if (!rpcStats.containsKey(methodName)) {
				synchronized (rpcStats) {
					if (!rpcStats.containsKey(methodName)) {
						registerNewRpc(methodName);
					}
				}
			}
			rpcStats.get(methodName).increment();
		}
	}

	/**
	 * creates sample for a given entity and an adder. It registers MBean to
	 * MBeanServer.
	 * @param methodName 
	 * 
	 * @param methodName
	 *            of entity to be sampled
	 * @param adder
	 *            to hold count
	 * @return created sample.
	 */
	private void registerNewRpc(String methodName) {
		RpcSample sample = new RpcSample(methodName, sampledNode, enabled.get());
		if (CDIUtils.getReference(SsmsMonitorManager.class).registerNewJmxMetric(sample, RpcSampleMBean.class)) {
			rpcStats.put(methodName, sample);	
		}
	}

	@Override
	public boolean isEnabled() {
		return enabled.get();
	}

	@Override
	public long getTotalCount() {

		long result = 0;

		for (RpcSample cur : rpcStats.values()) {
			result += cur.getCounter();
		}

		return result;
	}

	@Override
	public void setEnabled(boolean value) {
		enabled.set(value);
		
		for (RpcSample cur : rpcStats.values()) {
			cur.setEnabled(value);
		}
	}

	@Override
	public void reset() {
		for (RpcSample cur : rpcStats.values()) {
			cur.reset();
		}
	}

	@Override
	public String getName() {
		return "Sampler";
	}

	@Override
	public String getPostfix() {
		return "rpcStatistics";
	}

	@Override
	public String getType() {
		return "Manager";
	}

}
