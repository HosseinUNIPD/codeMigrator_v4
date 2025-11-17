package com.kobil.ssms.kernel.logic;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.kobil.ssms.kernel.logic.auditing.KernelAuditingStorageTask;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestsProcessorTask;
import com.kobil.ssms.kernel.logic.iam.IamStateCleanerTask;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleControlException;
import com.kobil.ssms.kernel.logic.rest.HealtyRest;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.storage.period.PeriodicalStoragePeriodCleanerTask;
import com.kobil.ssms.kernel.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.presentation.rest.RestServiceRegistrationHandler;
import com.kobil.ssms.kernel.presentation.rest.RestServicesApplicationEventListener;
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;

import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;

public class KernelModuleControlMgt extends KernelModuleControl {

	private PeriodicalStoragePeriodCleanerTask periodicalStoragePeriodCleanerTask;

	private boolean enableStoragePeriodCleanerJob;

	private int startHourForStoragePeriodCleanerJob;

	private int storagePeriod;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Override
	public void init() {
		super.init();
		RestServiceRegistrationHandler.registerClass(KernelUserRestServices.class);
		RestServiceRegistrationHandler.registerClass(KernelListRestServices.class);
		RestServiceRegistrationHandler.registerClass(RestServicesApplicationEventListener.class);
		RestServiceRegistrationHandler.registerClass(HealtyRest.class);
	}

	@Override
	public Map<String, List<String>> getSoapTracingRestrictions() {
		Map<String, List<String>> restictedMethodParams = new HashMap<>();
		restictedMethodParams.put("createServerSSLCertificate", Arrays.asList("caPassphrase"));
		restictedMethodParams.put("addTenant", Arrays.asList("tenant.caKeyStorePassphrase", "tenant.passPhrase", "tenant.confirmPassPhrase"));
		restictedMethodParams.put("addOperator", Arrays.asList("operator.keyPass", "operator.signerKeyPass"));
		return restictedMethodParams;
	}

	@Override
	public void start() throws ModuleControlException {
		super.start();

		if (isStarted()) {
			startOrStopPeriodicalStoragePeriodCleanerTask();
		}

		try {
			ssmsTasksManager.executeDaily(new EventRequestsProcessorTask(), LocalTime.of(2, 0));
			ssmsTasksManager.execute(new KernelAuditingStorageTask());
			ssmsTasksManager.executeWithInterval(new IamStateCleanerTask(), 60, 20, TimeUnit.SECONDS);
		} catch (SsmsTaskException e) {
			logger.error("Failed to schedule Ssms task.", e);
			throw new RuntimeException(e);
		}
	}

		/**
	 * Observes for kernel settings changes.
	 *
	 * @param kernelSettings
	 * 			Current kernel settings.
	 */
	public void listenSettings(@Observes KernelSettings kernelSettings) {
		startOrStopPeriodicalStoragePeriodCleanerTask();
	}

	private void startOrStopPeriodicalStoragePeriodCleanerTask() {
		if (isStarted()) {
			boolean enableStoragePeriodCleanerJob = kernelSettings.isEnableStoragePeriodCleanerJob();
			int startHourForStoragePeriodCleanerJob = kernelSettings.getStartHourForStoragePeriodCleanerJob();
			int storagePeriod = kernelSettings.getStoragePeriod();

			// re-schedule or stop the task, if the task related configuration has changed
			if (this.enableStoragePeriodCleanerJob != enableStoragePeriodCleanerJob
					|| this.startHourForStoragePeriodCleanerJob != startHourForStoragePeriodCleanerJob
					|| this.storagePeriod != storagePeriod) {
				this.enableStoragePeriodCleanerJob = enableStoragePeriodCleanerJob;
				this.startHourForStoragePeriodCleanerJob = startHourForStoragePeriodCleanerJob;
				this.storagePeriod = storagePeriod;

				if (enableStoragePeriodCleanerJob) {
					// start / re-schedule the task
					try {
						periodicalStoragePeriodCleanerTask = new PeriodicalStoragePeriodCleanerTask(storagePeriod);
						ssmsTasksManager.executeDaily(periodicalStoragePeriodCleanerTask, LocalTime.of(startHourForStoragePeriodCleanerJob, 0));
					} catch (SsmsTaskException e) {
						logger.error("Failed to schedule Ssms task.", e);
						throw new RuntimeException(e);
					}
				} else {
					// stop the task if exists
					if(periodicalStoragePeriodCleanerTask != null) {
						ssmsTasksManager.destroyTask(periodicalStoragePeriodCleanerTask.getTaskName());
					}
				}
			}
		}
	}
}