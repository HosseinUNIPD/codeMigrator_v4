package com.kobil.ssms.kernel.logic.logic.task;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

public interface ThreadPoolExecutorMXBean {

	@DescriptionJmx("The approximate total number of tasks that have completed execution.")
	long getCompletedTaskCount();

	@DescriptionJmx("The approximate total number of tasks that have ever been scheduled for execution.")
	long getTaskCount();

	@DescriptionJmx("The current number of threads in the pool.")
	int getPoolSize();

	@DescriptionJmx("The approximate number of threads that are actively executing tasks.")
	int getActiveCount();
	
	@DescriptionJmx("The largest number of threads that have ever simultaneously been in the pool.")
	int getLargestPoolSize();
	
	@DescriptionJmx("Core number of threads.")
	int getCorePoolSize();

	@DescriptionJmx("The maximum allowed number of threads.")
	int getMaximumPoolSize();

	@DescriptionJmx("Current size of the task queue used by this executor.")
	int getQueueSize();
}
