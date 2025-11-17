package com.kobil.ssms.kernel.logic.syncservice.user;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations;
/**
 * 
 * @author Tarana Desai
 *
 */
public class UserAffiliationsSyncTask extends SsmsDataSyncTask<UserAffiliationsSyncTaskHandler, UserAffiliationsSyncTask> {
	
	public static final String RESOURCE_NAME = "User Affiliations";
	
	private UserAffiliations affiliations;

	public UserAffiliationsSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
	}
	
	public UserAffiliationsSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, UserAffiliations userAffiliationsDto) {
		this(action, taskId, tenantId, resourceId);
		this.affiliations = userAffiliationsDto;
	}

	@Override
	public Class<UserAffiliationsSyncTaskHandler> getTaskHandlerClass() {
		return UserAffiliationsSyncTaskHandler.class;
	}
	
	public UserAffiliations getAffiliations() {
		return affiliations;
	}
}
