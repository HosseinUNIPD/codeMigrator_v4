package com.kobil.ssms.kernel.logic.syncservice;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceResponseContainer;

/**
 * 
 * @author tarana
 *
 */
@ApplicationScoped
public class SyncServiceHelper {
	
	private static final Logger LOGGER = Logger.getLogger(SyncServiceHelper.class);
	
	public static final String OPERATION_TIMEOUT_ERROR_MSG = "Operation timeout, but it might processed successfully at server.";
	
	public static final String GENERAL_ERROR_MSG = "Internal Server Error. Please try again after some time.";
	
	public static final String SERVICE_UNAVAILABLE_ERROR_MSG = "The server is currently unable to handle the request due to a temporary overloading, please try again later.";

	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	protected SyncServiceRegister restServicesRegister;
	
	@Inject
	protected SsmsSyncServiceBuffer ssmsSyncServiceBuffer;
	
	/**
	 * Register and enqueue task.
	 * 
	 * @param task
	 * @return
	 */
	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> boolean registerAndEnqueueTask(
			T task, SyncServiceResponseContainer responseContainer) throws SyncServiceException {
		
		if (!kernelSettings.isABSSyncEnable()) {

			if (LOGGER.isDebugEnabled()) {
				LOGGER.warn(SyncServiceUtils.CANT_ENQUEUE_TASK_ABS_DISABLED_MSG);
			}

			return false;
		}
		
		restServicesRegister.add(task.getTaskId(), responseContainer);

		ssmsSyncServiceBuffer.enqueueTask(task);
		
		return true;
	}
}
