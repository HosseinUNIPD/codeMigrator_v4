package com.kobil.ssms.kernel.logic.logic.auditing;

import java.text.SimpleDateFormat;

import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.logic.tracing.TraceAttributesBuilder;
import com.kobil.utils.ConversionUtils;

public class AuditingTraceAttributesBuilder extends TraceAttributesBuilder {

	public AuditingTraceAttributesBuilder add(KernelAuditing auditEntry) {
		if (auditEntry != null) {
			withPrefix("ssms.auditing.");
			SimpleDateFormat formatter = new SimpleDateFormat(ConversionUtils.DATE_FORMAT);

			if (auditEntry.getAuditTimestamp() != null) {
				add("logDate", formatter.format(auditEntry.getAuditTimestamp()));
			}
			add("moduleId", auditEntry.getAuditModuleId());
			add("subject", auditEntry.getAuditSubject());
			add("action", auditEntry.getAuditAction());
			add("subjectId", auditEntry.getAuditSubjectId());
			add("details", auditEntry.getAuditDetails());
			add("operatorName", auditEntry.getAuditOperatorName());
			add("operatorRoleId", auditEntry.getAuditOperatorRoleId());
			add("ipAddress", auditEntry.getIpAddress());
		}

		return this;
	}
}
