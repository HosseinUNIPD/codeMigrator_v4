package com.kobil.ssms.kernel.logic.syncservice;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.event.Deleted;
import com.kobil.ssms.kernel.logic.event.SsmsUser;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.UserDataSyncLogicTask;
import com.kobil.ssms.kernel.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;

import io.opencensus.common.Scope;
import io.opencensus.trace.Status;

/**
 * This class is used to enqueue task for synchronization between SSMS and address book server.
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class SsmsSyncServiceInvokerLogic {
	
	protected static final Logger logger = Logger.getLogger(SsmsSyncServiceInvokerLogic.class);
	
	private static final String TRACING_TENANT_ID = "ksTid";
	private static final String TRACING_USER_ID = "userId";
	private static final String TRACING_USER_LOGIN_ID = "userLoginId";
	
	private static final String TRACING_REQUEST_ANNOTATION = "AST-Service request";
	
	@Inject
	protected SsmsSyncServiceBuffer ssmsSyncServiceBuffer;

	@Inject
	protected TraceManager traceManager;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;


	/**
	 * This method enqueues ABS synchronization task to processing queue.
	 * 
	 * @param task
	 * @return
	 */
	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> boolean enqueueTask(T task) {
		try {
			ssmsSyncServiceBuffer.enqueueTask(task);
			return true;
		} catch (SyncServiceException e) {
			logger.warn("SyncTaskEnqueued error: " + task.toString(), e);
			SyncServiceLogger.writeToLog(task);
			traceManager.setStatus(Status.INTERNAL);
			traceManager.addAnnotation("SyncTaskEnqueued error: " + e.getMessage());
			if (task.getRootScope() != null) {
				task.getRootScope().close();
			}

			return false;
		}
	}
	
	/**
	 * This method observes the deletion of user event and synchronizes the this
	 * information to ABS by enqueue it into the processing queue.
	 * 
	 * @param deletedUser
	 * @return
	 */
	public boolean enqueueRemoveUserSyncTask(@Observes @Deleted SsmsUser deletedUser) {

		Scope scope = traceManager.startScopedSpan("ABS sync:enqueueRemoveUserSyncTask");
		
		traceManager.addAnnotation(() -> TRACING_REQUEST_ANNOTATION,
				() -> new TraceAttributesBuilder().withPrefix(Constants.TRACING_SYNC_PREFIX)
						.add(TRACING_TENANT_ID, deletedUser.getTenantId()).add(TRACING_USER_ID, deletedUser.getUserId())
						.add(TRACING_USER_LOGIN_ID, deletedUser.getUserLoginId()).build());

		if (!kernelSettings.isABSSyncEnable()) {

			if (logger.isDebugEnabled()) {
				logger.warn(SyncServiceUtils.CANT_ENQUEUE_TASK_ABS_DISABLED_MSG);
			}
			traceManager.setStatus(Status.UNAVAILABLE);
			traceManager.addAnnotation(SyncServiceUtils.CANT_ENQUEUE_TASK_ABS_DISABLED_MSG);
			scope.close();
			return false;
		}

		String taskId = SyncServiceUtils.getUniqueId();

		UserDataSyncLogicTask task = new UserDataSyncLogicTask(SsmsDataSyncAction.DELETE, taskId,
				deletedUser.getTenantId(), deletedUser.getUserLoginId());
		task.setRootScope(scope);

		boolean isEnqueued = this.enqueueTask(task);

		if (isEnqueued && logger.isTraceEnabled()) {
			logger.trace(String.format("Enqueued user for deletion [userId: %s] ", deletedUser.getUserLoginId()));
		}

		return isEnqueued;
	}
}
