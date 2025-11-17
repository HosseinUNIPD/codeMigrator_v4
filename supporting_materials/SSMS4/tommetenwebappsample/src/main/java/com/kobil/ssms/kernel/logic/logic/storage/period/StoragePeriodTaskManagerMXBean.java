package com.kobil.ssms.kernel.logic.logic.storage.period;

import java.util.Map;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

public interface StoragePeriodTaskManagerMXBean {

	@DescriptionJmx("Statistic over all runs of the storage cleaner since SSMS was started.")
	Map<String, Integer> getCombinedStatistic();

	@DescriptionJmx("Statistic of the last completed run of the storage cleaner.")
	Map<String, StoragePeriodStatistic> getNewestStatistic();

	@DescriptionJmx("State of storage cleaner's current run.")
	String getCurrentState();
}
