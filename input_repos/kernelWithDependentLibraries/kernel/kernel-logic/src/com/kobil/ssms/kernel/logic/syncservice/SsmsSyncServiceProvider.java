package com.kobil.ssms.kernel.logic.syncservice;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.consumer.SsmsSyncServiceConsumerTask;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceResponseConsumerTask;
import com.kobil.ssms.kernel.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class SsmsSyncServiceProvider implements SsmsSyncServiceProviderInterface {

	private static final Logger logger = LogManager.getLogger(SsmsSyncServiceProvider.class);

	@Inject
	SsmsTasksManager ssmsTasksManager;
	
	private SsmsSyncServiceConsumerTask taskConsumer;

	private SyncServiceResponseConsumerTask responseConsumer;

	private AddressBookClient addressBookClient;

	private int previousAddressBookTaskAcceptCount;
	private int previousAddressBookTaskHandlers;
	private boolean previousIsABSSyncEnable;

	@Inject
	@Named("kernelSettings")
	private KernelSettings settings;
	
	@Override
	public void onModuleStart() {
		previousAddressBookTaskAcceptCount = settings.getAddressBookTaskAcceptCount();
		previousAddressBookTaskHandlers = settings.getAddressBookTaskHandlers();
		previousIsABSSyncEnable = settings.isABSSyncEnable();

		startSyncServicesConsumerJobs();
	}

	private void startSyncServicesConsumerJobs() {

		if (!settings.isABSSyncEnable()) {
			return;
		}

		startTaskConsumer();
		startResponseConsumer();

		/*
		 *  Here, we eagerly initialize these beans, because it was taking too long
		 *  to execute the first synchronization request because of ABS clients initialization.
		 */
		if (addressBookClient == null) {

			WeldRequestContext requestContext = null;
			WeldSessionContext sessionContext = null;

			try {
				requestContext = WeldContextUtils.activateRequestContext();
				sessionContext = WeldContextUtils.activateSessionContext();

				addressBookClient = CDIUtils.getReference(AddressBookClient.class);
				addressBookClient.invokeInit();

			} catch (Exception e) {
				logger.warn("Failed to initialize AddressBook on startUp", e);
			} finally {
				try {
					WeldContextUtils.deactivateRequestContext(requestContext);
				} finally {
					WeldContextUtils.deactivateSessionContext(sessionContext);
				}
			}
		}
	}

	private void stopSyncServicesConsumerJobs() {
		
		if (taskConsumer != null && ssmsTasksManager.isRunning(taskConsumer.getTaskName())) {
			logger.debug(() -> String.format("SsmsSyncService:TaskConsumer%s is shutting down", SettingsProducer.getNodeType().name()));
			ssmsTasksManager.destroyTask(taskConsumer.getTaskName());
		}
		
		if (responseConsumer != null && ssmsTasksManager.isRunning(responseConsumer.getTaskName())) {
			logger.debug(() -> String.format("SsmsSyncService:ResponseConsumer%s is shutting down", SettingsProducer.getNodeType().name()));
			ssmsTasksManager.destroyTask(responseConsumer.getTaskName());
		}

	}

	private void startTaskConsumer() {

		logger.debug(() -> String.format("SsmsSyncService:TaskConsumer%s is starting", SettingsProducer.getNodeType().name()));

		taskConsumer = new SsmsSyncServiceConsumerTask();
		
		try {
			ssmsTasksManager.execute(taskConsumer);
		} catch (SsmsTaskException e) {
			logger.warn("Could not start SsmsSyncServiceConsumerTask: {}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	private void startResponseConsumer() {

		logger.debug(() -> String.format("SsmsSyncService:ResponseConsumer%s is starting", SettingsProducer.getNodeType().name()));

		responseConsumer = new SyncServiceResponseConsumerTask();

		try {
			ssmsTasksManager.execute(responseConsumer);
		} catch (SsmsTaskException e) {
			logger.warn("Could not start SyncServiceResponseConsumerTask: {}", e.getMessage());
			throw new RuntimeException(e);
		}
	}

	@Override
	public void onModuleShutdown() {
		stopSyncServicesConsumerJobs();
	}

	public void listenKernelSettings(@Observes KernelSettings kernelSettings) {
		logger.debug(() -> "Kernel Settings modification event captured");

		if (settings.isABSSyncEnable()) {
			if (isSettingsForServicesConsumeJobsChanged()) {
				startSyncServicesConsumerJobs();
			}
		} else if (previousIsABSSyncEnable){
			stopSyncServicesConsumerJobs();
		}

		previousAddressBookTaskAcceptCount = settings.getAddressBookTaskAcceptCount();
		previousAddressBookTaskHandlers = settings.getAddressBookTaskHandlers();
		previousIsABSSyncEnable = settings.isABSSyncEnable();
	}

	private boolean isSettingsForServicesConsumeJobsChanged() {
		return previousIsABSSyncEnable != settings.isABSSyncEnable()
				|| previousAddressBookTaskAcceptCount != settings.getAddressBookTaskAcceptCount()
				|| previousAddressBookTaskHandlers != settings.getAddressBookTaskHandlers();
	}
}
