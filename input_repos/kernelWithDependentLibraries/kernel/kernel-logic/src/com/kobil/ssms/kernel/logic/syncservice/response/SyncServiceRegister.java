package com.kobil.ssms.kernel.logic.syncservice.response;

import java.util.concurrent.ConcurrentHashMap;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;

/**
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class SyncServiceRegister {

	private static Logger logger = Logger.getLogger(SyncServiceRegister.class);
	
	//private Map<String, AsyncResponse> asyncResponseMap = new HashMap<String, AsyncResponse>();
	
	private ConcurrentHashMap<String, SyncServiceResponseContainer> asyncResponseMap = new ConcurrentHashMap<>();
	
	@Inject
	SyncServicesMonitor syncServicesMonitor;
	
	public void add(final String taskId, final SyncServiceResponseContainer response) {
		asyncResponseMap.put(taskId, response);
	}
	
//	public void add(final String taskId, final AsyncResponse asyncResponse) {
//		
//		asyncResponse.setTimeoutHandler(new TimeoutHandler() {
//
//			@Override
//			public void handleTimeout(AsyncResponse asyncResponse) {
//				syncServicesMonitor.incTotalNoOfOprationTimeout();
//				
//				logger.warn("Task[" + taskId + "] time out.");
//				
//				RestErrorResponse restErrorResponse = new RestErrorResponse(RestServicesErrorCode.GENERAL_ERROR,
//						"Operation time out, but it might processed successfully at server.");
//				
//				asyncResponse.resume(Response.status(Response.Status.REQUEST_TIMEOUT).entity(restErrorResponse).build());
//
//			}
//		});
//		
//		asyncResponse.setTimeout(10, TimeUnit.SECONDS);
//		
//		asyncResponse.register(new ConnectionCallback() {
//			
//			@Override
//			public void onDisconnect(AsyncResponse disconnected) {
//				syncServicesMonitor.incTotalNoOfClientCloseConnection();
//				logger.warn("Connection to a client is closed or lost for taskId=" + taskId);
//			}
//		});
//		
//		asyncResponseMap.put(taskId, asyncResponse);
//	}
	
	public SyncServiceResponseContainer getAsyncResponse(String taskId) {
		return asyncResponseMap.remove(taskId);
	}
	
}
