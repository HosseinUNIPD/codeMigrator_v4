package com.kobil.ssms.kernel.logic.syncservice.list;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListData;

public class ListDataSyncTask extends SsmsDataSyncTask<ListDataSyncTaskHandler, ListDataSyncTask> {
	
	public static final String RESOURCE_NAME = "List";

	private boolean isUserNamespace;
	private ListData listData;

	public ListDataSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
	}

	public ListDataSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, ListData listData) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
		this.listData = listData;
	}

	@Override
	public Class<ListDataSyncTaskHandler> getTaskHandlerClass() {
		return ListDataSyncTaskHandler.class;
	}

	public boolean isUserNamespace() {
		return isUserNamespace;
	}

	public void setUserNamespace(boolean userNamespace) {
		isUserNamespace = userNamespace;
	}

	public ListData getListData() {
		return listData;
	}
}