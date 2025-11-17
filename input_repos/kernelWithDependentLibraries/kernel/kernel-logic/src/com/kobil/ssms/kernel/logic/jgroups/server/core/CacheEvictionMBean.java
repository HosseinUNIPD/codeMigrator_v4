package com.kobil.ssms.kernel.logic.jgroups.server.core;

import java.util.Date;

import javax.management.MXBean;

import com.kobil.ssms.kernel.logic.jmx.DescriptionJmx;

/**
 * Describes eviction usage for a given entity. 
 * 
 * @author Marcus Lippert
 *
 */
@MXBean
public interface CacheEvictionMBean {

	/**
	 * eviction count
	 * 
	 * @return count
	 */
	@DescriptionJmx("Number of cache evictions for this entity")
	public long getCounter();

	/**
	 * resets counter to zero
	 */
	@DescriptionJmx("Resets the jmx bean statistics fields")
	void reset();

	/**
	 * frequency count / time span in seconds
	 * @return frequency
	 */
	@DescriptionJmx("Frequency (avg number of eviction operations per second)")
	double getFrequency();

	/**
	 * @return name of the entity
	 */
	@DescriptionJmx("Name of the entity")
	String getEntityName();

	/**
	 * 
	 * @return when statistics were started
	 */
	@DescriptionJmx("Date since this statistics is being gathered")
	Date getStatisticsSince();

	/**
	 * @param enabled toggles statistic. When re-enabled, stats are reset
	 */
	void setEnabled(boolean enabled);

	/**
	 * @return statistics enabled?
	 */
	@DescriptionJmx("Allows the user to enable or disable monitoring for this jmx mbean")
	boolean isEnabled();
}
