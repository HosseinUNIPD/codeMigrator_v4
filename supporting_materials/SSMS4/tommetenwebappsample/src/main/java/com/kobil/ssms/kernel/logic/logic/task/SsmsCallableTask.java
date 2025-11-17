package com.kobil.ssms.kernel.logic.logic.task;

import java.util.UUID;
import java.util.concurrent.Callable;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;
import io.opencensus.trace.Status;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.kobil.ssms.kernel.logic.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.logic.weld.WeldSessionContext;
import org.apache.logging.log4j.Level;

/**
 * An abstract class represents Ssms task(thread), whose execution result is being used by the caller class.
 * 
 * @author Tarana Desai
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public abstract class SsmsCallableTask implements Callable<Object> {

	private static final Logger logger = LogManager.getLogger(SsmsCallableTask.class);
	
	private static final String COLON = ":";

	protected UUID ksTenantId;
	private String groupName;
	private String name;
	private KernelRole kernelRole;
	private String commonName;
	private SsmsNodeType contextNodeType;
	protected TraceManager traceManager;

	public SsmsCallableTask(UUID ksTenantId, String groupName, String name, KernelRole kernelRole, String commonName) {
		this.ksTenantId = ksTenantId;
		this.groupName = groupName;
		this.name = name;
		this.kernelRole = kernelRole;
		this.commonName = commonName;

		contextNodeType = LoggerUtils.getContextNodeType();
		if (contextNodeType == null) {
			contextNodeType = SettingsProducer.getNodeType();
		}

		traceManager = CDIUtils.getReference(TraceManager.class);
	}


	public abstract Object runTask() throws Exception;

	/* (non-Javadoc)
	 * @see java.util.concurrent.Callable#call()
	 */
	@Override
	public Object call() throws Exception {
		LoggerUtils.setMdcNodeType(contextNodeType);
		WeldRequestContext requestContext = null;
		WeldSessionContext sessionContext = null;
		Object result = null;

		try {
			Thread.currentThread().setName(getTaskName());

			requestContext = WeldContextUtils.activateRequestContext();
			sessionContext = WeldContextUtils.activateSessionContext();
			UserSession userSession = null;

			initTenant();

			if (kernelRole != null) {
				userSession = CDIUtils.getReference(UserSession.class);
				userSession.setRole(kernelRole);
			}

			if (commonName != null && commonName.isEmpty() == false) {
				if (userSession == null) {
					userSession = CDIUtils.getReference(UserSession.class);
				}
				userSession.setCommonName(commonName);
			}

			if (logger.isTraceEnabled()) {
				String logMsg = "Trying to execute ssms task [" + Thread.currentThread().getName() + "].";
				traceManager.addAnnotation(logMsg);
				logger.trace(logMsg);
			}

			result = runTask();

			if (logger.isTraceEnabled()) {
				String logMsg = "Ssms task [" + Thread.currentThread().getName() + "] executed successfully.";
				traceManager.addAnnotation(logMsg);
				logger.trace(logMsg);
			}

		} catch (RuntimeException e) {
			processException(e, Status.ABORTED);
			throw e;
		} catch (Exception e) {
			processException(e, Status.INTERNAL);
			throw e;
		} finally {
			try {
				if (requestContext != null) {
					WeldContextUtils.deactivateRequestContext(requestContext);
				}
			} finally {
				if (sessionContext != null) {
					WeldContextUtils.deactivateSessionContext(sessionContext);
				}
			}
		}

		return result;
	}

	protected String getTaskName() {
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

	private void processException(Exception ex, Status status) {
		String errMgs = "Could not execute ssms task [" + Thread.currentThread().getName() + "].";
		LoggerUtils.logException(logger, Level.ERROR, errMgs, ex);
		traceManager.setStatus(status);
		traceManager.addAnnotation("ERROR:" + errMgs);
	}

	private void initTenant() {
		TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
		try {
			tenantCtx.initTenantLight(ksTenantId);
		} catch (KernelTenantException e) {
			throw new KernelTenantRuntimeException(KernelTenantRuntimeException.ErrorCode.TENANT_NOT_INITIALIZED,
					TenantContext.MSG_TENANT_NOT_INITIALIZED, e);
		}
	}
}