package com.kobil.ssms.kernel.logic.logic.storage.period;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.task.IntervalSsmsTask;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

/**
 * This is a periodically started task that triggers data removal according to the given storage period. <br>
 * 
 * This task can be configured via the following {@link KernelSettings}: <br>
 * {@link KernelSettings#setEnableStoragePeriodCleanerJob(boolean)}  	<br>
 * {@link KernelSettings#setStartHourForStoragePeriodCleanerJob(int)}	<br>
 * {@link KernelSettings#setStoragePeriod(int)
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class PeriodicalStoragePeriodCleanerTask extends IntervalSsmsTask {

	private static final Logger logger = LogManager.getLogger(PeriodicalStoragePeriodCleanerTask.class);

	private int storagePeriod;

	public PeriodicalStoragePeriodCleanerTask(int storagePeriod) {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "PeriodicalStoragePeriodCleanerTask", "");
		this.storagePeriod = storagePeriod;
	}

	@Override
	public void execute() {
		try {
			logger.info("TODO out POC-JGROUPS");
//			KernelCommunicationLogicAbstract communicationLogic = CDIUtils
//					.getReference(KernelCommunicationLogicAbstract.class);
//			if (communicationLogic != null && communicationLogic.isMaster() == false) {
//				String info = "Periodically storage period cleanup job is not started. This is not a Master Management Node.";
//				logger.info(info);
//				traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(info));
//				return;
//			}

			logger.info("Starting periodically storage period cleanup job.");

			CDIUtils.getReference(StoragePeriodTaskManager.class).startDataRemoval(storagePeriod, false);
		} catch (Throwable e) {
			logger.info("Run of PeriodicalStoragePeriodCleanerTask was terminated with exception", e);
		}
	}
}
