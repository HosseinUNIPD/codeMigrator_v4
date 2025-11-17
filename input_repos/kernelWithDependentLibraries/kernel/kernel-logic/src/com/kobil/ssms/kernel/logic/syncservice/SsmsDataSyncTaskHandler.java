package com.kobil.ssms.kernel.logic.syncservice;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.util.LinkedList;
import java.util.Queue;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;
import javax.annotation.PostConstruct;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceResponse;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.AddressBookSettings;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.UriUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Status;

/**
 * 
 * @author Tarana Desai
 *
 */
public abstract class SsmsDataSyncTaskHandler<T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> {

	private static final String SYNC_SUCCESS = "SyncTaskProcess success ";

	private static final String SYNC_ERROR = "SyncTaskProcess error, ";

	private static final Logger LOGGER = LogManager.getLogger(SsmsDataSyncTaskHandler.class);

	private static final String INVALID_ACTION = "Error, Invalid Action ";
	
	private static final String INTERNAL_SERVER_ERROR = "Internal Server Error.";
	
	protected static final String OP_ADD = "op=add";
	
	protected static final String OP_REMOVE = "op=remove";

	@Inject
	@Named("kernelSettings")
	protected KernelSettings kernelSettings; 

	protected Queue<ServerData> servers;
	protected AddressBookSettings addressBookSettings;
	
	@Inject
	TraceManager traceManager;

	@PostConstruct
	public void init() {
		AddressBookSettings newSettings = AddressBookSettings.from(kernelSettings);

		if (newSettings.equals(this.addressBookSettings)) {
			return;
		}

		this.addressBookSettings = newSettings;
		this.servers = addressBookSettings.getUrlList()
				.stream()
				.map(url ->
						new ServerData(0,
							encodeAbsUrl(url),
							newSettings.getTimeoutConnect(),
							newSettings.getTimeoutRead(),
							newSettings.getCertificateIgnore()))
				.collect(Collectors.toCollection(LinkedList::new));
	}

	@Inject
	protected SsmsSyncServiceResponseBuffer responseBuffer;

	@Inject
	protected AddressBookClient addressBookClient;

	@Inject
	protected TenantContext tenantCtx;

	public void listenKernelSettings(@Observes KernelSettings kernelSettings) {
		init();
	}

	public abstract String getNamespace();
	
	/**
	 * "PUT" means add or overwrite resource at SSMS storage.
	 * 
	 */
	public abstract void putAtSsms(T task) throws SyncServiceException;
	
	/**
	 * "POST" means add or update resource at SSMS storage.
	 * 
	 */
	public abstract void postAtSsms(T task) throws SyncServiceException;

	/**
	 * "DELETE" resource from SSMS storage.
	 * 
	 */
	public abstract void deleteFromSsms(T task) throws SyncServiceException;

	/**
	 * "PUT" means add or overwrite resource at Address Book Server.
	 *
	 */
	public abstract AddressBookResponse putAtABS(T task) throws SyncServiceException;

	/**
	 * "POST" means add resource at Address Book Server.
	 * 
	 */
	public abstract AddressBookResponse postAddAtABS(T task) throws SyncServiceException;
	
	/**
	 * "POST" means remove resource at Address Book Server.
	 * 
	 */
	public abstract AddressBookResponse postRemoveAtABS(T task) throws SyncServiceException;

	/**
	 * "GET" resource from Address Book Server.
	 * 
	 */
	public abstract AddressBookResponse getFromABS(T task) throws SyncServiceException;

	/**
	 * "DELETE" resource from Address Book Server.
	 * 
	 */
	public abstract AddressBookResponse deleteFromABS(T task) throws SyncServiceException;
	
	/**
	 * Checks the exception error code and throw it higher or returns a flag about skipping ABS synchronization.
	 * The method can be overwritten in extended classes 
	 * 
	 */
	public boolean isABSSyncNeedToSkip(T task, SyncServiceException ex) throws SyncServiceException {
		//if the user does not exist in SSMS, ABS Sync should try to delete user from ABS
		if (SyncServiceResultCodes.NOT_FOUND != ex.getErrorCode()) {
			throw ex;
		}
		return false;
	}
	
	/**
	 * This method execute task at SSMS and Address Book Server. If
	 * execution at SSMS fails, it will not execute task at Address
	 * Book Server.
	 * 
	 * @param task
	 */
	public void executeTask(T task) {
		this.executeTaskInSync(task);
	}
	
    public boolean asynchAbs(T task) {
        return executeAtABS(task).booleanValue();
    }

