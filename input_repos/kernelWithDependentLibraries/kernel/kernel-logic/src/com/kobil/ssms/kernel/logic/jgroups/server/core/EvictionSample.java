package com.kobil.ssms.kernel.logic.jgroups.server.core;

import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import com.kobil.ssms.kernel.monitor.SsmsJmxMetricWithNodeMBean;

/**
 * Holds an eviction sample for one dedicated entity.
 * 
 * Provides update count since creation / last reset as well as frequency (increments per second)
 * 
 * @author Marcus Lippert
 */
public class EvictionSample extends SsmsJmxMetricWithNodeMBean implements CacheEvictionMBean {
	private final AtomicLong counter = new AtomicLong();
	private Date creation = new Date();
	private String entityName;
	private AtomicBoolean enabled;

	EvictionSample(String entityName, String sampledNode, boolean enabled) {
		super(sampledNode);
		this.entityName = entityName;
		this.enabled = new AtomicBoolean(enabled);
	}
	
	void increment() {
		counter.incrementAndGet();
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
		this.counter.set(0);
		this.creation = new Date();
	}
	
	@Override
	public String getEntityName() {
		return entityName;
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
		return entityName;
	}

	@Override
	public String getPostfix() {
		return "evictionStatistics";
	}

	@Override
	public String getType() {
		return "Entity";
	}

}
