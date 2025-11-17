package com.kobil.ssms.kernel.logic.monitor;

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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.task.SsmsTasksManager;
// TODO out POC-C3P0 import com.mchange.v2.c3p0.C3P0Registry;
// TODO out POC-C3P0 import com.mchange.v2.c3p0.PooledDataSource;

/**
 * 
 * @author Alexandr Tabakov	
 *
 */
@ApplicationScoped
public class KernelModuleMonitor extends ModuleMonitor implements KernelModuleMonitorMBean {
	
	private static final Logger logger = LogManager.getLogger(KernelModuleMonitor.class);
	
	@Inject
	SsmsTasksManager ssmsTasksManager;
	
	private final String startDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(new Date());
	private LocalDateTime lastPooledDataSourcesRetrievalTime = LocalDateTime.MIN;
// TODO out POC-C3P0	private PooledDataSource lastRetrievedPooledDataSource;
	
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

	/**Note: This method always returns null due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 * @throws SQLException
	 */
	@Override
	public String getDBLastConnectionTestFailure() throws SQLException {
		// TODO out POC-C3P0
//		PooledDataSource pds = getPooledDataSources();
//		return (pds == null || pds.getLastConnectionTestFailureDefaultUser() == null) ? null
//				: pds.getLastConnectionTestFailureDefaultUser().getMessage();
		return null;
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

	/**Note: This method always returns null due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public String getDBPoolName() {
//		return getPooledDataSources() == null ? null : getPooledDataSources().getDataSourceName();
		return null;
	}

	/**Note: This method always returns 0 due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public int getDBThreadPoolSize() throws SQLException {
//		return getPooledDataSources() == null ? null : getPooledDataSources().getThreadPoolSize();
		return 0;
	}

	/**Note: This method always returns 0 due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public int getDBNumBusyConnections() throws SQLException {
//		return getPooledDataSources() == null ? null : getPooledDataSources().getNumBusyConnectionsAllUsers();
		return 0;
	}

	/**Note: This method always returns 0 due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public int getDBNumIdleConnections() throws SQLException {
//		return getPooledDataSources() == null ? null : getPooledDataSources().getNumIdleConnectionsAllUsers();
		return 0;
	}

	/**Note: This method always returns 0 due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public int getDBNumConnections() throws SQLException {
//		return getPooledDataSources() == null ? null : getPooledDataSources().getNumConnectionsAllUsers();
		return 0;
	}

	/**Note: This method always returns 0 due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public int getDBNumUserPools() throws SQLException {
//		return getPooledDataSources() == null ? null : getPooledDataSources().getNumUserPools();
		return 0;
	}

	/**Note: This method always returns 0 due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
	@Override
	public int getDBThreadPoolNumActiveThreads() throws SQLException {		
//		return getPooledDataSources() == null ? null : getPooledDataSources().getThreadPoolNumActiveThreads();
		return 0;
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

	/**This method was commented out due to TODO out POC-C3P0 !!!
	 *
	 * @return
	 */
//	private PooledDataSource getPooledDataSources() {
//		// TODO out POC-C3P0
//		if (ChronoUnit.SECONDS.between(lastPooledDataSourcesRetrievalTime, LocalDateTime.now()) > DB_STATISTICS_REFRESH_TIMEOUT_SECONDS) {
//			Set<PooledDataSource> pooledDataSources = C3P0Registry.getPooledDataSources();
//			lastRetrievedPooledDataSource = pooledDataSources.iterator().hasNext() ? pooledDataSources.iterator().next() : null;
//			lastPooledDataSourcesRetrievalTime = LocalDateTime.now();
//		}
//		return lastRetrievedPooledDataSource;
//	}
}