	private void executeTaskInSync(T task) {
		long startTime = System.currentTimeMillis();
		long startSSMSSync = 0;
		long endSSMSSync = 0;
		long startAbsSync = 0;
		long endAbsSync = 0;
		try {
			try {

				tenantCtx.initTenantByTenantLoginId(task.getTenantId());

				boolean isSuccessSyncAbs = false;
				Scope synchAtSSMS = traceManager.startScopedSpan("Execute at SSMS");
				
				try {
					switch (task.getAction()) {
						case PUT:
							startSSMSSync = System.currentTimeMillis();
							this.putAtSsms(task);
							endSSMSSync = System.currentTimeMillis();
							break;

						case POST_ADD_UPDATE_RESOURCE_DATA:
						case POST_REMOVE_RESOURCE_DATA:
							startSSMSSync = System.currentTimeMillis();
							this.postAtSsms(task);
							endSSMSSync = System.currentTimeMillis();

							break;

						case DELETE:
							startSSMSSync = System.currentTimeMillis();
							try {
								deleteFromSsms(task);
							} catch (SyncServiceException e) {
								//if the user is not exist at SSMS, ABS Sync must try to delete user from ABS
								if (e.getErrorCode() != SyncServiceResultCodes.NOT_FOUND) {
									throw e;
								}
							}
							endSSMSSync = System.currentTimeMillis();

							break;

						case GET:
							startSSMSSync = System.currentTimeMillis();
							Boolean success = executeAtABS(task);
							endSSMSSync = System.currentTimeMillis();
							LOGGER.debug("GET from ABS finished after " + (endSSMSSync - startSSMSSync) + "ms; success=" + success);
							if (success) {
								this.sendSuccessResponse(task, SyncServiceResultCodes.OK);
							} else {
								if (task.getResponseBody() != null && task.getResponseBody().isEmpty() == false) {
									this.sendErrorResponse(task, SyncServiceResultCodes.NOT_FOUND, null, task.getResponseBody());
								} else {
									this.sendErrorResponse(task, SyncServiceResultCodes.INTERNAL_SERVER_ERROR, null, INTERNAL_SERVER_ERROR);
								}
							}
		
							return;
							
						default:
							throw new SyncServiceException(SyncServiceResultCodes.INVALID_DATA, INVALID_ACTION);
					}
					LOGGER.debug(task.getAction().name() + " at ABS finished after " + (endSSMSSync - startSSMSSync) + "ms");
				} finally {
					synchAtSSMS.close();
				}
				
				startAbsSync = System.currentTimeMillis();
				LOGGER.debug("startAbsSync=" + startAbsSync);
				isSuccessSyncAbs = asynchAbs(task);
				endAbsSync = System.currentTimeMillis();
				LOGGER.debug("endAbsSync=" + endAbsSync + "; isSuccessSyncAbs=" + isSuccessSyncAbs);

				if (isSuccessSyncAbs) {
					this.sendSuccessResponse(task, SsmsDataSyncAction.PUT == task.getAction() ?  SyncServiceResultCodes.CREATED : SyncServiceResultCodes.OK);
				} else {
					this.sendErrorResponse(task, SyncServiceResultCodes.INTERNAL_SERVER_ERROR, null, INTERNAL_SERVER_ERROR);
				}
				
			} catch (SyncServiceException e) {
				switch ((SyncServiceResultCodes) e.getErrorCode()) {
				case INVALID_DATA:
					this.sendErrorResponse(task, SyncServiceResultCodes.INVALID_DATA, e, e.getMessage());
					break;
				case NOT_FOUND:
					this.sendErrorResponse(task, SyncServiceResultCodes.NOT_FOUND, e, e.getMessage());
					break;
				default:
					this.sendErrorResponse(task, SyncServiceResultCodes.INTERNAL_SERVER_ERROR, e, INTERNAL_SERVER_ERROR);
					break;
				}
			} catch (KernelTenantException e) {
				this.sendErrorResponse(task, SyncServiceResultCodes.INVALID_DATA, e, e.getMessage());
			} catch (Exception e) {
				this.sendErrorResponse(task, SyncServiceResultCodes.INTERNAL_SERVER_ERROR, e, INTERNAL_SERVER_ERROR);
			}
		} catch (Exception e) {
			LOGGER.warn("Error, Sending Error Response.", e);
		} finally {
			long totalExecutionTimeInSec = (System.currentTimeMillis() - startTime) / 1000; // sec
			
			if (totalExecutionTimeInSec > SyncServiceUtils.SYNC_RESPONSE_WAIT_TIME) {
				LOGGER.warn(String.format(
						"Exceed Total Sync Execution Time : %s, Execution At SSMS : %s, Execution at ABSv3 : %s, Task : %s",
						totalExecutionTimeInSec, (endSSMSSync - startSSMSSync) / 1000,
						(endAbsSync - startAbsSync) / 1000, task.toString()));
			}
		}
	}

