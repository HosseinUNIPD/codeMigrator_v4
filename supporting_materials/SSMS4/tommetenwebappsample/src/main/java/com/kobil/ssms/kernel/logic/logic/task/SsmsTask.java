package com.kobil.ssms.kernel.logic.logic.task;

import java.util.UUID;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.logic.util.TracingUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.logic.weld.WeldSessionContext;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;

import io.opencensus.common.Scope;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Span;
import io.opencensus.trace.Status;

/**
 * An abstract class represents Ssms task(thread).
 * please extensions of {@link SsmsTask}, dont extend {@link SsmsTask} by non-abstract classes
 *
 * @author Tarana Desai
 *
 */
public abstract class SsmsTask implements Runnable {

	private static final Logger logger = LogManager.getLogger(SsmsTask.class);

	protected static final String COLON = ":";
	
	protected UUID ksTenantId;
	private String groupName;
	private String name;
	private SsmsNodeType contextNodeType;
	private KernelRole kernelRole;
	private String commonName;
	private boolean singleExecutionTask = true;
	
	protected TraceManager traceManager;
	private Span parentSpan;
	
	public SsmsTask(UUID ksTenantId, String groupName) {
		this.ksTenantId = ksTenantId;
		this.groupName = groupName;
		this.traceManager = CDIUtils.getReference(TraceManager.class);

		contextNodeType = LoggerUtils.getContextNodeType();
		if (contextNodeType == null) {
			contextNodeType = SettingsProducer.getNodeType();
		}

		parentSpan = traceManager.getCurrentSpan();
	}
	
	public SsmsTask(UUID ksTenantId, String groupName, String name) {
		this(ksTenantId, groupName);
		this.name = name;
	}
	
	public SsmsTask(UUID ksTenantId, String groupName, String name, KernelRole kernelRole) {
		this(ksTenantId, groupName, name);
		this.kernelRole = kernelRole;
	}

	public SsmsTask(UUID ksTenantId, String groupName, String name, KernelRole kernelRole, String commonName) {
		this(ksTenantId, groupName, name, kernelRole);

		this.commonName = commonName;
	}

	public String getGroupName() {
		return groupName;
	}

	public String getName() {
		return name;
	}

	protected SsmsNodeType getContextNodeType() {
		return contextNodeType;
	}

	public abstract SsmsTaskExecutionType getSsmsTaskExecutionType();

	@Override
	public void run() {
		LoggerUtils.setMdcNodeType(contextNodeType);
		WeldRequestContext requestContext = null;
		WeldSessionContext sessionContext = null;
		Scope scope = null;

		try {
			Thread.currentThread().setName(getTaskName());

			requestContext = WeldContextUtils.activateRequestContext();
			sessionContext = WeldContextUtils.activateSessionContext();

			initTenant();

			if (singleExecutionTask) {
				scope = getAndStartMainTraceScopedSpan();
			}

			if (kernelRole != null) {
				UserSession userSession = CDIUtils.getReference(UserSession.class);
				userSession.setRole(kernelRole);
			}

			if (commonName != null && !commonName.isEmpty()) {
				UserSession userSession = CDIUtils.getReference(UserSession.class);
				userSession.setCommonName(commonName);
			}

			if (logger.isTraceEnabled()) {
				String logMsg = "trying to execute ssms task[" + Thread.currentThread().getName() + "]";
				traceManager.addAnnotation(logMsg);
				logger.trace(logMsg);
			}

			runTask();

			if (logger.isTraceEnabled()) {
				String logMsg = "Ssms task[" + Thread.currentThread().getName() + "] executed successfully.";
				traceManager.addAnnotation(logMsg);
				logger.trace(logMsg);
			}

		} catch (RuntimeException e) {
			processException(e, Status.ABORTED);
		} catch (Throwable e) {
			processException(e, Status.INTERNAL);
		} finally {
			try {
				WeldContextUtils.deactivateRequestContext(requestContext);
			} finally {
				WeldContextUtils.deactivateSessionContext(sessionContext);
			}
			if (scope != null) {
				scope.close();
			}
		}
	}

	protected abstract void runTask();

	protected AttributeValue getAttributeValue(String value) {
		return TracingUtils.getStringAttributeValue(value);
	}

	protected AttributeValue getAttributeValue(int value) {
		return AttributeValue.longAttributeValue(value);
	}

	protected AttributeValue getAttributeValue(Object value) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			return value == null ? AttributeValue.stringAttributeValue(Constants.TRACING_N_A)
					: AttributeValue.stringAttributeValue(mapper.writeValueAsString(value));
		} catch (JsonProcessingException ex) {
			String errMgs = "Attribute parsing error: " + ex.getMessage();
			LoggerUtils.logException(logger, Level.WARN, errMgs, ex);
			return getAttributeValue("");
		}
	}

	protected void setSingleExecutionTask(boolean singleExecutionTask) {
		this.singleExecutionTask = singleExecutionTask;
	}

	protected void setParentSpan(Span parentSpan) {
		this.parentSpan = parentSpan;
	}

	public String getTaskName() {
		String taskName = "";
		if (StringUtils.isNotEmpty(groupName)) {
			taskName = groupName;
			if (StringUtils.isNotEmpty(name)) {
				taskName += COLON + name;
			}
		} else if (StringUtils.isNotEmpty(name)) {
			taskName = name;
		}
		return taskName;
	}

	protected Scope getAndStartMainTraceScopedSpan() {
		if (!traceManager.isTracingEnable()) {
			return null;
		}

		Scope mainScopedSpan = traceManager.startScopedSpanWithExplicitParent(getTaskName(), parentSpan);
		traceManager.putAttribute(Constants.TRACING_TYPE_TAG, getAttributeValue("Background task"));
		traceManager.putAttribute(Constants.TRACING_BACKGROUND_TASK_PREFIX + "taskName", getAttributeValue(name));
		traceManager.putAttribute(Constants.TRACING_BACKGROUND_TASK_PREFIX + "groupName", getAttributeValue(groupName));
		traceManager.putAttribute(Constants.TRACING_BACKGROUND_TASK_PREFIX + "executionType", getAttributeValue(getSsmsTaskExecutionType()));

		if (contextNodeType != null) {
			traceManager.putAttribute(Constants.TRACING_BACKGROUND_TASK_PREFIX + "contextNodeType",
					getAttributeValue(contextNodeType.name()));
		}

		if (kernelRole != null) {
			traceManager.putAttribute(Constants.TRACING_BACKGROUND_TASK_PREFIX + "role",
					getAttributeValue(kernelRole.getRole()));
		}

		if (commonName != null && !commonName.isEmpty()) {
			traceManager.putAttribute(Constants.TRACING_BACKGROUND_TASK_PREFIX + "commonName",
					getAttributeValue(commonName));
		}

		return mainScopedSpan;
	}

	private void processException(Throwable ex, Status status) {
		String errMgs = "Error during ssms task[" + getTaskName() + "] execution";
		LoggerUtils.logException(logger, Level.ERROR, errMgs, ex);
		traceManager.setStatus(status);
		traceManager.addAnnotation("ERROR:" + errMgs);
	}

	private void initTenant() {
		TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
		try {
			tenantCtx.initTenantLight(ksTenantId);
		} catch (KernelTenantException e) {
			throw new KernelTenantRuntimeException(ErrorCode.TENANT_NOT_INITIALIZED,
					TenantContext.MSG_TENANT_NOT_INITIALIZED, e);
		}
	}

}
