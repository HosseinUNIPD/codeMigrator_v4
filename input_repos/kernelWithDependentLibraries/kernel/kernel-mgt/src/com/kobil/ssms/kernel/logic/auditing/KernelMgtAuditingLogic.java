package com.kobil.ssms.kernel.logic.auditing;

import java.util.Collections;
import java.util.Date;
import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;

/**
 * This class provides implementation for {@link SsmsAudit} for Management actions.
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class KernelMgtAuditingLogic implements SsmsAudit {
	
	private static final Logger logger = Logger.getLogger(KernelMgtAuditingLogic.class);
	
	public static final String OPERATORNAME_NOT_SET = "<not set>";

	@Inject
	EntityManagerProducer entityManagerProducer;
	
	@Inject
	EntityManager em;
	
	@Inject
	KernelAuditingBuffer kernelAuditingBuffer;
	
	@Inject
	UserSession userSession;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	private KernelAuditingAssignment kernelAuditingAssignment;

	private volatile Set<Integer> auditFilter;

	private HashMap<String, Integer> availableAuditingActions;

	@PostConstruct
    void init() {
		availableAuditingActions = new HashMap<>();
		List<AuditingAction> actions = kernelAuditingAssignment.getAvailableAuditingActions(false);
		for (AuditingAction action : actions) {
			availableAuditingActions.put(action.name(), action.getKey());
		}

		auditFilter = parseAuditFilter(kernelSettings.getAuditFilter());
	}

	public void listenKernelSettings(@Observes KernelSettings kernelSettings) {
		auditFilter = parseAuditFilter(kernelSettings.getAuditFilter());
	}
	
	private Set<Integer> parseAuditFilter(String filter) {
		Set<Integer> auditFilter = new HashSet<>();
		if (filter == null || filter.trim().isEmpty()) {
			return auditFilter;
		}

		logger.debug("availableAuditingActions: " + availableAuditingActions.toString());

		String[] filters = filter.split("\\|");
		
		for (String aFilter : filters) {
			Integer action = availableAuditingActions.get(aFilter.trim());
			if (action != null && auditFilter.contains(action) == false) {
				auditFilter.add(action);
			}
		}

		logger.info("Audit filter: " + auditFilter.toString());
		return Collections.unmodifiableSet(auditFilter);
	}

	/**
	 * @param subject
	 * @param action
	 * @param moduleId
	 * @param subjectid
	 * @param details
	 * @return null if the actual AuditAction shall not be written to database (filtered out according to auditFilter).
	 */
	private KernelAuditing createKernelAuditingEntry(final Integer subject, final Integer action, final String moduleId,
			final String subjectid, final String details) {
		KernelAuditing auditingEntry = new KernelAuditing();

		auditingEntry.setAuditTimestamp(new Date());
		auditingEntry.setAuditSubject(subject);
		auditingEntry.setAuditAction(action);
		auditingEntry.setAuditModuleId(moduleId);
		auditingEntry.setAuditSubjectId(subjectid);
		auditingEntry.setAuditDetails(details);

		return auditingEntry;
	}

	private void doKernelAuditing(final int subject, final int action, final String moduleId,
			final String subjectid, final String details) {
		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);

		if (writeAudit(action, auditingEntry)) {
			return;
		}

		auditingEntry.setAuditOperatorName(userSession.getName());
		auditingEntry.setAuditOperatorRoleId((userSession.getRole() != null ? userSession.getRole().getId(): null));
		auditingEntry.setIpAddress(userSession.getIpAddress());

		saveAuditing(em, auditingEntry);
	}

	@Override
	public void doAudit(final int subject, final int action, final String moduleId,
			final String subjectid, final String details) {
		if (userSession == null) {
			logger.warn("Cannot perform auditing, User Session is not properly initialized. User Session[null].");
			return;
		}
		if (userSession.getRole() == null) {
			logger.warn("Cannot perform auditing, User Session is not properly initialized. Operator Role[null].");
			return;
		}
		if (userSession.getName() == null || userSession.getName().isEmpty()) {
			logger.warn("Cannot perform auditing, User Session is not properly initialized. Operator Name is null or empty.");
			return;
		}
		
		doKernelAuditing(subject, action, moduleId, subjectid, details);
	}

	@Override
	public void doAudit(final EntityManager em, final int subject, final int action, final String moduleId,
			final String subjectid, final String details, final String operatorName, Integer operatorRoleId, final String ipAddress) {

		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);

		if (writeAudit(action, auditingEntry)) {
			return;
		}

		auditingEntry.setAuditOperatorName(operatorName);
		
		if(operatorRoleId != null && operatorRoleId != 0) {
			auditingEntry.setAuditOperatorRoleId(operatorRoleId);
		}	
		
		auditingEntry.setIpAddress(ipAddress);
		
		saveAuditing(em, auditingEntry);
	}

	@Override
	public void doAuditOutsideCDI(final int subject, final int action, final String moduleId, final String subjectid,
			final String details, final String operatorName, final Integer operatorRoleId, final String ipAddress) {
		
		doAuditOutsideCDI(subject, action, moduleId, subjectid, details, operatorName, null, operatorRoleId, ipAddress);
	}

	@Override
	public void doAuditOutsideCDI(final int subject, final int action, final String moduleId, final String subjectid, final String details,
			final String operatorName, final UUID tenantId, final Integer operatorRoleId, final String ipAddress) {

		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);

		if (writeAudit(action, auditingEntry)) {
			return;
		}
		
		// #67328: Oracle treats empty string as NULL (which is not allowed by constraint). Therefore we write OPERATORNAME_NOT_SET
		if (StringUtils.isEmpty(operatorName)) {
			auditingEntry.setAuditOperatorName(OPERATORNAME_NOT_SET);
		} else {
			auditingEntry.setAuditOperatorName(operatorName);
		}

		auditingEntry.setAuditOperatorRoleId(operatorRoleId);
		
		auditingEntry.setIpAddress(ipAddress);
		
		if (tenantId != null) {
			auditingEntry.setKsTid(tenantId);
		}
		
		logger.info(auditingEntry.toString());
		if(kernelSettings.getAuditingsBufferSize() > NumberUtils.INTEGER_ZERO) {
			kernelAuditingBuffer.add(auditingEntry);
		} else {
			saveWithinSeparateTransaction(auditingEntry);
		}

	}

	@Override
	public void doAuditLoginFailure(int subject, int action, String moduleId, String subjectid, String details) {
		if (userSession == null) {
			logger.warn("Cannot perform auditing, User Session is not properly initialized. User Session[null].");
			return;
		}

		KernelAuditing auditingEntry = createKernelAuditingEntry(subject, action, moduleId, subjectid, details);

		if (writeAudit(action, auditingEntry)) {
			return;
		}

		// #67328: Oracle treats empty string as NULL (which is not allowed by constraint). Therefore we write OPERATORNAME_NOT_SET
		if (StringUtils.isEmpty(userSession.getName())) {
			auditingEntry.setAuditOperatorName(OPERATORNAME_NOT_SET);
		} else {
			auditingEntry.setAuditOperatorName(userSession.getName());
		}

		auditingEntry.setAuditOperatorRoleId((userSession.getRole() != null ? userSession.getRole().getId() : null));

		auditingEntry.setIpAddress(userSession.getIpAddress());
		
		saveAuditing(em, auditingEntry);
	}

	private void saveAuditing(EntityManager entityManager, KernelAuditing auditingEntry) {
		logger.info(auditingEntry.toString());
		if(kernelSettings.getAuditingsBufferSize() > NumberUtils.INTEGER_ZERO) {
			kernelAuditingBuffer.add(auditingEntry);
		} else {
			entityManager.persist(auditingEntry);
		}
	}
	
	private void saveWithinSeparateTransaction(KernelAuditing auditingEntry) {
		EntityManager unmanagedEM = null;
		try {
			unmanagedEM = entityManagerProducer.getUnmanagedEntitymanager();
			unmanagedEM.getTransaction().begin();
			unmanagedEM.persist(auditingEntry);
			unmanagedEM.getTransaction().commit();
		} catch (IllegalStateException | PersistenceException e) {
			logger.warn("Error, cannot add kernel audit entry to database: " + auditingEntry, e);
		} finally {
			try {
				EntityManagerHelper.close(unmanagedEM);
			} catch (IllegalStateException | PersistenceException e) {
				logger.error("Error, during rollback, while adding kernel audit entry to database.", e);
			}
		}
	}

	private boolean writeAudit(int action, KernelAuditing auditingEntry) {
		// write audit only to log and prevent writing audit to database if audit shall be filtered out!
		if (auditFilter != null && auditFilter.contains(action)) {
			logger.info("Audit entry was filtered out: " + auditingEntry.toString());
			return true;
		}

		return false;
	}

}
