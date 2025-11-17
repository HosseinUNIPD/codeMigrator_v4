package com.kobil.ssms.kernel.logic.auditing;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.apache.commons.lang.StringUtils;
import org.jboss.weld.context.SessionContext;
import org.jboss.weld.context.http.HttpSessionContext;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * This class provides implementation for {@link SsmsAudit} for IT-test actions.
 * 
 * @author Joachim Frank
 *
 */
@ApplicationScoped
public class ITTestAuditingLogic implements SsmsAudit {

	public static final String OPERATORNAME_NOT_SET = "<not set>";

	@Inject
	private EntityManager em;
	
	public static final String operatorNameDefault = "IT-test";

	private Set<Integer> auditFilter;

	public void setAuditFilter(Set<Integer> auditFilter) {
		this.auditFilter = auditFilter;
	}

	@Override
	public void doAudit(final int subject, final int action, final String moduleId,
			final String subjectid, final String details) {
		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);
		if (auditingEntry == null) {
			return;
		}
		HttpSessionContext httpSessionContext = CDIUtils.getReference(HttpSessionContext.class);
		if (!overrides.containsKey(httpSessionContext)) {
			auditingEntry.setAuditOperatorName(operatorNameDefault);
		} else {
			UserSession userSession = overrides.get(httpSessionContext);
			auditingEntry.setAuditOperatorName(userSession.getCommonName());
			auditingEntry.setKernelRole(userSession.getRole());
			auditingEntry.setAuditOperatorRoleId(userSession.getRole().getId());
		}
		

		storeByUnmanagedEntityManager(auditingEntry);
	}

	@Override
	public void doAudit(final EntityManager em, final int subject, final int action, final String moduleId,
			final String subjectid, final String details, final String operatorName, final Integer operatorRoleId,
			final String ipAddress) {
		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);
		if (auditingEntry == null) {
			return;
		}
		auditingEntry.setAuditOperatorName(operatorName);
		auditingEntry.setAuditOperatorRoleId((operatorRoleId != null ? operatorRoleId.intValue() : null));
		auditingEntry.setIpAddress(ipAddress);

		storeByUnmanagedEntityManager(auditingEntry);
	}

	@Override
	public void doAuditOutsideCDI(int subject, int action, String moduleId, String subjectid, String details,
			String operatorName, Integer operatorRoleId, String ipAddress) {
		doAuditOutsideCDI(subject, action, moduleId, subjectid, details, operatorName, null, operatorRoleId, ipAddress);
	}

	@Override
	public void doAuditOutsideCDI(int subject, int action, String moduleId, String subjectid, String details,
			String operatorName, UUID tenantId, Integer operatorRoleId, String ipAddress) {

		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);

		if (auditingEntry == null) {
			return;
		}

		if (StringUtils.isEmpty(operatorName)) {
			auditingEntry.setAuditOperatorName(OPERATORNAME_NOT_SET);
		} else {
			auditingEntry.setAuditOperatorName(operatorName);
		}
		auditingEntry.setAuditOperatorRoleId((operatorRoleId != null ? operatorRoleId.intValue() : null));
		auditingEntry.setIpAddress(ipAddress);
		if (tenantId != null) {
			auditingEntry.setKsTid(tenantId);
		}

		storeByUnmanagedEntityManager(auditingEntry);

	}

	@Override
	public void doAuditLoginFailure(int subject, int action, String moduleId, String subjectid, String details) {
		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);
		if (auditingEntry == null) {
			return;
		}
		auditingEntry.setAuditOperatorName(operatorNameDefault);

		storeByUnmanagedEntityManager(auditingEntry);
	}

	private KernelAuditing createKernelAuditingEntry(final Integer subject, final Integer action,
			final String moduleId, final String subjectid, final String details) {
		if (auditFilter != null && auditFilter.contains(action)) {
			return null;
		}

		KernelAuditing auditingEntry = new KernelAuditing();

		auditingEntry.setAuditTimestamp(new Date());
		auditingEntry.setAuditSubject(subject);
		auditingEntry.setAuditAction(action);
		auditingEntry.setAuditModuleId(moduleId);
		auditingEntry.setAuditSubjectId(subjectid);
		auditingEntry.setAuditDetails(details);

		return auditingEntry;
	}

	private void storeByUnmanagedEntityManager(final KernelAuditing auditingEntry) {
		if (!em.getTransaction().isActive()) {
			try {
				em.getTransaction().begin();
				em.persist(auditingEntry);
				em.getTransaction().commit();
			} finally {
				EntityManagerHelper.rollbackActiveTransaction(em);
			}
		} else {
			//we don't worry about transactions if they're already opened.
			//the process that opened it - will close it.
			em.persist(auditingEntry);
		}
	}

	private Map<SessionContext, UserSession> overrides = new HashMap<>();
	public void overrideRealUserSession(UserSession userSession) {
		HttpSessionContext httpSessionContext = CDIUtils.getReference(HttpSessionContext.class);
		overrides.put(httpSessionContext, userSession);
	}
}
