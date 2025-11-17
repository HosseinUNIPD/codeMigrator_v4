package com.kobil.ssms.kernel.monitor;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.mchange.v2.c3p0.C3P0Registry;
import com.mchange.v2.c3p0.PooledDataSource;

/**
 * 
 * @author Alexandr Tabakov	
 *
 */
@ApplicationScoped
public class KernelModuleMonitor extends ModuleMonitor implements KernelModuleMonitorMBean {
	
	private static final Logger logger = Logger.getLogger(KernelModuleMonitor.class);
	
	@Inject
	SsmsTasksManager ssmsTasksManager;
	
	private final String startDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(new Date());
	private LocalDateTime lastPooledDataSourcesRetrievalTime = LocalDateTime.MIN;
	private PooledDataSource lastRetrievedPooledDataSource;
	
	private final int DB_STATISTICS_REFRESH_TIMEOUT_SECONDS = 60;
	
	@Override
	public String getDeployedVersion() {
		return findModulePropByName(ModuleControlMetrics.DEPLOYED_VERSION);
	}

	@Override
	public String getScmVersion() {
		return findModulePropByName(ModuleControlMetrics.SCM_VERSION);	
	}

	@Override
	public String getBuiltOn() {
		return findModulePropByName(ModuleControlMetrics.BUILT_ON);
	}
	
	@Override
	public String getSSMSVersion() {
		return findModulePropByName(ModuleControlMetrics.SSMS_VERSION);
	}

	@Override
	public String getNodeStartedOn() {
		return startDate;
	}

	@Override
	public String getSystemDefaultLanguage() {
		return Locale.getDefault().getLanguage();
	}

	@Override
	public String getSystemDefaultCharset() {
		return Charset.defaultCharset().name();
	}

	@Override
	public String getSystemTime() {
		return new Date().toString();
	}

	@Override
	public String getDBLastConnectionTestFailure() throws SQLException {
		PooledDataSource pds = getPooledDataSources();
		return (pds == null || pds.getLastConnectionTestFailureDefaultUser() == null) ? null
				: pds.getLastConnectionTestFailureDefaultUser().getMessage();
	}

	@Override
	public String getInstallPath() {
		return SettingsProducer.getSsmsInstall().getAbsolutePath();
	}

	@Override
	public String getConfigurationPath() {
		return SettingsProducer.getSsmsHome().getAbsolutePath();
	}

	@Override
	public int getTaskPoolPoolSize() {
		return ssmsTasksManager.getPoolSize();
	}

	@Override
	public int getTaskPoolPoolSizeOneShotTask() {
		return ssmsTasksManager.getPoolSizeOneShotTask();
	}

	@Override
	public int getTaskPoolLargestPoolSize() {
		return ssmsTasksManager.getLargestPoolSize();
	}

	@Override
	public int getTaskPoolLargestPoolSizeOneShotTask() {
		return ssmsTasksManager.getLargestPoolSizeOneShotTask();
	}

	@Override
	public String getSystemProperties() {
		return getSysProps();
	}

	@Override
	public int getAvailableProcessors() {
		return Runtime.getRuntime().availableProcessors();
	}

	// https://stackoverflow.com/questions/3571203/what-are-runtime-getruntime-totalmemory-and-freememory
	// Runtime.getRuntime().maxMemory(): Total designated memory, this will equal the configured -Xmx value
	// Runtime.getRuntime().freeMemory(): Current allocated free memory, is the current allocated space ready for new objects. Caution this is not the total free available memory
	// Runtime.getRuntime().totalMemory(): the total allocated space reserved for the java process 
	// usedMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()
	// Total free memory, has to be calculated:/ freeMemory = Runtime.getRuntime().maxMemory() - usedMemory
	
	@Override
	public long getMaxMemory() {
		return Runtime.getRuntime().maxMemory();
	}

	@Override
	public long getTotalMemory() {
		return Runtime.getRuntime().totalMemory();
	}

	@Override
	public long getFreeMemory() {
		return Runtime.getRuntime().freeMemory();
	}

	@Override
	public long getTotalFreeMemory() {
		return Runtime.getRuntime().maxMemory() - Runtime.getRuntime().totalMemory() + Runtime.getRuntime().freeMemory();
	}

	@Override
	public int getActiveThreads() {
		return Thread.activeCount();
	}
	
	@Override
	public String getDBPoolName() {
		return getPooledDataSources() == null ? null : getPooledDataSources().getDataSourceName();
	}
	
	@Override
	public int getDBThreadPoolSize() throws SQLException {
		return getPooledDataSources() == null ? null : getPooledDataSources().getThreadPoolSize();
	}

	@Override
	public int getDBNumBusyConnections() throws SQLException {
		return getPooledDataSources() == null ? null : getPooledDataSources().getNumBusyConnectionsAllUsers();
	}

	@Override
	public int getDBNumIdleConnections() throws SQLException {
		return getPooledDataSources() == null ? null : getPooledDataSources().getNumIdleConnectionsAllUsers();
	}

	@Override
	public int getDBNumConnections() throws SQLException {
		return getPooledDataSources() == null ? null : getPooledDataSources().getNumConnectionsAllUsers();
	}

	@Override
	public int getDBNumUserPools() throws SQLException {
		return getPooledDataSources() == null ? null : getPooledDataSources().getNumUserPools();
	}

	@Override
	public int getDBThreadPoolNumActiveThreads() throws SQLException {		
		return getPooledDataSources() == null ? null : getPooledDataSources().getThreadPoolNumActiveThreads();
	}

	@Override
	public int getTaskPoolActive() {
		return ssmsTasksManager.getActiveCount();
	}

	@Override
	public int getTaskPoolActiveOneShotTask() {
		return ssmsTasksManager.getActiveCountOneShotTask();
	}

	@Override
	public long getTaskPoolCompletedTask() {
		return ssmsTasksManager.getCompletedTaskCount();
	}

	@Override
	public long getTaskPoolCompletedTaskOneShotTask() {
		return ssmsTasksManager.getCompletedTaskCountOneShotTask();
	}

	@Override
	public long getTaskPoolTask() {
		return ssmsTasksManager.getTaskCount();
	}

	@Override
	public long getTaskPoolTaskOneShotTask() {
		return ssmsTasksManager.getTaskCountOneShotTask();
	}
	
	@Override
	public String getName() {
		return "KernelModuleControlMonitor";
	}

	@Override
	public String getPostfix() {
		return "kernel.monitoring";
	}

	@Override
	public String getType() {
		return SettingsProducer.getNodeType().name();
	}

	@Override
	public String getSampledNode() {
		return null;
	}

	private String getSysProps() {
		try (StringWriter writer = new StringWriter()) {
			System.getProperties().list(new PrintWriter(writer));
			return writer.getBuffer().toString();
		} catch (IOException e) {
			logger.warn("Exception during reading system properties", e);
		}
		return null;
	}
	
	private PooledDataSource getPooledDataSources() {
		if (ChronoUnit.SECONDS.between(lastPooledDataSourcesRetrievalTime, LocalDateTime.now()) > DB_STATISTICS_REFRESH_TIMEOUT_SECONDS) {
			Set<PooledDataSource> pooledDataSources = C3P0Registry.getPooledDataSources();
			lastRetrievedPooledDataSource = pooledDataSources.iterator().hasNext() ? pooledDataSources.iterator().next() : null;
			lastPooledDataSourcesRetrievalTime = LocalDateTime.now();
		} 
		return lastRetrievedPooledDataSource;			
	}
}
