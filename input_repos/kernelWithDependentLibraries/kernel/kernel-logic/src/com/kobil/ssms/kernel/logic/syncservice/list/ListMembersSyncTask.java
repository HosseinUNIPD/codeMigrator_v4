package com.kobil.ssms.kernel.logic.syncservice.list;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;

import java.util.List;

/**
 * 
 * @author Dmitro Yakovenko
 *
 */
public class ListMembersSyncTask extends SsmsDataSyncTask<ListMembersSyncTaskHandler, ListMembersSyncTask> {
	
	public static final String RESOURCE_NAME = "List Members";
	
	private List<UserID> members;
	
	public ListMembersSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
	}

	public ListMembersSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, List<UserID> members) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
		this.members = members;
	}

	@Override
	public Class<ListMembersSyncTaskHandler> getTaskHandlerClass() {
		return ListMembersSyncTaskHandler.class;
	}
	
	public List<UserID> getMembers() {
		return members;
	}

}