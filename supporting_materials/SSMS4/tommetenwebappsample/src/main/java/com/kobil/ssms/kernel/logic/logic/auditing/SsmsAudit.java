package com.kobil.ssms.kernel.logic.logic.auditing;

import java.util.UUID;

import jakarta.persistence.EntityManager;

import com.kobil.ssms.UsedOutsideOfCDIContext;

/**
 * Interface for doing auditing. Auditing will be done only on management functions.
 * @author Tarana Desai
 *
 */
public interface SsmsAudit {
	
	/**
	 * This method performs auditing.
	 * It requires at least an UserSession and userSession.name (operator name)
	 * 
	 * @param subject
	 * @param action
	 * @param moduleId
	 * @param subjectid
	 * @param details
	 */
	void doAudit(final int subject, final int action, final String moduleId, final String subjectid,
			final String details);
	
	/**
	 * This method performs auditing, when the operator is not present on user session, like Ssms Tasks.
	 *  
	 * @param em
	 * @param subject
	 * @param action
	 * @param moduleId
	 * @param subjectid
	 * @param details
	 * @param operatorName
	 */
	void doAudit(final EntityManager em, final int subject, final int action, final String moduleId,
			final String subjectid, final String details, final String operatorName, final Integer operatorRoleId,
			final String ipAddress);

	/**
	 * This method performs auditing, when login procedure fails and some fields of the according UserSession are not completely filled.
	 * 
	 * @param subject
	 * @param action
	 * @param moduleId
	 * @param subjectid
	 * @param details
	 */
	void doAuditLoginFailure(final int subject, final int action, final String moduleId, final String subjectid,
			final String details);

	/**
	 * This method performs auditing with own Database transaction.
	 * 
	 * @param subject
	 * @param action
	 * @param moduleId
	 * @param subjectid
	 * @param details
	 */
	@UsedOutsideOfCDIContext
	void doAuditOutsideCDI(final int subject, final int action, final String moduleId, final String subjectid,
			final String details, final String operatorName, final Integer operatorRoleId, final String ipAddress);

	/**
	 * This method performs auditing with own Database transaction.
	 * ksTid will be set explicitly
	 * 
	 * @param subject
	 * @param action
	 * @param moduleId
	 * @param subjectid
	 * @param details
	 */
	@UsedOutsideOfCDIContext
	void doAuditOutsideCDI(final int subject, final int action, final String moduleId, final String subjectid,
			final String details, final String operatorName, final UUID tenantId, final Integer operatorRoleId,
			final String ipAddress);

}
