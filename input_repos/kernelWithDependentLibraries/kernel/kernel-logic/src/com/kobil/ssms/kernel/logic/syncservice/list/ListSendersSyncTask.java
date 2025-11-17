package com.kobil.ssms.kernel.logic.syncservice.list;

import java.util.List;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
/**
 * 
 * @author Kostiantyn Shcheniatskyi
 *
 */
public class ListSendersSyncTask extends SsmsDataSyncTask<ListSendersSyncTaskHandler, ListSendersSyncTask> {
	
	public static final String RESOURCE_NAME = "List Senders";
	private List<UserID> senders;

	public ListSendersSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
	}

	public ListSendersSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, List<UserID> listSenders) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
		this.senders = listSenders;
	}

	@Override
	public Class<ListSendersSyncTaskHandler> getTaskHandlerClass() {
		return ListSendersSyncTaskHandler.class;
	}
	
	public List<UserID> getSenders() {
		return senders;
	}
}