	private Boolean executeAtABS(T task) {
		Boolean result = false;
		
		Scope scope = traceManager.startScopedSpanWithExplicitParent("Execute At ABS", task.getCurrentSpan());
		
		try {
			AddressBookResponse absResponse = null;
			LOGGER.debug(() -> "before " + task.getAction() + " at ABS: " + System.currentTimeMillis());
			switch (task.getAction()) {
			case PUT:
				absResponse = this.putAtABS(task);
				break;
			case POST_ADD_UPDATE_RESOURCE_DATA:
				absResponse = this.postAddAtABS(task);
				break;
			case POST_REMOVE_RESOURCE_DATA:	
				absResponse = this.postRemoveAtABS(task);
				break;
			case DELETE:
				absResponse = this.deleteFromABS(task);
				break;
			case GET:
				absResponse = this.getFromABS(task);
				if (absResponse != null) {
                    task.setResponseBody(absResponse.getMessage());
                }
				break;
			default:
				LOGGER.warn("ABSv3 Sync error: Invalid Action for task " + task.toString());
				return false;
			}

			LOGGER.debug(() -> "after " + task.getAction() + " at ABS: " + System.currentTimeMillis());
			if(absResponse == null) { // Hystrix Command and all fallbacks failed
				result = false;
                LOGGER.warn("ABSv3 Sync failed for task " + task.toString());
			} else if(absResponse.getResponseStatus() >= 200 && absResponse.getResponseStatus() <= 299) {
				result = true;
				LOGGER.debug(() -> "ABSv3 success: " + task.toString());
			} else if (task.getAction() == SsmsDataSyncAction.DELETE && absResponse.getResponseStatus() == HttpServletResponse.SC_NOT_FOUND) {
				//return success result if user was already deleted from ABS
				result = true;
				LOGGER.debug(() -> "ABSv3 data not found: " + task.toString());
			} else if (task.getAction() == SsmsDataSyncAction.GET && absResponse.getResponseStatus() == HttpServletResponse.SC_NOT_FOUND) {
				task.setResponseBody("ABSv3 data not found: " + task.toString());
			} else {
				LOGGER.warn(String.format("ABSv3 Sync failed for task [%s], Status [%s], Response [%s]",
						task.toString(), absResponse.getResponseStatus(), absResponse.getMessage()));
			}
		} catch (Exception e) {
			LOGGER.warn("ABSv3 Sync error: " + task.toString(), e);
		} finally {
			scope.close();
		}
		return result;
	}
	
	protected void sendSuccessResponse(T task, SyncServiceResultCodes resultCode) throws SyncServiceException {
		sendResponse(task, resultCode, true, null, null);
	}	
	
	protected void sendErrorResponse(T task, SyncServiceResultCodes resultCode,
			Exception e, @Nonnull String errorMessage) throws SyncServiceException {
		sendResponse(task, resultCode, false, e, errorMessage);
	}	

	private void sendResponse(T task, SyncServiceResultCodes resultCode, boolean isSuccess,
			Exception e, String errorMessage) throws SyncServiceException {

		errorMessage = ((errorMessage == null)? StringUtils.EMPTY : errorMessage);
		
		if (task.isWaitingForResponse()) {

			String message = null;

			if (isSuccess) {
				LOGGER.debug(() -> SYNC_SUCCESS + task.toString());
				message = SYNC_SUCCESS;
			} else {
				traceManager.setStatus(convertToTraceStatus(resultCode));
				traceManager.addAnnotation(SYNC_ERROR + errorMessage);
				message = SYNC_ERROR + errorMessage;
				LOGGER.warn(message + " (" + resultCode + "): " + task.toString(), e);
			}

			SyncServiceResponse response = new SyncServiceResponse(task.getTaskId(), task.getTaskName(),
					task.getResourceId(), resultCode, message);
			traceManager.addAnnotation(message);

			responseBuffer.enqueueResponse(response);

		} else {
			if (isSuccess) {
				LOGGER.debug(() -> SYNC_SUCCESS + task.toString());
				traceManager.addAnnotation("SyncTaskProcess success");
			} else {
				traceManager.setStatus(convertToTraceStatus(resultCode));
				traceManager.addAnnotation(SYNC_ERROR + errorMessage);
				LOGGER.warn(SYNC_ERROR + task.toString(), e);
				SyncServiceLogger.writeToLog(task);
			}
		}
	}

	private Status convertToTraceStatus(@Nonnull SyncServiceResultCodes resultCode) {
		switch (resultCode) {
		case OK:
		case CREATED:
			return Status.OK;
		case INVALID_DATA:
			return Status.INVALID_ARGUMENT;
		case NOT_FOUND:
			return Status.NOT_FOUND;
		case SERVICE_UNAVAILABLE:
			return Status.UNAVAILABLE;
		default:
			return Status.INTERNAL;
		}
	}

	private String encodeAbsUrl (String url) {
		try {
			return UriUtils.encode(url);
		} catch (URISyntaxException | MalformedURLException e) {
			LOGGER.warn("ABS server URL encoding error: " + e.getMessage());
			return url;
		}
	}

	public void setKernelSettings(KernelSettings kernelSettings) {
		this.kernelSettings = kernelSettings;
	}
}
