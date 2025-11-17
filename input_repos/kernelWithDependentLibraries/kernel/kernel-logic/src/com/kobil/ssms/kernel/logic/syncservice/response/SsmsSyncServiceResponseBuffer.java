package com.kobil.ssms.kernel.logic.syncservice.response;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class SsmsSyncServiceResponseBuffer {
	
	private static Logger logger = Logger.getLogger(SsmsSyncServiceResponseBuffer.class);

	public static final String RESPONSE_BUFFER_NOT_AVAILABLE = "SsmsSyncService:ResponseBuffer is not initialized";

	private static final int WAIT_TIME = 2000;

	@Inject
	@Named("kernelSettings")
	private KernelSettings settings;

	@Inject
	SyncServicesMonitor syncServicesMonitor;

	private BlockingQueue<SyncServiceResponse> responseQueue;
	
	@Inject
	UserSession userSession;

	public void initSyncServiceResponseBuffer() {

		responseQueue = new LinkedBlockingQueue<>(settings.getAddressBookTaskAcceptCount());

		logger.info("SsmsSyncService:ResponseBuffer" + SettingsProducer.getNodeType().name() + " created");
	}
	
	public void destroySyncServiceResponseBuffer() {

		responseQueue = null;

		logger.info("SsmsSyncService:ResponseBuffer" + SettingsProducer.getNodeType().name() + " destroyed");
	}

	/**
	 * Enqueue Response into Queue for further processing.
	 *  
	 * @param response
	 * @throws SyncServiceException
	 */
	public void enqueueResponse(SyncServiceResponse response) throws SyncServiceException {

		if (settings.isABSSyncEnable() == false) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					SyncServiceUtils.CANT_ENQUEUE_RESPONSE_ABS_DISABLED_MSG);
		} else if (responseQueue == null) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR, RESPONSE_BUFFER_NOT_AVAILABLE);
		}

		try {
			responseQueue.put(response);

			if (logger.isDebugEnabled()) {
				logger.debug("SyncResponseEnqueued success: " + response.toString());
			}
		} catch (InterruptedException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					"SyncResponseEnqueued error: " + response.toString(), e);
		}
	}

	/**
	 * Retrieves and removes the head of this queue, waiting if necessary until an element becomes available.
	 * 
	 * @return SyncServiceResponse
	 */
	public SyncServiceResponse getNextResponse() {
		
		if(responseQueue == null) {
			return null;
		}
		
		try {
			return responseQueue.poll(WAIT_TIME, TimeUnit.MILLISECONDS);
		} catch (InterruptedException e) {
			if(logger.isDebugEnabled()) {
				logger.warn("SyncResponse : Take element from queue interrupted.");
			}
			return null;
		}
	}
}
