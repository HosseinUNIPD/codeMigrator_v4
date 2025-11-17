package com.kobil.ssms.kernel.logic.logic.storage.period;

import java.lang.management.ManagementFactory;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import jakarta.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.jmx.AnnotatedStandardMXBean;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.logic.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;

/**
 * This class contains the logic to to manage the task that is triggering removing of data from SSMS database after storage period has elapsed.
 *
 * Ticket: SSMSMAINT-1440
 * Requirements: https://documentation.kobil.com/confluence/pages/viewpage.action?spaceKey=SSMS&title=Automatically+remove+data+from+SSMS+database+after+retention+period+has+elapsed
 *
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
@ApplicationScoped
public class StoragePeriodTaskManager implements StoragePeriodTaskManagerMXBean {

	private static final Logger logger = LogManager.getLogger(StoragePeriodTaskManager.class);

	private static final String HIBERNATE_BATCH_SIZE = "hibernate.jdbc.batch_size";

	private static final String HIBERNATE_BATCH_SIZE_VALUE = "50";

	private static final String USER_SESSION_COMMON_NAME = "KERNEL_STORAGE_PERIOD_CLEANUP";

	private static final String STATE_TASK_COMPLETED = "task completed";

	private static final String STATE_TASK_NOT_STARTED = "not started";

	private String currentState = "not started";

	private Map<UUID, StoragePeriodCleanerTask> storagePeriodCleanerTaskList = new HashMap<>();

	private SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");

	// contains all statistics since the last SSMS start
	private Map<UUID, Map<String, List<StoragePeriodStatistic>>> statisticMap = new HashMap<>();

	// contains the statistic of the latest run
	private Map<UUID, Map<String, StoragePeriodStatistic>> newestStatisticMap = new HashMap<>();

	private Map<UUID, String> storagePeriodStateMap = new HashMap<>();

	private StoragePeriodCleanerTask storagePeriodCleanerTask;

	@Inject
	private EntityManager entityManager;

	@Inject
	private SsmsAudit ssmsAudit;

	@Inject
	private UserSession userSession;

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	SsmsTasksManager ssmsTasksManager;

	@Inject
	@Any
	private Instance<StoragePeriodCleaner> storagePeriodCleaners;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	private TenantContext tenantCtx;

	public void init() {
		SsmsNodeType ssmsNodeType = SettingsProducer.getNodeType();
		try {
			MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
			ObjectName mBeanName = new ObjectName("com.kobil.ssms.kernel.monitoring:type=" + ssmsNodeType.name() + ",name=StoragePeriodTaskManager");
			if (mBeanServer.isRegistered(mBeanName) == false) {
				mBeanServer.registerMBean(new AnnotatedStandardMXBean(this, StoragePeriodTaskManagerMXBean.class), mBeanName);
				logger.info("MBean for StoragePeriodTaskManager for node " + ssmsNodeType.name() + " registered with name: " + mBeanName.toString());
			}
		} catch (Exception e) {
			logger.warn("Could not register MBean for StoragePeriodTaskManager for node " + ssmsNodeType.name(), e);
		}
	}

	/**
	 * Receive the combined informations about all data removals, done since the last SSMS start.
	 *
	 * @return The combined informations about all data removals, done since the last SSMS start. <br>
	 * Note: The keys of the map are the moduleIds, the values are the number of removed objects.
	 */
	@Override
	public Map<String, Integer> getCombinedStatistic() {
		Map<String, Integer> combinedStatistic = new HashMap<>();
		if(statisticMap.get(tenantCtx.getKsTenantId()) == null) statisticMap.put(tenantCtx.getKsTenantId(), new HashMap<>());
		else{
			for (Entry<String, List<StoragePeriodStatistic>> entry : statisticMap.get(tenantCtx.getKsTenantId()).entrySet()) {
				String moduleIdKey = entry.getKey();
				List<StoragePeriodStatistic> statistics = entry.getValue();
				int totalNumberOfRemovedEntries = 0;
				for (StoragePeriodStatistic storagePeriodStatistic : statistics) {
					if (storagePeriodStatistic.isDryRun() == false) {
						totalNumberOfRemovedEntries += storagePeriodStatistic.getAmountOfRemovedObjects();
					}
				}
				combinedStatistic.put(moduleIdKey, totalNumberOfRemovedEntries);
			}
		}
		return combinedStatistic;
	}

	/**
	 * Receive informations about the latest data removal.
	 *
	 * @return Informations about the latest data removal.
	 */
	@Override
	public Map<String, StoragePeriodStatistic> getNewestStatistic() {
		return newestStatisticMap.get(tenantCtx.getKsTenantId()) == null ?
	  				new HashMap<>() : newestStatisticMap.get(tenantCtx.getKsTenantId());
	}

	/**
	 * Receive all instances of {@link StoragePeriodCleaner}.
	 *
	 * @return All instances of {@link StoragePeriodCleaner}.
	 */
	public Instance<StoragePeriodCleaner> getStoragePeriodCleaners() {
		return storagePeriodCleaners;
	}

	/**
	 * Remove data from SSMS database according to the given storage period.
	 * Removing is done for all modules which are implementing StoragePeriodCleaner.
	 * Removing is done via a separate task.
	 *
	 * @param storagePeriod
	 * 			The storage period in years.
	 * @param dryRun
	 * 			<code>true</code>	A dry run doesn't remove any data. A dry run just calculates how much entries will be removed. <br>
	 * 			<code>false</code>  No dry run. Data will be removed.
	 *
	 * @return <code>true</code> 	if storage cleanup was successfully started. <br>
	 *         <code>false</code>  	if storage cleanup is already running.
	 */
	public boolean startDataRemoval(final int storagePeriod, final boolean dryRun) {
		logger.info("Period storage: startDataRemoval with storagePeriod=" + storagePeriod + " and dryRun=" + dryRun);

		if (checkOngoingRemovalProcess()) {
			logger.info("Prevent starting twice. ongoingRemoval=true");
			return false;
		}

		if (checkWaitingTaskCompleteProcess()) {
			logger.info("Prevent starting twice. waitingForTaskToComplete=true");
			return false;
		}

		int hibernateBatchSize = determineBatchSetting();

		storagePeriodCleanerTask = new StoragePeriodCleanerTask(this, storagePeriod, dryRun, hibernateBatchSize);
		setCurrentState(currentState);
		try {
			ssmsTasksManager.execute(storagePeriodCleanerTask);
			storagePeriodCleanerTask.setOngoingRemoval(true);
			storagePeriodCleanerTaskList.put(tenantCtx.getKsTenantId(), storagePeriodCleanerTask);
		} catch (SsmsTaskException e) {
			logger.warn("Failed to run StoragePeriodCleanerTask.", e);
			return false;
		}
		return true;
	}

	/**
	 * Trigger the stop-process of the data removal.
	 * <br>Note: Deletion is processed in batches. The currently running deletion batch cannot be stopped.
	 *
	 * @return <code>true</code> 	if stop process was successfully triggered. <br>
	 *         <code>false</code>  	if storage cleanup is currently not running.
	 */
	public boolean stopDataRemoval() {
		UUID tenantId = tenantCtx.getKsTenantId();
		logger.info("Period storage: stopDataRemoval");

		if (!checkOngoingRemovalProcess()) {
			logger.info("Prevent stopping. ongoingRemoval=false");
			return false;
		}
		storagePeriodCleanerTaskList.get(tenantId).setWaitingForTaskToComplete(true);
		storagePeriodCleanerTaskList.get(tenantId).setOngoingRemoval(false);
		storagePeriodCleanerTaskList.get(tenantId).setRunningRemoval(false);

		storagePeriodCleanerTaskList.remove(tenantId);
		return true;
	}

	/**
	 * Receive information if a cleanup task is currently running to remove data.
	 *
	 * @return <code>true</code> 	if a task is currently running. <br>
	 *         <code>false</code>	if no task is currently running.
	 */
	public boolean isDataRemovalTaskRunning() {
		UUID tenantId = tenantCtx.getKsTenantId();
		return storagePeriodCleanerTaskList.containsKey(tenantId) &&
				(storagePeriodCleanerTaskList.get(tenantId).isOngoingRemoval() ||
				storagePeriodCleanerTaskList.get(tenantId).isWaitingForTaskToComplete());
	}

	/**
	 * This method is called by the {@link StoragePeriodCleanerTask} to deliver statistics of the last run to this logic.
	 *
	 * @param statisticMap
	 * 			The statistic of the last run.
	 */
	@Transactional
	public void taskCompleted(final Map<String, StoragePeriodStatistic> statisticMap) {
		UUID tenantId = tenantCtx.getKsTenantId();
		logger.info(STATE_TASK_COMPLETED);

		updateStatistic(statisticMap);
		updateNewestStatistic(statisticMap);

		doAudit(statisticMap);
		setCurrentState(STATE_TASK_COMPLETED);
		storagePeriodCleanerTaskList.remove(tenantId);
	}

	@Transactional
	void doAudit(final Map<String, StoragePeriodStatistic> statisticMap) {
		setUserSession();

		for (Entry<String, StoragePeriodStatistic> entry : statisticMap.entrySet()) {
			String moduleIdKey = entry.getKey();
			StoragePeriodStatistic statistic = entry.getValue();
			String message = "Number of "
					+ (statistic.isDryRun() ? "entries (found during dry run) is " : "removed entries is ");
			ssmsAudit.doAudit(KernelAuditingSubject.SSMSSTORAGEPERIOD.getKey(),
					KernelAuditingAction.SSMSREMOVE.getKey(), KernelModuleControl.ID, moduleIdKey,
					message + statistic.getAmountOfRemovedObjects());
		}
	}

	private void setUserSession() {
		if (userSession.getCommonName() == null || userSession.getCommonName().isEmpty()) {
			userSession.setCommonName(USER_SESSION_COMMON_NAME);
		}

		if (userSession.getRole() == null) {
			KernelRole role = kernelRoleLogic.getKernelRoles(KernelRoles.ADMIN, true, true).get(0);
			userSession.setRole(role);
		}
	}

	private void updateStatistic(final Map<String, StoragePeriodStatistic> statisticMap) {
		for (Entry<String, StoragePeriodStatistic> entry : statisticMap.entrySet()) {
			String moduleIdKey = entry.getKey();
			StoragePeriodStatistic statistic = entry.getValue();
			if (this.statisticMap.containsKey(tenantCtx.getKsTenantId()) && this.statisticMap.get(tenantCtx.getKsTenantId()).containsKey(moduleIdKey)) {
				List<StoragePeriodStatistic> combinedStatistics = this.statisticMap.get(tenantCtx.getKsTenantId()).get(moduleIdKey);
				combinedStatistics.add(statistic);
			} else {
				List<StoragePeriodStatistic> combinedStatistics = new ArrayList<>();
				combinedStatistics.add(statistic);
				putIntoStatisticMap(moduleIdKey, combinedStatistics);
			}
		}
	}

	private void updateNewestStatistic(final Map<String, StoragePeriodStatistic> statisticMap) {
		UUID tenantId = tenantCtx.getKsTenantId();
		if(newestStatisticMap.get(tenantId) == null) newestStatisticMap.put(tenantId, new HashMap<>());
		else newestStatisticMap.get(tenantId).clear();
		newestStatisticMap.get(tenantId).putAll(statisticMap);
	}

	private int determineBatchSetting() {
		if (kernelSettings.getStoragePeriodCleanerBatchSize() > 0) {
			return kernelSettings.getStoragePeriodCleanerBatchSize();
		}
		Map<String, Object> emProperties = entityManager.getEntityManagerFactory().getProperties();
		return Integer.parseInt((emProperties.get(HIBERNATE_BATCH_SIZE) == null) ? HIBERNATE_BATCH_SIZE_VALUE
				: (String) emProperties.get(HIBERNATE_BATCH_SIZE));
	}

	public void setCurrentState(String msg) {
		UUID tenantId = tenantCtx.getKsTenantId();
		storagePeriodStateMap.put(tenantId, formatter.format(new Date()) + ": " + msg);
	}

	@Override
	public String getCurrentState() {
		UUID tenantId = tenantCtx.getKsTenantId();
		if(storagePeriodStateMap.containsKey(tenantId))
			return storagePeriodStateMap.get(tenantId);

		storagePeriodStateMap.put(tenantId, STATE_TASK_NOT_STARTED);
		return STATE_TASK_NOT_STARTED;
	}

	private void putIntoStatisticMap(String moduleIdKey, List<StoragePeriodStatistic> combinedStatistics){
		UUID tenantId = tenantCtx.getKsTenantId();
		if(this.statisticMap.get(tenantId) == null) this.statisticMap.put(tenantId, new HashMap<>());
		this.statisticMap.get(tenantId).put(moduleIdKey, combinedStatistics);
	}

	public boolean isCurrentTenantOnProgress(){
		UUID tenantId = tenantCtx.getKsTenantId();
		return storagePeriodCleanerTaskList.containsKey(tenantId) && storagePeriodCleanerTaskList.get(tenantId).isOngoingRemoval();
	}

	private boolean checkOngoingRemovalProcess(){
		UUID tenantId = tenantCtx.getKsTenantId();
		return storagePeriodCleanerTaskList.containsKey(tenantId) && storagePeriodCleanerTaskList.get(tenantId).isOngoingRemoval();
	}

	private boolean checkWaitingTaskCompleteProcess(){
		UUID tenantId = tenantCtx.getKsTenantId();
		return storagePeriodCleanerTaskList.containsKey(tenantId) && storagePeriodCleanerTaskList.get(tenantId).isWaitingForTaskToComplete();
	}
}