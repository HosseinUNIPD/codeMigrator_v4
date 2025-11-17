package com.kobil.ssms.kernel.logic.syncservice;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSessionDto;

/**
 * 
 * @author Tarana Desai
 *
 */

@ApplicationScoped
public class SsmsSyncServiceBuffer {
	
	private static Logger logger = LogManager.getLogger(SsmsSyncServiceBuffer.class);
	
	public static final String SERVICE_UNAVAILABLE_ERROR_MSG = "The server is currently unable to handle the request due to a temporary overloading, please try again later.";
	
	public static final String TASK_BUFFER_NOT_AVAILABLE = "SsmsSyncService:TaskBuffer is not initialized";

	private static final int WAIT_TIME = 2000;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings settings;

	private BlockingQueue<SsmsDataSyncTask<?, ?>> taskQueue;

	@Inject
	UserSession userSession;
	
	@Inject
	SyncServicesMonitor syncServicesMonitor;

	public void initSyncServiceBuffer() {

		taskQueue = new LinkedBlockingQueue<>(settings.getAddressBookTaskAcceptCount());

		logger.info("SsmsSyncService:TaskBuffer {} created", SettingsProducer.getNodeType());
	}
	
	public void destroySyncServiceBuffer() {
		taskQueue = null;
		
		logger.info("SsmsSyncService:TaskBuffer{} destroyed", SettingsProducer.getNodeType());
	}

	
	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> void enqueueTask(T task) throws SyncServiceException {
		
		if (settings.isABSSyncEnable() == false) {
			throw new SyncServiceException(SyncServiceResultCodes.ABS_SYNC_NOT_ENABLED, SyncServiceUtils.ABS_SYNC_DISABLED_MSG);
		} else if (taskQueue == null) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR, TASK_BUFFER_NOT_AVAILABLE);
		}

		if (taskQueue.offer(task) == false) {
			syncServicesMonitor.incTotalNoOfRequestRejected();
			throw new SyncServiceException(SyncServiceResultCodes.SERVICE_UNAVAILABLE , SERVICE_UNAVAILABLE_ERROR_MSG);
		}
		
		fixUserSession(task);

		logger.debug("SyncTaskEnqueued success: {}", task);
	
		syncServicesMonitor.incQueueSize();
		syncServicesMonitor.incTaskRequestCounter(task.getAction().name() + task.getResourceName());
	}

	public SsmsDataSyncTask<?, ?> getTask() {
		
		if(taskQueue == null) {
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e) {
			}
			return null;
		}

		try {
			return taskQueue.poll(WAIT_TIME, TimeUnit.MILLISECONDS);
		} catch (InterruptedException e) {
			logger.warn("SyncTaskEnqueued error: Take element from queue interrupted.");
			return null;
		}
	}

	public boolean isEmpty() {
		return taskQueue == null || taskQueue.isEmpty();
	}

	private void fixUserSession(final SsmsDataSyncTask<?, ?> task) {
		UserSessionDto userSessionDto = new UserSessionDto(userSession.getRole(), userSession.getName());
		task.setUserSession(userSessionDto);
	}
}
