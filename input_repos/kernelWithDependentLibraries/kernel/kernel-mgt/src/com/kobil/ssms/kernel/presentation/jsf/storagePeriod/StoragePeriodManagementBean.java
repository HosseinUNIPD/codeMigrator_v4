package com.kobil.ssms.kernel.presentation.jsf.storagePeriod;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.PollEvent;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.info.KsEntry;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodResult;
import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodStatistic;
import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodTaskManager;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * This class allows to manage the storage period.
 * 
 * @author Konstantin Shchenyatskiy
 * 
 */
@Named("storagePeriodManagementBean")
@SessionScoped
public class StoragePeriodManagementBean implements Serializable {

	private static final Logger logger = Logger.getLogger(StoragePeriodManagementBean.class);

	private static final String MESSAGE_CONFIRMATION_MESSAGE_KEY = "confirmationMessage";

	private static final String MESSAGE_START_TASK_CONFIRMATION = "view.storagePeriod.management.startTask.confirmation.dialog.text";
	private static final String MESSAGE_STORAGE_PERIOD_VALIDATION_ERROR = "view.storagePeriod.management.validation.error";
	private static final String MESSAGE_STORAGE_PERIOD_ON_USAGE = "view.storagePeriod.management.running.error";

	private static final String COLUMN_NEWEST_STATISTIC_AMOUNT_OF_REMOVED_OBJECTS = "view.storagePeriod.newestStatistic.amountOfRemovedObjects";
	private static final String COLUMN_NEWEST_STATISTIC_AMOUNT_OF_OBJECTS_TO_BE_REMOVED = "view.storagePeriod.newestStatistic.amountOfObjectsToBeRemoved";

	private static final String MODULE_NAME_PREFIX = "view.storagePeriod.table.module.";

	private static final String SETTING_NAME_STORAGE_PERIOD_BATCH_SIZE = "Storage Period Batch Size";
	private static final String SETTING_NAME_ENABLE_STORAGE_PERIOD_CLEANER_JOB = "Enable Storage Period Cleaner Job";
	private static final String SETTING_NAME_STORAGE_PERIOD = "Storage Period";
	private static final String SETTING_NAME_START_HOUR_FOR_STORAGE_PERIOD_CLEANER_JOB = "Start Hour For Storage Period Cleaner Job";
	private static final List<String> modules = Arrays.asList("kernel", "pam", "som", "secovid", "svm", "asm");

	private static final long serialVersionUID = 1L;

	private ComponentReference<UIXComponent> messageDisplay;

	private List<StoragePeriodResult> combinedStatistic;
	private List<NewestStatistic> newestStatistic;
	private boolean newestStatisticDryRun;

	private List<KsEntry> backgroundJobSettings;

	private Integer storagePeriod;
	private boolean dryRun = true;

	private boolean runPoller = false;

	@Inject
	protected JSFKernelBean jsfKernelBean;

	@Inject
	LocaleBean locale;

	@Inject
	StoragePeriodTaskManager storagePeriodTaskManager;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	public int getStoragePeriod() {
		return storagePeriod;
	}

	public void setStoragePeriod(int storagePeriod) {
		this.storagePeriod = storagePeriod;
	}

	public boolean isDryRun() {
		return dryRun;
	}

	public void setDryRun(boolean dryRun) {
		this.dryRun = dryRun;
	}

	public List<NewestStatistic> getNewestStatistic() {
		return newestStatistic;
	}

	public List<StoragePeriodResult> getCombinedStatistic() {
		return combinedStatistic;
	}

	public List<KsEntry> getBackgroundJobSettings() {
		return backgroundJobSettings;
	}

	public boolean isDataRemovalTaskRunning() {
		return storagePeriodTaskManager.isDataRemovalTaskRunning() && storagePeriodTaskManager.isCurrentTenantOnProgress();
	}

	public boolean isDataRemovalTaskRunningForCurrentTenant(){
		return storagePeriodTaskManager.isDataRemovalTaskRunning();
	}

	public String getCurrentState() {
		return storagePeriodTaskManager.getCurrentState();
	}

