package com.kobil.ssms.kernel.logic.logic.task;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

public interface OneShotExecutorMXBean {

	@DescriptionJmx("The approximate total number of OneShot tasks that have completed execution.")
	long getCompletedTaskCountOneShotTask();

	@DescriptionJmx("The approximate total number of OneShot tasks that have ever been scheduled for execution.")
	long getTaskCountOneShotTask();

	@DescriptionJmx("The current number of threads in the pool of OneShotTask executor.")
	int getPoolSizeOneShotTask();

	@DescriptionJmx("The approximate number of threads that are actively executing OneShot tasks.")
	int getActiveCountOneShotTask();

	@DescriptionJmx("The largest number of threads that have ever simultaneously been in the pool of OneShotTask executor.")
	int getLargestPoolSizeOneShotTask();

	@DescriptionJmx("Core number of threads of OneShotTask executor.")
	int getCorePoolSizeOneShotTask();

	@DescriptionJmx("The maximum allowed number of threads of OneShotTask executor.")
	int getMaximumPoolSizeOneShotTask();

	@DescriptionJmx("Current size of the task queue used by OneShotTask executor.")
	int getQueueSizeOneShotTask();
}
