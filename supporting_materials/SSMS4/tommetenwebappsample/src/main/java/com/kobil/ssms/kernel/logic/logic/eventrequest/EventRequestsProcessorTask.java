package com.kobil.ssms.kernel.logic.logic.eventrequest;

import java.util.List;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.logic.task.IntervalSsmsTask;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.logic.util.TracingUtils;

import io.opencensus.trace.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * @author emil
 *
 */
public class EventRequestsProcessorTask extends IntervalSsmsTask {
	
	private static Logger logger = LogManager.getLogger(EventRequestsProcessorTask.class);
	
	public static final String TASK_NAME = EventRequestsProcessorTask.class.getSimpleName();
	private static final String USER_SESSION_COMMON_NAME = "EVENT_REQUESTS_PROCESSOR_TASK";
	private static final int EVENT_REQUESTS_EXPIRATION_PERIOD_DAYS = 30;
	
	public EventRequestsProcessorTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), TASK_NAME, null);
	}
	
	public void setUserSession() {
		UserSession userSession = CDIUtils.getReference(UserSession.class);
		KernelRoleLogic kernelRoleLogic = CDIUtils.getReference(KernelRoleLogic.class);
		
		if (userSession.getCommonName() == null || userSession.getCommonName().isEmpty()) {
			userSession.setCommonName(USER_SESSION_COMMON_NAME);
		}
		if(userSession.getRole() == null) {
			KernelRole role = kernelRoleLogic.getKernelRoles(KernelRoles.SUPER_ADMIN, true, true).get(0);
			userSession.setRole(role);
		}	
	}

	@Override
	public void execute() {
		logger.info("TODO out POC-JGROUPS");
//		KernelCommunicationLogicAbstract kernelCommunicationLogic = CDIUtils
//				.getReference(KernelCommunicationLogicAbstract.class);
		String info;
//		if (!kernelCommunicationLogic.isMaster()) {
//			info = "The job 'EventRequestsProcessorTask' is not processed, because this SSMS is not master.";
//			if (logger.isTraceEnabled()) {
//				logger.trace(info);
//			}
//			traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(info));
//			return;
//		}
		
		setUserSession();
		
		try {
			EventRequestLogic eventRequestLogic = CDIUtils.getReference(EventRequestLogic.class);
			List<KernelEventRequest> oldEvents = eventRequestLogic.getEventsOlderThanDays(
					EVENT_REQUESTS_EXPIRATION_PERIOD_DAYS, EventRequestStatus.WAITING, EventRequestStatus.REJECTED);
			
			int successful = 0;
			int failed = 0;
			
			if(CollectionUtils.isNotEmpty(oldEvents)) {
				for(KernelEventRequest kernelEventRequest : oldEvents) {
					try {
						eventRequestLogic.setExpired(kernelEventRequest);
						successful++;
					} catch (Exception e) {
						logger.error(String.format("Failed to set expired event request %s", kernelEventRequest.getId()), e);
						failed++;
					}
				}
				info = String.format("Successfully processed %d events; %d events failed during the job.", successful, failed);
				logger.info(info);
				traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(info));
				if(failed > 0) {
					traceManager.setStatus(Status.INTERNAL);
				}
			} else {
				info = "No events to mark as expired in DB";
				logger.info(info);
				traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(info));
			}
		} catch (Exception e) {
			String errMsg = "Error during EventRequestsProcessorTask running...";
			logger.error(errMsg, e);
			traceManager.setStatus(Status.INTERNAL);
			traceManager.putAttribute(Constants.TRACING_INFO_ATTR,
					TracingUtils.getStringAttributeValue(errMsg + " " + e.getMessage()));
		}
	}
}
