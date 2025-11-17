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
public class KernelGroupImportDataAssigningTask extends OneShotSsmsTask {

	private static final Logger LOGGER = LogManager.getLogger(KernelGroupImportDataAssigningTask.class);
	
	private static final String IMPORTED_MSG = "Imported Group Assignments";
	private static final String GROUP_IMPORT = "GROUP_IMPORT";
	
	private Map<String, KernelUserGroupAssignment> uploadedUsers;
	private String targetGroupName;
	private GroupImportEventListener groupImportEventListener;
	private GroupImportStatus groupImportStatus;
	
	// for auditing
	private String operatorName;
	private int roleId;
	private String ip;
	
	public KernelGroupImportDataAssigningTask(Map<String, KernelUserGroupAssignment> uploadedUsers,
			String targetGroupName, GroupImportStatus groupImportStatus,
			GroupImportEventListener groupImportEventListener, UUID currentTenantId, String operatorName, int roleId,
			String ip) {
		super(currentTenantId, GROUP_IMPORT, "");

		this.uploadedUsers = uploadedUsers;
		this.targetGroupName = targetGroupName;
		this.groupImportEventListener = groupImportEventListener;
		this.groupImportStatus = groupImportStatus;
		this.operatorName = operatorName;
		this.roleId = roleId;
		this.ip = ip;
	}

	@Override
	public void runTask() {
		KernelGroupLogic kernelGroupLogic = CDIUtils.getReference(KernelGroupLogic.class);
		try {
			kernelGroupLogic.importGroups(uploadedUsers, targetGroupName, groupImportStatus, groupImportEventListener, operatorName, roleId, ip);
			traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(IMPORTED_MSG));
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
		String infoMsg = "Group import failed (failure when assigning data).";
		traceManager.setStatus(status);
		LOGGER.error(infoMsg, ex);
		traceManager.putAttribute("Information", getAttributeValue(infoMsg));
		groupImportStatus.setStatus(Status.FAILED);
		groupImportStatus.setError(ex.getMessage());
		groupImportEventListener.updateProgress(groupImportStatus);
	}

}
