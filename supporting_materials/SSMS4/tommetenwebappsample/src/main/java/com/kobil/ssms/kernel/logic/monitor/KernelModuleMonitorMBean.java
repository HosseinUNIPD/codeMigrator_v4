package com.kobil.ssms.kernel.logic.monitor;

import java.sql.SQLException;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

public interface KernelModuleMonitorMBean extends BasicModuleMonitorMBean {
	@DescriptionJmx("Version of SSMS")
	public String getSSMSVersion();
	@DescriptionJmx("Timestamp of the node's start datetime")
	public String getNodeStartedOn();
	@DescriptionJmx("Language of the default locale for this instance of the Java Virtual Machine")
	public String getSystemDefaultLanguage();
	@DescriptionJmx("System default charset")
	public String getSystemDefaultCharset();
	@DescriptionJmx("System's current time")
	public String getSystemTime();
	@DescriptionJmx("Database last connection test failure")
	public String getDBLastConnectionTestFailure() throws Exception;
	@DescriptionJmx("SSMS Installation path")
	public String getInstallPath();
	@DescriptionJmx("SSMS configuration path (ssms home)")
	public String getConfigurationPath();
	@DescriptionJmx("The current number of background threads.")
	public int getTaskPoolPoolSize();
	@DescriptionJmx("The current number of background threads of OneShotTask executor.")
	public int getTaskPoolPoolSizeOneShotTask();
	@DescriptionJmx("The largest number of background threads that have ever simultaneously been in the pool.")
	public int getTaskPoolLargestPoolSize();
	@DescriptionJmx("The largest number of background threads that have ever simultaneously been in the pool of OneShotTask executor.")
	public int getTaskPoolLargestPoolSizeOneShotTask();
	@DescriptionJmx("Current system properties")
	public String getSystemProperties();
	@DescriptionJmx("DB current thread pool size")
	public int getDBThreadPoolSize() throws Exception;
	@DescriptionJmx("The number of processors available to the Java virtual machine.")
	public int getAvailableProcessors();
	@DescriptionJmx("DB datasource name")
	public String getDBPoolName();
	@DescriptionJmx("The maximum amount of memory that the virtual machine will attempt to use, measured in bytes")
	public long getMaxMemory();
	@DescriptionJmx("The total amount of memory currently available for current and future objects, measured in bytes")
	public long getTotalMemory();
	@DescriptionJmx("An approximation to the total amount of memory currently available for future allocated objects, measured in bytes.")
	public long getFreeMemory();
	@DescriptionJmx("The total amount of free memory, measured in bytes.")
	public long getTotalFreeMemory();
	@DescriptionJmx("An estimated number of active threads in the current thread's thread group and its subgroups.")
	public int getActiveThreads();
	@DescriptionJmx("Number of DB busy connections")
	public int getDBNumBusyConnections() throws Exception;
	@DescriptionJmx("Number of DB idle connections")
	public int getDBNumIdleConnections() throws Exception;
	@DescriptionJmx("Number of DB connections")
	public int getDBNumConnections() throws Exception;
	@DescriptionJmx("Number of DB authorized users")
	public int getDBNumUserPools() throws Exception;
	@DescriptionJmx("Number of DB current running threads")
	public int getDBThreadPoolNumActiveThreads() throws Exception;
	@DescriptionJmx("The approximate number of background actively executing threads.")
	public int getTaskPoolActive();
	@DescriptionJmx("The approximate number of background actively executing threads for OneShotTask executor.")
	public int getTaskPoolActiveOneShotTask();
	@DescriptionJmx("The approximate total number of background tasks that have completed execution")
	public long getTaskPoolCompletedTask();
	@DescriptionJmx("The approximate total number of background OneShot tasks that have completed execution")
	public long getTaskPoolCompletedTaskOneShotTask();
	@DescriptionJmx("The approximate total number of tasks that have ever been scheduled for execution")
	public long getTaskPoolTask();
	@DescriptionJmx("The approximate total number of OneShot tasks that have ever been scheduled for execution")
	public long getTaskPoolTaskOneShotTask();
}
