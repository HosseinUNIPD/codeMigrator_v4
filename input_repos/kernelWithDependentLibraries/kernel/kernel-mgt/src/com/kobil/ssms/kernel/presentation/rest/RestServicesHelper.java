package com.kobil.ssms.kernel.presentation.rest;

import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.RestErrorResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceResponseContainer;
import com.kobil.ssms.kernel.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;

import io.opencensus.trace.AttributeValue;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class RestServicesHelper {
	
	private static final Logger logger = Logger.getLogger(RestServicesHelper.class);

	private static final String TRACING_RESULT_CODE = "resultCode";
	private static final String TRACING_DETAILS = "details";
	private static final String TRACING_RESPONSE_BODY = "responseBody";

	@Inject
	protected SsmsSyncServiceBuffer ssmsSyncServiceBuffer;
	
	@Inject
	protected SyncServiceRegister restServicesRegister;
	
	@Inject
	protected SyncServicesMonitor syncServicesMonitor;

	@Inject
	protected TraceManager traceManager;

	/**
	 * generate rest response and provide sufficient logs.
	 * 
	 * @param methodName
	 * @param responseStatus
	 * @param errorCode
	 * @param errorDescription
	 * @param exception
	 * @return the corresponding {@code WebApplicationException}
	 */
	public WebApplicationException generateErrorMessageAndLog(String methodName, Status responseStatus, RestServicesErrorCode errorCode,
			String errorDescription, Exception exception) {

		if (exception != null) {
			logger.warn(methodName + RestConstants.MESSAGE + errorDescription, exception);
		} else {
			logger.warn(methodName + RestConstants.MESSAGE + errorDescription);
		}

		traceManager.addAnnotation("ERROR: " + methodName + RestConstants.MESSAGE + errorDescription);

		ResponseBuilder responseBuilder = Response.status(responseStatus);

		responseBuilder.entity(new RestErrorResponse(errorCode, errorDescription));
		
		switch (errorCode) {
		case REQUEST_TIMEOUT:
			syncServicesMonitor.incTotalNoOfOprationTimeout();
			break;

		default:
			syncServicesMonitor.incTotalNoOfResponseError();
			break;
		}

		return new WebApplicationException(responseBuilder.build());
	}
	
	/**
	 * Register and enqueue task.
	 * 
	 * @param task
	 * @return the response object
	 */
	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> Response registerAndEnqueueTask(T task) {

		try {

			SyncServiceResponseContainer responseContainer = new SyncServiceResponseContainer();
	
			restServicesRegister.add(task.getTaskId(), responseContainer);
	
			ssmsSyncServiceBuffer.enqueueTask(task);
			
			synchronized (responseContainer) {
				try {
					if(logger.isDebugEnabled()) {
						logger.debug("start waiting " + SyncServiceUtils.SYNC_RESPONSE_WAIT_TIME + " seconds for " + task.toString());
					}
					responseContainer.wait(SyncServiceUtils.SYNC_RESPONSE_WAIT_TIME);
				} catch (InterruptedException e) {
					logger.warn("SyncTaskWait error: Interrupted, " + task.toString(), e);
					
					throw generateErrorMessageAndLog("SyncResponseSent error:" + task.toString(), Status.INTERNAL_SERVER_ERROR,
							RestServicesErrorCode.GENERAL_ERROR, RestConstants.WAIT_INTRRUPTED_ERROR_MSG, e);
				}
			}

			if(responseContainer.getResponse() == null) {
				logger.info("responseContainer.getResponse() is null for " + task.toString());
				
				throw generateErrorMessageAndLog("SyncResponseSent error:" + task.toString(), Status.INTERNAL_SERVER_ERROR,
						RestServicesErrorCode.REQUEST_TIMEOUT, RestConstants.OPERATION_TIMEOUT_ERROR_MSG, null);
				
			} else {
				SyncServiceResponse response = responseContainer.getResponse();
				SyncServiceResultCodes resultCode = response.getResultCode();
				if(logger.isDebugEnabled()) {
					logger.debug("SyncResponseSent status=" + resultCode.name() + " for " + task.toString());
				}

				ResponseBuilder responseBuilder = null;
				switch (resultCode) {
				case OK: {
					responseBuilder = Response.status(Status.OK);
					if (task.getAction().equals(SsmsDataSyncAction.GET)) {
						responseBuilder.entity(task.getResponseBody());
					}
				}
					break;
				case CREATED:
					responseBuilder = Response.status(Status.CREATED);
					break;
				case NOT_FOUND:
					responseBuilder = Response.status(Status.NOT_FOUND);
					responseBuilder.entity(new RestErrorResponse(RestServicesErrorCode.NOT_FOUND, response.getMessage()));
					break;
				case INVALID_DATA:
					responseBuilder = Response.status(Status.BAD_REQUEST);
					responseBuilder.entity(new RestErrorResponse(RestServicesErrorCode.INVALID_DATA, response.getMessage()));
					break;
				default:
					responseBuilder = Response.status(Status.INTERNAL_SERVER_ERROR);
					responseBuilder.entity(new RestErrorResponse(RestServicesErrorCode.GENERAL_ERROR, response.getMessage()));
					break;
				}
				traceManager.addAnnotation(() -> RestConstants.TRACING_RESPONSE_ANNOTATION, () -> createResponseAttributes(
						resultCode, response.getMessage(), task.getResponseBody()));
				return responseBuilder.build();
			}	
			
		} catch (SyncServiceException e) {

			switch ((SyncServiceResultCodes) e.getErrorCode()) {
			case SERVICE_UNAVAILABLE:
				throw generateErrorMessageAndLog("SyncEnqueueTask error:" + task.toString(), Status.SERVICE_UNAVAILABLE,
						RestServicesErrorCode.SERVICE_UNAVAILABLE, RestConstants.SERVICE_UNAVAILABLE_ERROR_MSG, e);
			case ABS_SYNC_NOT_ENABLED:
				throw generateErrorMessageAndLog("SyncService error:" + task.toString(), Status.INTERNAL_SERVER_ERROR,
						RestServicesErrorCode.GENERAL_ERROR, e.getMessage(), e);
			default:
				throw generateErrorMessageAndLog("SyncService error:" + task.toString(), Status.INTERNAL_SERVER_ERROR,
						RestServicesErrorCode.GENERAL_ERROR, RestConstants.GENERAL_ERROR_MSG, e);
			}
		}
	}

	private static Map<String, AttributeValue> createResponseAttributes(SyncServiceResultCodes resultCode, String message, String responseBody) {
		TraceAttributesBuilder traceAttributesBuilder = new TraceAttributesBuilder()
				.withPrefix(RestConstants.TRACING_RESPONSE_PREFIX);

		if (resultCode != null) {
			traceAttributesBuilder.add(TRACING_RESULT_CODE, resultCode.toString());
		}
		if (StringUtils.isNotBlank(message)) {
			traceAttributesBuilder.add(TRACING_DETAILS, message);
		}
		if (StringUtils.isNotBlank(responseBody)) {
			traceAttributesBuilder.add(TRACING_RESPONSE_BODY, responseBody);
		}

		return traceAttributesBuilder.build();
	}
}