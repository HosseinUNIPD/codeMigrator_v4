package com.kobil.ssms.kernel.logic.logic.group;

import java.util.Map;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.logic.group.GroupImportStatus.Status;
import com.kobil.ssms.kernel.logic.logic.task.OneShotSsmsTask;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

/**
 * Thread class to perform push notification bulk sending in separate thread.
 * 
 * @author Roman Trenda
 *
 */
public class KernelGroupImportDataAnalysisTask extends OneShotSsmsTask {

	private static final Logger LOGGER = LogManager.getLogger(KernelGroupImportDataAnalysisTask.class);
	private static final String GROUP_IMPORT = "GROUP_IMPORT";
	
	Map<String, KernelUserGroupAssignment> uploadedUsers;
	String targetGroupName;
	boolean removeFromGroup;
	GroupImportEventListener groupImportEventListener;
	GroupImportStatus groupImportStatus;

	public KernelGroupImportDataAnalysisTask(Map<String, KernelUserGroupAssignment> uploadedUsers,
			String targetGroupName, boolean removeFromGroup, GroupImportStatus groupImportStatus,
			GroupImportEventListener groupImportEventListener, UUID currentTenantId) {
		super(currentTenantId, GROUP_IMPORT, "");

		this.uploadedUsers = uploadedUsers;
		this.targetGroupName = targetGroupName;
		this.removeFromGroup = removeFromGroup;
		this.groupImportEventListener = groupImportEventListener;
		this.groupImportStatus = groupImportStatus;
	}

	@Override
	public void runTask() {
		KernelGroupLogic kernelGroupLogic = CDIUtils.getReference(KernelGroupLogic.class);
		try {
			kernelGroupLogic.prepareImportGroupAssignment(uploadedUsers, targetGroupName, removeFromGroup,
					groupImportStatus, groupImportEventListener);
			traceManager.putAttribute(Constants.TRACING_UPLOADED_USERS, getAttributeValue(uploadedUsers.keySet()));
			traceManager.putAttribute(Constants.TRACING_GROUP_NAME, getAttributeValue(targetGroupName));
			traceManager.putAttribute(Constants.TRACING_IMPORT_STATUS, getAttributeValue(groupImportStatus));
		} catch (RuntimeException e) {
			processKGException(e, io.opencensus.trace.Status.ABORTED);
		} catch (Exception e) {
			processKGException(e, io.opencensus.trace.Status.INTERNAL);
		}
	}
	
	private void processKGException(Throwable ex, io.opencensus.trace.Status status) {
		// when we get an exception, we have to inform the calling process about this error
		String infoMsg = "Group import failed (failure when analysing data).";
		LOGGER.error(infoMsg, ex);
		traceManager.setStatus(status);
		traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(infoMsg));
		groupImportStatus.setStatus(Status.FAILED);
		groupImportStatus.setError(ex.getMessage());
		groupImportEventListener.updateProgress(groupImportStatus);
	}
	
}