	public String getColumnForNewestStatistic() {
		return SSMSMessages.getMessage(newestStatisticDryRun ? COLUMN_NEWEST_STATISTIC_AMOUNT_OF_OBJECTS_TO_BE_REMOVED : COLUMN_NEWEST_STATISTIC_AMOUNT_OF_REMOVED_OBJECTS, locale.getLocale());
	}

	public boolean isRunPoller() {
		return runPoller;
	}

	public void setRunPoller(boolean runPoller) {
		this.runPoller = runPoller;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_STORAGE_PERIOD_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_startDataRemoval() {
		logger.info("startDataRemoval");

		if (storagePeriodTaskManager.isDataRemovalTaskRunning()) {
			logger.info("operation is already in progress");
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
					SSMSMessages.getMessage(MESSAGE_STORAGE_PERIOD_ON_USAGE, locale.getLocale()));
		}
		else{
			if (storagePeriod < 2 || storagePeriod > 99) {
				logger.info("invalid value detected: storagePeriod=" + storagePeriod);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
						SSMSMessages.getMessage(MESSAGE_STORAGE_PERIOD_VALIDATION_ERROR, locale.getLocale()));
			} else if (dryRun) {
				logger.info("dryRun");
				startDataRemoval();
			} else {
				logger.info("Data, for which the storage period of " + storagePeriod + " year(s) elapsed, will be removed.");
				Map<String, Object> pageFlow = RequestContext.getCurrentInstance().getPageFlowScope();
				pageFlow.put(MESSAGE_CONFIRMATION_MESSAGE_KEY, SSMSMessages.getMessage(MESSAGE_START_TASK_CONFIRMATION, locale.getLocale(), storagePeriod));
				return SSMSNavigationRules.DIALOG_CONFIRMATION.getKey();
			}
		}
		return null;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_STORAGE_PERIOD_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_stopDataRemoval() {
		stopDataRemoval();
	}

	public void returnListener_startDataRemoval(ReturnEvent event) {
		if (ConfirmationBean.OK.equals(event.getReturnValue())) {
			startDataRemoval();
		}
	}

	public void pollListener(PollEvent event) {
		setRunPoller(isDataRemovalTaskRunning());
	}

	public void reloadStoragePeriodInformation() {
		if (storagePeriod == null) {
			storagePeriod = kernelSettings.getStoragePeriod();
		}

		Map<String, Integer> cStatistic = storagePeriodTaskManager.getCombinedStatistic();
		combinedStatistic = modules.stream().filter(cStatistic::containsKey).map(module ->
				new StoragePeriodResult(SSMSMessages.getMessage(MODULE_NAME_PREFIX + module, locale.getLocale()), cStatistic.get(module))).collect(Collectors.toList());

		Map<String, StoragePeriodStatistic> nStatistic = storagePeriodTaskManager.getNewestStatistic();
		newestStatistic = modules.stream().filter(nStatistic::containsKey).map(module ->
				new NewestStatistic(SSMSMessages.getMessage(MODULE_NAME_PREFIX + module, locale.getLocale()), nStatistic.get(module))).collect(Collectors.toList());

		if (!newestStatistic.isEmpty()) {
			newestStatisticDryRun = newestStatistic.get(0).getData().isDryRun();
		}

		backgroundJobSettings = Arrays.asList(
				new KsEntry(SETTING_NAME_ENABLE_STORAGE_PERIOD_CLEANER_JOB, String.valueOf(kernelSettings.isEnableStoragePeriodCleanerJob())),
				new KsEntry(SETTING_NAME_STORAGE_PERIOD, String.valueOf(kernelSettings.getStoragePeriod())),
				new KsEntry(SETTING_NAME_START_HOUR_FOR_STORAGE_PERIOD_CLEANER_JOB, String.valueOf(kernelSettings.getStartHourForStoragePeriodCleanerJob())),
				new KsEntry(SETTING_NAME_STORAGE_PERIOD_BATCH_SIZE, String.valueOf(kernelSettings.getStoragePeriodCleanerBatchSize())));
		if (isDataRemovalTaskRunning()) {
			setRunPoller(true);
		}
	}

	private void startDataRemoval() {
		storagePeriodTaskManager.startDataRemoval(storagePeriod, dryRun);
		setRunPoller(true);
	}

	private void stopDataRemoval() {
		storagePeriodTaskManager.stopDataRemoval();
	}
}
