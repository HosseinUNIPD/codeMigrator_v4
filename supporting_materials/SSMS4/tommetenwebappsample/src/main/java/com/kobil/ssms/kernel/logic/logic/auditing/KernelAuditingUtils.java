package com.kobil.ssms.kernel.logic.logic.auditing;

import java.text.SimpleDateFormat;
import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.util.StringUtils;

/**
 * @author dmichel - KOBIL Systems GmbH
 *
 */
public class KernelAuditingUtils {

	public static final String KERNEL_AUDITING_CSV_DATEFORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

	private KernelAuditingUtils() {}

	public static boolean checkUserSession(UserSession userSession) {
		return (userSession != null && userSession.getRole() != null && userSession.getName() != null && !userSession.getName().isEmpty());
	}

	public static String convertToCsvFormat(KernelAuditing kernelAuditing) {
		
		SimpleDateFormat dateFormatter = new SimpleDateFormat(KERNEL_AUDITING_CSV_DATEFORMAT);
		
		// Order of the elements is:
		// AUDIT_TIMESTAMP, ACTION, SUBJECT, SUBJECT_ID, AUDIT_DETAILS, MODULE_ID, OPERATOR_NAME, OPERATOR_ROLE_ID, IP_ADDRESS, TENANT_UUID

		StringBuilder builder = new StringBuilder();

		builder.append(dateFormatter.format(kernelAuditing.getAuditTimestamp()));
		StringUtils.append(builder, kernelAuditing.getAuditAction());
		StringUtils.append(builder, kernelAuditing.getAuditSubject());
		StringUtils.appendWithQuotes(builder, kernelAuditing.getAuditSubjectId());
		StringUtils.appendWithQuotes(builder, kernelAuditing.getAuditDetails());
		StringUtils.appendWithQuotes(builder, kernelAuditing.getAuditModuleId());
		StringUtils.appendWithQuotes(builder, kernelAuditing.getAuditOperatorName());
		StringUtils.append(builder, kernelAuditing.getAuditOperatorRoleId());
		StringUtils.appendWithQuotes(builder, kernelAuditing.getIpAddress());
		StringUtils.appendWithQuotes(builder, kernelAuditing.getKsTid().toString());

		return builder.toString();
	}
}
