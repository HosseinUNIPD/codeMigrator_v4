package com.kobil.ssms.kernel.logic.syncservice.user;

import java.util.Map;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;

/**
 * 
 * @author Tarana Desai
 *
 */
public class UserAttributesSyncTask extends SsmsDataSyncTask<UserAttributesSyncTaskHandler, UserAttributesSyncTask> {
	
	public static final String RESOURCE_NAME = "User Attributes";

	// TODO: Remove this variable as SSMS can set only "static Attributes"
	private String attributeType;

	private Map<String, String> attributes;

	public UserAttributesSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, String attributeType) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
		this.attributeType = attributeType;
	}

	public UserAttributesSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId, String attributeType, Map<String, String> attributes) {
		super(action, taskId, tenantId, resourceId, RESOURCE_NAME);
		this.attributeType = attributeType;
		this.attributes = attributes;
	}
	
	@Override
	public Class<UserAttributesSyncTaskHandler> getTaskHandlerClass() {
		return UserAttributesSyncTaskHandler.class;
	}

	public String getAttributeType() {
		return attributeType;
	}

//	public RestRequestData getRequestData() {
//		return requestData;
//	}
	
	public Map<String, String> getUserAttributes() {
		return attributes;
	}

}
