package com.kobil.ssms.kernel.logic.syncservice.list;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;

import java.util.List;

public class ListAccessorsSyncTask extends SsmsDataSyncTask<ListAccessorsSyncTaskHandler, ListAccessorsSyncTask> {
    public static final String RESOURCE_NAME = "List Accessors";

    private List<UserID> accessors;

    public ListAccessorsSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId) {
        super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
    }

    public ListAccessorsSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, List<UserID> accessors) {
        super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
        this.accessors = accessors;
    }

    @Override
    public Class<ListAccessorsSyncTaskHandler> getTaskHandlerClass() {
        return ListAccessorsSyncTaskHandler.class;
    }

    public List<UserID> getAccessors() {
        return accessors;
    }
}
