package com.kobil.ssms.kernel.logic.syncservice.response;

import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;

/**
 * 
 * @author Tarana Desai
 *
 */
public class SyncServiceResponse {
	
	private String taskId;
	
	private String taskName;
	
	private String resourceId;

	private SyncServiceResultCodes resultCode;    
	
	private String message;
	
	public SyncServiceResponse() {}
	
	public SyncServiceResponse(String taskId, String taskName, String resourceId, SyncServiceResultCodes resultCode, String message) {
		this.taskId = taskId;
		this.taskName = taskName;
		this.resourceId = resourceId;
		this.resultCode = resultCode;
		this.message = message;
	}
	
	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}

	public void setResultCode(SyncServiceResultCodes resultCode) {
		this.resultCode = resultCode;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getTaskId() {
		return taskId;
	}
	
	public String getTaskName() {
		return taskName;
	}
	
	public String getResourceId() {
		return resourceId;
	}

	public SyncServiceResultCodes getResultCode() {
		return resultCode;
	}

	public String getMessage() {
		return message;
	}
	
	@Override
	public String toString() {
		return "taskId=" + taskId + ", task=" + taskName + ", resourceId=" + resourceId + ", resultCode="
				+ resultCode.toString();
	}
}
