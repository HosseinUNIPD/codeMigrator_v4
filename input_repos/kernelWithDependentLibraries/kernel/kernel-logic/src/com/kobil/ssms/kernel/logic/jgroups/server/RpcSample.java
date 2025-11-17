package com.kobil.ssms.kernel.logic.jgroups.server;

import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.LongAdder;

import com.kobil.ssms.kernel.monitor.SsmsJmxMetricWithNodeMBean;

/**
 * Holds an eviction sample for one dedicated entity.
 * 
 * Provides update count since creation / last reset as well as frequency (increments per second)
 * 
 * @author Marcus Lippert
 */
public class RpcSample extends SsmsJmxMetricWithNodeMBean implements RpcSampleMBean {
	private final LongAdder counter = new LongAdder();
	private Date creation = new Date();
	private String methodName;
	private AtomicBoolean enabled;

	RpcSample(String methodName, String sampledNode, boolean enabled) {
		super(sampledNode);
		this.methodName = methodName;
		this.enabled = new AtomicBoolean(enabled);
	}
	
	void increment() {
		counter.increment();
	}

	@Override
	public long getCounter() {
		return counter.longValue();
	}
	
	@Override
	public double getFrequency() {
		return (counter.doubleValue() / (System.currentTimeMillis() - creation.getTime()) * 1000 );
	}

	@Override
	public void reset() {
		this.counter.reset();
		this.creation = new Date();
	}
	
	@Override
	public String getMethodName() {
		return methodName;
	}
	
	@Override
	public Date getStatisticsSince() {
		return creation;
	}
	
	@Override
	public void setEnabled(boolean enabled) {
		if (!this.enabled.getAndSet(enabled) && enabled) {
			reset();
		}
	}

	@Override
	public boolean isEnabled() {
		return enabled.get();
	}

	@Override
	public String getName() {
		return methodName;
	}

	@Override
	public String getPostfix() {
		return "rpcStatistics";
	}

	@Override
	public String getType() {
		return "rpc";
	}

}
