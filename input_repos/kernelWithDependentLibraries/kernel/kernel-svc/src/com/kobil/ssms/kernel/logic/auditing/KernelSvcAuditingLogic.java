package com.kobil.ssms.kernel.logic.auditing;

import java.util.UUID;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * This class just provides empty implementation of {@link SsmsAudit}, as Services node should not do audit.
 *  
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class KernelSvcAuditingLogic implements SsmsAudit {

	private static final Logger logger = LogManager.getLogger(KernelSvcAuditingLogic.class);

	@Override
	public void doAudit(final int subject, final int action, final String moduleId,
			final String subjectid, final String details) {
		writeLog(subject, action, moduleId, subjectid, details, null, null, null, null);
	}

	@Override
	public void doAudit(final EntityManager em, final int subject, final int action, final String moduleId,
			final String subjectid, final String details, final String operatorName, final Integer operatorRoleId,
			final String ipAddress) {
		writeLog(subject, action, moduleId, subjectid, details, operatorName, operatorRoleId, ipAddress, null);
	}

	@Override
	public void doAuditOutsideCDI(int subject, int action, String moduleId, String subjectid, String details,
			String operatorName, Integer operatorRoleId, String ipAddress) {
		writeLog(subject, action, moduleId, subjectid, details, operatorName, operatorRoleId, ipAddress, null);
	}

	@Override
	public void doAuditLoginFailure(int subject, int action, String moduleId, String subjectid, String details) {
		writeLog(subject, action, moduleId, subjectid, details, null, null, null, null);
	}

	@Override
	public void doAuditOutsideCDI(int subject, int action, String moduleId, String subjectid, String details,
			String operatorName, UUID tenantId, Integer operatorRoleId, String ipAddress) {
		writeLog(subject, action, moduleId, subjectid, details, operatorName, operatorRoleId, ipAddress, tenantId);
	}

	private void writeLog(final int subject, final int action, final String moduleId, final String subjectid,
			final String details, final String operatorName, final Integer operatorRoleId, final String ipAddress, final UUID tenantId) {
		logger.info("action=" + action
				+ ", moduleId=" + ((moduleId != null) ? moduleId : "null")
				+ ", subject=" + subject
				+ ", subjectid=" + ((subjectid != null) ? subjectid : "null")
				+ ", details=" + ((details != null) ? details : "null")
				+ ", operatorName=" + ((operatorName != null) ? operatorName : "null")
				+ ", operatorRoleId=" + ((operatorRoleId != null) ? operatorRoleId : "null")
				+ ", ipAddress=" + ((ipAddress != null) ? ipAddress : "null")
				+ ", tenantId=" + ((tenantId != null) ? tenantId.toString() : "null"));
	}
}
