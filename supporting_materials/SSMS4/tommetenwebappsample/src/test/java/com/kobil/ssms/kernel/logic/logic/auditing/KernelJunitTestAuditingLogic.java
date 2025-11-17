package com.kobil.ssms.kernel.logic.logic.auditing;

import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;

/**
 * This class provides implementation for {@link SsmsAudit} for Junit-test actions.
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class KernelJunitTestAuditingLogic implements SsmsAudit {
	
	@Override
	public void doAudit(final int subject, final int action, final String moduleId,
			final String subjectid, final String details) {

	}

	@Override
	public void doAudit(final EntityManager em, final int subject, final int action, final String moduleId,
			final String subjectid, final String details, final String operatorName, final Integer operatorRoleId,
			final String ipAddress) {

	}

	@Override
	public void doAuditOutsideCDI(int subject, int action, String moduleId, String subjectid, String details,
			String operatorName, Integer operatorRoleId, String ipAddress) {

	}

	@Override
	public void doAuditLoginFailure(int subject, int action, String moduleId, String subjectid, String details) {

	}

	@Override
	public void doAuditOutsideCDI(int subject, int action, String moduleId, String subjectid, String details,
			String operatorName, UUID tenantId, Integer operatorRoleId, String ipAddress) {
		
	}
}
