package com.kobil.ssms.kernel.logic.syncservice;

import com.kobil.ssms.kernel.logic.syncservice.user.UserSessionDto;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Span;
import io.opencensus.trace.Tracing;

/**
 * 
 * @author Tarana Desai
 *
 */
public abstract class SsmsDataSyncTask<T extends SsmsDataSyncTaskHandler<P, T>, P extends SsmsDataSyncTask<T, P>> {

	private SsmsDataSyncAction action;

	private String taskId;

	private String tenantId;

	private String resourceId;

	private String resourceName;

	private UserSessionDto userSession;
	
	private boolean waitingForResponse = true;

	private Span currentSpan;

	private Scope rootScope;

	private String responseBody;
	
	public SsmsDataSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId,
			String resourceName) {
		this.taskId = taskId;
		this.action = action;
		this.tenantId = tenantId;
		this.resourceId = resourceId; 
		this.resourceName = resourceName;
		// For unit test, there is no CDI/weld context
		try {
			this.currentSpan = CDIUtils.getReference(TraceManager.class).getCurrentSpan();
		} catch (RuntimeException e) {
			// CDI/weld context is not there
			this.currentSpan = Tracing.getTracer().getCurrentSpan();
		}
	}
	
	public SsmsDataSyncTask(SsmsDataSyncAction action, String taskId, String tenantId, String resourceId,
			String resourceName, boolean waitingForResponse) {
		this (action, taskId, tenantId, resourceId, resourceName);
		this.waitingForResponse = waitingForResponse;
	}
	
	public abstract Class<T> getTaskHandlerClass();

	public SsmsDataSyncAction getAction() {
		return action;
	}

	public String getTaskId() {
		return taskId;
	}
	

	public String getTaskName() {
		if (action != null && resourceName != null) {
			return action.name() + resourceName;
		} else {
			return "";
		}
	}

	public String getTenantId() {
		return tenantId;
	}

	public String getResourceId() {
		return resourceId;
	}

	public String getResourceName() {
		return resourceName;
	}

	public String toCSV() {
		StringBuilder sb = new StringBuilder(100);
		sb.append(this.action);
		sb.append(",");
		sb.append(this.resourceName);
		sb.append(",");
		appendWithQuotes(sb, tenantId.toString());
		sb.append(",");
		appendWithQuotes(sb, resourceId);
		sb.append(",");
		return sb.toString();
	}

	protected static void appendWithQuotes(StringBuilder builder, String text) {
		if (text != null) {
			builder.append("\"");

			String content = text;
			if (content.indexOf('"') != -1) {
				content = content.replaceAll("\"", "\"\"");
			}

			builder.append(content);
			builder.append("\"");
		}
	}

	public UserSessionDto getUserSession() {
		return userSession;
	}

	public void setUserSession(UserSessionDto userSession) {
		this.userSession = userSession;
	}
	
	public boolean isWaitingForResponse() {
		return waitingForResponse;
	}

	public Span getCurrentSpan() {
		return currentSpan;
	}

	public void setCurrentSpan(Span currentSpan) {
		this.currentSpan = currentSpan;
	}

	public Scope getRootScope() {
		return rootScope;
	}

	public void setRootScope(Scope rootScope) {
		this.rootScope = rootScope;
	}

	public String getResponseBody() {
		return responseBody;
	}

	public void setResponseBody(String responseBody) {
		this.responseBody = responseBody;
	}

	@Override
	public String toString() {
		return "method=" + action.toString().toLowerCase() + resourceName + ", tenantId=" + tenantId + ", resourceId=" + resourceId;
	}
}
