package com.kobil.ssms.kernel.logic.logic.storage.period;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.task.OneShotSsmsTask;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

/**
 * This task removes data from SSMS database after storage period has elapsed.
 * 
 * Ticket: SSMSMAINT-1440
 * Requirements: https://documentation.kobil.com/confluence/pages/viewpage.action?spaceKey=SSMS&title=Automatically+remove+data+from+SSMS+database+after+retention+period+has+elapsed
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */

public class StoragePeriodCleanerTask extends OneShotSsmsTask {

	private static final Logger logger = LogManager.getLogger(StoragePeriodCleanerTask.class);

	private boolean runningRemoval = false;

	private Map<String, StoragePeriodStatistic> statisticMap = new HashMap<>();

	private StoragePeriodTaskManager storagePeriodTaskManager;

	private int storagePeriod;

	private boolean dryRun;

	private int hibernateBatchSize;

	private boolean ongoingRemoval = false;

	private boolean waitingForTaskToComplete = false;

	public StoragePeriodCleanerTask(StoragePeriodTaskManager storagePeriodTaskManager, int storagePeriod,
			boolean dryRun, int hibernateBatchSize) {
		super(CDIUtils.getReference(TenantContext.class).getKsTenantId(), "StoragePeriodCleanerTask", "");
		this.storagePeriodTaskManager = storagePeriodTaskManager;
		this.storagePeriod = storagePeriod;
		this.dryRun = dryRun;
		this.hibernateBatchSize = hibernateBatchSize;
	}

	public boolean isRunningRemoval() {
		return runningRemoval;
	}

	public void setRunningRemoval(boolean runningRemoval) {
		this.runningRemoval = runningRemoval;
	}

	@Override
	public void runTask() {
		try {
			logger.info("TODO out POC-JGROUPS");
//			KernelCommunicationLogicAbstract communicationLogic = CDIUtils
//					.getReference(KernelCommunicationLogicAbstract.class);
//			if (communicationLogic != null && communicationLogic.isMaster() == false) {
//				String info = "Storage period cleanup job is not started. This is not a Master Management Node.";
//				logger.info(info);
//				traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(info));
//				return;
//			}

			logger.info("Starting storage period cleanup job (dryRun=" + dryRun + ").");

			runningRemoval = true;
			Date startTime = new Date();
			Set<String> finishedModules = new LinkedHashSet<>();
			while (runningRemoval) {
				Iterator<StoragePeriodCleaner> storagePeriodCleanerIterator = storagePeriodTaskManager
						.getStoragePeriodCleaners().iterator();
				long amountOfRemovedObjects = 0;
				while (storagePeriodCleanerIterator.hasNext()) {
					// stop fast
					if (runningRemoval == false) {
						break;
					}

					StoragePeriodCleaner storagePeriodCleanerInstance = storagePeriodCleanerIterator.next();
					String moduleId = storagePeriodCleanerInstance.getModuleId();

					// nothing left to remove for this module
					if (finishedModules.contains(moduleId)) {
						continue;
					}

					logger.debug("Storage period cleaner runs on module " + moduleId);
					StoragePeriodResult storagePeriodResult = null;
					try {
						storagePeriodResult = storagePeriodCleanerInstance
								.removeData(storagePeriod, dryRun, hibernateBatchSize, storagePeriodTaskManager, getCountRemovedItemsForModule(moduleId));
					} catch (Throwable t) {
						logger.info(moduleId + ": failed to run storagePeriodCleaner", t);
						continue;
					}
					long countRemovedItemsInLastRun = storagePeriodResult.getAmountOfRemovedObjects();
					updateStatistic(startTime, storagePeriodResult.getModuleId(), countRemovedItemsInLastRun);

					if (countRemovedItemsInLastRun == 0) {
						finishedModules.add(moduleId);
						logger.info("Storage period cleaner finished " + (dryRun ? "dryRun" : "removal") + " for module " + moduleId);
					}

					amountOfRemovedObjects += countRemovedItemsInLastRun;
				}

				if (dryRun) {
					// a dry run just counts the amount of objects to be removed
					// it is sufficient to run the dry run once for each module
					runningRemoval = false;
				}

				if (amountOfRemovedObjects == 0) {
					runningRemoval = false;
				}
			}

			storagePeriodTaskManager.taskCompleted(statisticMap);

			logger.info("Storage period cleanup job finished after "
					+ (System.currentTimeMillis() - startTime.getTime()) + "ms.");
			logStatistic();
		} catch (Throwable e) {
			logger.info("Run of StoragePeriodCleanerTask was terminated with exception", e);
			storagePeriodTaskManager.taskCompleted(statisticMap);
		}
	}

	private long getCountRemovedItemsForModule(String moduleId) {
		StoragePeriodStatistic statistic = statisticMap.get(moduleId);
		if (statistic == null) {
			return 0;
		}
		return statistic.getAmountOfRemovedObjects();
	}

	private void updateStatistic(final Date startTime, final String moduleIdKey,
			final long amountOfRemovedObjectsForModule) {
		if (statisticMap.containsKey(moduleIdKey)) {
			StoragePeriodStatistic statistic = statisticMap.get(moduleIdKey);
			statistic
					.setAmountOfRemovedObjects(statistic.getAmountOfRemovedObjects() + amountOfRemovedObjectsForModule);
		} else {
			statisticMap.put(moduleIdKey,
					new StoragePeriodStatistic(startTime, amountOfRemovedObjectsForModule, storagePeriod, dryRun));
		}
	}

	private void logStatistic() {
		for (Entry<String, StoragePeriodStatistic> entry : statisticMap.entrySet()) {
			String moduleIdKey = entry.getKey();
			StoragePeriodStatistic statistic = entry.getValue();
			if (dryRun) {
				logger.info("Storage period cleaner found " + statistic.getAmountOfRemovedObjects() + " entries for "
						+ moduleIdKey + " during dry run");
			} else {
				logger.info("Storage period cleaner removed " + statistic.getAmountOfRemovedObjects()
						+ " entries for " + moduleIdKey);
			}
		}
	}

	public boolean isOngoingRemoval() {
		return ongoingRemoval;
	}

	public void setOngoingRemoval(boolean ongoingRemoval) {
		this.ongoingRemoval = ongoingRemoval;
	}

	public boolean isWaitingForTaskToComplete() {
		return waitingForTaskToComplete;
	}

	public void setWaitingForTaskToComplete(boolean waitingForTaskToComplete) {
		this.waitingForTaskToComplete = waitingForTaskToComplete;
	}
}