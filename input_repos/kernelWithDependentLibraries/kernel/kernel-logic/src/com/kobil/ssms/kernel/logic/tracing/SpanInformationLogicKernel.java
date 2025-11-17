package com.kobil.ssms.kernel.logic.tracing;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelUserBase;
import com.kobil.ssms.kernel.logic.auditing.AuditingTraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.utils.string.StringUtils;

import io.opencensus.trace.AttributeValue;

/**
 * KERNEL implementation of {@link SpanInformationLogic}.
 * Can be used to add KERNEL specific information to spans.
 * 
 * @author Marian Hornschuch
 */
@ApplicationScoped
public class SpanInformationLogicKernel extends SpanInformationLogic {

	static final String USER_LOGIN_ID = "ssms.userId";
	static final String USER_ID = "ssms.ksUid";
	
	public static final String SSMS_AUDIT_ENTRY_WRITTEN_TO_DATABASE = "SSMS audit entry written to database";
	public static final String KERNEL_AUDITING_ENTRY_BUFFERED = "KernelAuditing entry buffered";
	public static final String KERNEL_AUDITING_ENTRY_WRITTEN_TO_REPORT_LOG = "KernelAuditing entry written to report-log";
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	/**
	 * It is assumed that a user can be identified both by a
	 * <i>ksUid</i> <b>and</b> <i>userLoginId</i>.
	 * 
	 * @param user
	 */
	public void add(KernelUserBase user) {
		if (traceManager.isTracingEnable() && user != null) {
			traceManager.putAttribute(USER_LOGIN_ID, AttributeValue.stringAttributeValue(user.getUserLoginId()));
			traceManager.putAttribute(USER_ID, AttributeValue.stringAttributeValue(user.getUid()));
		}
	}

	public void addUserLoginId(String userLoginId) {
		if (traceManager.isTracingEnable() && !StringUtils.isStringEmpty(userLoginId)) {
			traceManager.putAttribute(USER_LOGIN_ID, AttributeValue.stringAttributeValue(userLoginId));
		}
	}

	public void addAnnotation(KernelAuditing auditEntry, String desc) {
		if (auditEntry != null && kernelSettings.isTraceAuditing()) {
			traceManager.addAnnotation(() -> desc, () -> new AuditingTraceAttributesBuilder().add(auditEntry).build());
		}
	}
}
