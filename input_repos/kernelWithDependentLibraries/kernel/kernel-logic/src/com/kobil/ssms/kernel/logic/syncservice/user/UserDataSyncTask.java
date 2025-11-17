package com.kobil.ssms.kernel.logic.syncservice.user;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;

/**
 * 
 * @author Tarana Desai
 *
 */
public class UserDataSyncTask extends SsmsDataSyncTask<UserSyncTaskHandler, UserDataSyncTask> {
	
	public static final String RESOURCE_NAME = "User";

	private UserData userData;
	
	public UserDataSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
	}

	public UserDataSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, UserData userData) {
		this(action, taskId, tenantId, resourceId);
		this.userData = userData;
	}
	
	@Override
	public Class<UserSyncTaskHandler> getTaskHandlerClass() {
		return UserSyncTaskHandler.class;
	}

	public UserData getUserData() {
		return userData;
	}
}
