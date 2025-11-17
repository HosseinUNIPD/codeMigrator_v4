package com.kobil.ssms.kernel.logic.syncservice.response;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.AlwaysRunningSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

import io.opencensus.trace.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 
 * @author Tarana Desai
 *
 */
public class SyncServiceResponseConsumerTask extends AlwaysRunningSsmsTask {

	private static final Logger logger = LogManager.getLogger(SyncServiceResponseConsumerTask.class);
	private static final String RESPONSE_SUCCESS = "SyncResponse execution success";
	private static final String RESPONSE_ERROR = "SyncResponse execution error";

	SsmsSyncServiceResponseBuffer syncResponseBuffer;
	
	SyncServiceRegister restServicesRegister;
	
	SyncServicesMonitor syncServicesMonitor;
	
	public SyncServiceResponseConsumerTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "SsmsSyncService",
				"ResponseConsumer" + SettingsProducer.getNodeType().name(), null, null);
	}

	@Override
	protected void init() {
		syncResponseBuffer = CDIUtils.getReference(SsmsSyncServiceResponseBuffer.class);
		assert (syncResponseBuffer != null);
		
		syncResponseBuffer.initSyncServiceResponseBuffer();
		
		restServicesRegister = CDIUtils.getReference(SyncServiceRegister.class);
		
		syncServicesMonitor = CDIUtils.getReference(SyncServicesMonitor.class);
	}

	@Override
	protected void processStep() {
		SyncServiceResponse response = syncResponseBuffer.getNextResponse();

		while (response != null) {
			try {
				SyncServiceResponseContainer responseContainer = restServicesRegister
						.getAsyncResponse(response.getTaskId());
				String info;
				if (responseContainer == null) {
					logger.warn("SsmsSyncService : Response container not found : {}", response);
					break;
				}

				responseContainer.setResponse(response);

				synchronized (responseContainer) {
					responseContainer.notify();
				}

				if (response.getResultCode() == SyncServiceResultCodes.OK
						|| response.getResultCode() == SyncServiceResultCodes.CREATED) {
					info = RESPONSE_SUCCESS;

					logger.debug("{}{} {}", info, COLON , response);

					syncServicesMonitor.incTaskSuccessCounter(response.getTaskName());
					syncServicesMonitor.incTotalNoOfResponseSuccess();
				} else {
					info = RESPONSE_ERROR;
					logger.warn("{}{} {}", info, COLON, response);
					syncServicesMonitor.incTaskErrorCounter(response.getTaskName());
					syncServicesMonitor.incTotalNoOfResponseError();
				}
				if (traceManager.isTracingEnable()) {
					traceManager.putAttribute(Constants.TRACING_RESPONSE_RESULT, getAttributeValue(info));
					traceManager.putAttribute(Constants.TRACING_RESPONSE_TASK_NAME,
							getAttributeValue(response.getTaskName()));
					traceManager.putAttribute(Constants.TRACING_RESPONSE_TASK_ID,
							getAttributeValue(response.getTaskId()));
					traceManager.putAttribute(Constants.TRACING_RESPONSE_RESOURCE_ID,
							getAttributeValue(response.getResourceId()));
					traceManager.putAttribute(Constants.TRACING_RESPONSE_RESULT_CODE,
							getAttributeValue(response.getResultCode()));
					traceManager.putAttribute(Constants.TRACING_RESPONSE_MESSAGE,
							getAttributeValue(response.getMessage()));
				}
				response = syncResponseBuffer.getNextResponse();
			} catch (Exception e) {
				String errMgs = "Error, executing Sync Service Response Consumer";
				traceManager.setStatus(Status.INTERNAL);
				traceManager.addAnnotation("ERROR:" + errMgs);
				throw e;
			}
		}
	}

	@Override
	protected void afterShutDown() {
		SyncServiceResponse response = syncResponseBuffer.getNextResponse();
		while (response != null) {
			response = syncResponseBuffer.getNextResponse();
		}
		syncResponseBuffer.destroySyncServiceResponseBuffer();

		syncResponseBuffer = null;
		super.afterShutDown();
	}
}
