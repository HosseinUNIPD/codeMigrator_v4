package com.kobil.ssms.kernel.logic.auditing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Calendar;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelAuditing_;

/**
 *
 * @author Joachim Frank
 *
 */
public class AuditingTestUtils {
	public static final String operatorName = "IT-test";

	// When a audit-entry is verified, its Date must not be older than this value in ms.
	public static int ALLOWED_MS = 1000*60;
	public static final String IGNORE = "<ignore>";
	public static final int IGNORE_INT = -1;

	private AuditingTestUtils() {
	}

	public static long countAuditEntries(EntityManager em) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Long> criteriaQuery = cb.createQuery(Long.class);
		Root<KernelAuditing> root = criteriaQuery.from(KernelAuditing.class);
		criteriaQuery.select(cb.count(root));
		return em.createQuery(criteriaQuery).getSingleResult();
	}

	public static KernelAuditing getLastAudit(EntityManager em) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		criteriaQuery.orderBy(cb.asc(auditingRoot.get(KernelAuditing_.id)));

		TypedQuery<KernelAuditing> asmAuditsTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = asmAuditsTQ.getResultList();

		if (allAudits.size() > 0) {
			return allAudits.get(allAudits.size() - 1);
		}

		return null;
	}

	public static List<KernelAuditing> getLastAuditsByModuleId(EntityManager em, String moduleId, int count) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		criteriaQuery.where(cb.equal(auditingRoot.get(KernelAuditing_.auditModuleId), moduleId));
		criteriaQuery.orderBy(cb.desc(auditingRoot.get(KernelAuditing_.id)));

		TypedQuery<KernelAuditing> asmAuditsTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = asmAuditsTQ.getResultList();

		return allAudits.stream().limit(count).collect(Collectors.toList());
	}

	public static List<KernelAuditing> getLastAuditsBySubjectId(EntityManager em, String subjectId, int count) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		criteriaQuery.where(cb.equal(auditingRoot.get(KernelAuditing_.auditSubjectId), subjectId));
		criteriaQuery.orderBy(cb.desc(auditingRoot.get(KernelAuditing_.id)));

		TypedQuery<KernelAuditing> asmAuditsTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = asmAuditsTQ.getResultList();

		return allAudits.stream().limit(count).collect(Collectors.toList());
	}

	public static List<KernelAuditing> getLastAudits(EntityManager em, int count) {
		return getLastAudits(em, count, true);
	}

	public static List<KernelAuditing> getLastAudits(EntityManager em, int count, boolean descendingId) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		if (descendingId) {
			criteriaQuery.orderBy(cb.desc(auditingRoot.get(KernelAuditing_.id)));
		} else  {
			criteriaQuery.orderBy(cb.asc(auditingRoot.get(KernelAuditing_.id)));
		}

		TypedQuery<KernelAuditing> asmAuditsTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = asmAuditsTQ.getResultList();

		return allAudits.stream().limit(count).collect(Collectors.toList());
	}

	public static void lastAuditsMustContainAudit(final EntityManager em, int count, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final Pattern detailsPattern,
			final String moduleId, final String operatorName, final Integer operatorRoleId, final String ipAddress) {
		List<KernelAuditing> audits = getLastAudits(em, count);
		for (KernelAuditing audit : audits) {
			try {
				verifyAudit(audit, subject, action, subjectId, details, detailsPattern, moduleId, operatorName,
						operatorRoleId, ipAddress);
				return;
			} catch (AssertionError e) {
				// try next
			}
		}
		fail("No matching audit found");
	}

	public static KernelAuditing getLastButOneAudit(EntityManager em) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		criteriaQuery.orderBy(cb.asc(auditingRoot.get(KernelAuditing_.id)));

		TypedQuery<KernelAuditing> asmAuditsTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = asmAuditsTQ.getResultList();

		if (allAudits.size() > 1) {
			return allAudits.get(allAudits.size() - 2);
		}

		return null;
	}

	public static KernelAuditing getLastButTwoAudit(EntityManager em) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		criteriaQuery.orderBy(cb.asc(auditingRoot.get(KernelAuditing_.id)));

		TypedQuery<KernelAuditing> asmAuditsTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = asmAuditsTQ.getResultList();

		if (allAudits.size() > 2) {
			return allAudits.get(allAudits.size() - 3);
		}

		return null;
	}

	public static void verifyLastButTwoAudit(final EntityManager em, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId,
			final String operatorName, final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(getLastButTwoAudit(em), subject, action, subjectId, details, null, moduleId, operatorName,
				operatorRoleId, ipAddress);
	}

	/**
	 * Verify last but one audit with full compliance of details
	 */
	public static void verifyLastButOneAudit(final EntityManager em, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId,
			final String operatorName, final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(getLastButOneAudit(em), subject, action, subjectId, details, null, moduleId, operatorName,
				operatorRoleId, ipAddress);
	}

	/**
	 * Verify last but one audit with full compliance of details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyLastButOneAudit(final EntityManager em, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId) {
		verifyAudit(getLastButOneAudit(em), subject, action, subjectId, details, null, moduleId, operatorName, null,
				null);
	}

	/**
	 * Verify last but one audit with regexp pattern check for details
	 */
	public static void verifyLastButOneAudit(final EntityManager em, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final Pattern details, final String moduleId,
			final String operatorName, final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(getLastButOneAudit(em), subject, action, subjectId, null, details, moduleId, operatorName,
				operatorRoleId, ipAddress);
	}

	/**
	 * Verify last but one audit with regexp pattern check for details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyLastButOneAudit(final EntityManager em, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final Pattern details, final String moduleId) {
		verifyAudit(getLastButOneAudit(em), subject, action, subjectId, null, details, moduleId,
				operatorName, null, null);
	}

	/**
	 * Verify last audit with check "detail" for null or empty value
	 */
	public static void verifyAudit(final EntityManager em, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final String moduleId, final String operatorName, final Integer operatorRoleId,
			final String ipAddress) {
		verifyAudit(getLastAudit(em), subject, action, subjectId, null, null, moduleId, operatorName, operatorRoleId,
				ipAddress);
	}

	/**
	 * Verify last audit with check "detail" for null or empty value
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAudit(final EntityManager em, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final String moduleId) {
		verifyAudit(getLastAudit(em), subject, action, subjectId, null, null, moduleId,
				operatorName, null, null);
	}

	/**
	 * Verify last audit with full compliance of details
	 */
	public static void verifyAudit(final EntityManager em, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final String details, final String moduleId, final String operatorName,
			final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(getLastAudit(em), subject, action, subjectId, details, null, moduleId, operatorName, operatorRoleId,
				ipAddress);
	}

	/**
	 * Verify last audit with full compliance of details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAudit(final EntityManager em, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final String details, final String moduleId) {
		verifyAudit(getLastAudit(em), subject, action, subjectId, details, null, moduleId,
				operatorName, null, null);
	}

	/**
	 * Verify last audit with regexp pattern check for details
	 */
	public static void verifyAudit(final EntityManager em, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final Pattern details, final String moduleId, final String operatorName,
			final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(getLastAudit(em), subject, action, subjectId, null, details, moduleId, operatorName, operatorRoleId,
				ipAddress);
	}

	/**
	 * Verify last audit with regexp pattern check for details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAudit(final EntityManager em, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final Pattern details, final String moduleId) {
		verifyAudit(getLastAudit(em), subject, action, subjectId, null, details, moduleId,
				operatorName, null, null);
	}

	/**
	 * Verify audit directly with check "detail" for null or empty value
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAuditDirectly(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String moduleId) {
		verifyAudit(audit, subject, action, subjectId, null, null, moduleId, operatorName,
				null, null);
	}

	public static void verifyAuditDirectly(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String moduleId, final String operatorName,
			final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(audit, subject, action, subjectId, null, null, moduleId, operatorName,
				operatorRoleId, ipAddress);
	}

	/**
	 * Verify audit directly with full compliance of details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAuditDirectly(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId) {
		verifyAudit(audit, subject, action, subjectId, details, null, moduleId, operatorName,
				null, null);
	}

	/**
	 * Verify audit directly with full compliance of details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAuditDirectlyIgnoreTimestamps(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId) {
		verifyAudit(audit, subject, action, subjectId, details, null, moduleId, operatorName,
				null, null, false);
	}

	public static void verifyAuditDirectly(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId, final String operatorName,
			final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(audit, subject, action, subjectId, details, null, moduleId, operatorName, operatorRoleId, ipAddress);
	}

	public static void verifyAuditDirectlyIgnoreTimestamps(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final String details, final String moduleId, final String operatorName,
			final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(audit, subject, action, subjectId, details, null, moduleId, operatorName, operatorRoleId,
				ipAddress, false);
	}

	/**
	 * Verify audit directly with regexp pattern check for details
	 * and with default value of operatorName("IT-test"), operatorRoleId(null), ipAddress(null)
	 */
	public static void verifyAuditDirectly(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final Pattern details, final String moduleId) {
		verifyAudit(audit, subject, action, subjectId, null, details, moduleId, operatorName,
				null, null);
	}

	public static void verifyAuditDirectly(KernelAuditing audit, final AuditingSubject subject,
			final AuditingAction action, final String subjectId, final Pattern details, final String moduleId, final String operatorName,
			final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(audit, subject, action, subjectId, null, details, moduleId, operatorName, operatorRoleId, ipAddress);
	}

	public static void verifyAudit(KernelAuditing audit, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final String details, final Pattern detailsPattern, final String moduleId,
			final String operatorName, final Integer operatorRoleId, final String ipAddress) {
		verifyAudit(audit, subject, action, subjectId, details, detailsPattern, moduleId, operatorName, operatorRoleId,
				ipAddress, true);
	}

	private static void verifyAudit(KernelAuditing audit, final AuditingSubject subject, final AuditingAction action,
			final String subjectId, final String details, final Pattern detailsPattern, final String moduleId,
			final String operatorName, final Integer operatorRoleId, final String ipAddress, boolean compareTimestamps) {
		long now = Calendar.getInstance().getTimeInMillis();
		assertNotNull("Audit must not be null", audit);

		String auditInfo = "[" + audit.toString() + "]";
		assertEquals("Subject wrong for " + auditInfo, Integer.valueOf(subject.getKey()), audit.getAuditSubject());
		assertEquals("Action wrong for " + auditInfo, Integer.valueOf(action.getKey()), audit.getAuditAction());
		if (IGNORE.equals(subjectId) == false) {
			assertEquals("subjectId wrong for " + auditInfo, subjectId, audit.getAuditSubjectId());
		}
		assertEquals("moduleId wrong for " + auditInfo, moduleId, audit.getAuditModuleId());

		if (IGNORE.equals(operatorName) == false) {
			if (null == operatorName || operatorName.isEmpty()) {
				assertTrue("operatorName is not null/empty for " + auditInfo,
						audit.getAuditOperatorName() == null || audit.getAuditOperatorName().isEmpty());
			} else {
				assertEquals("operatorName wrong for " + auditInfo, operatorName, audit.getAuditOperatorName());
			}
		}

		if (IGNORE.equals(details) == false) {
			if (details == null && detailsPattern == null) {
				assertTrue("details is not null/empty for " + auditInfo,
						audit.getAuditDetails() == null || audit.getAuditDetails().isEmpty());
			} else {
				assertNotNull("details is null", audit.getAuditDetails());
				if (details != null) {
					assertEquals("details wrong for " + auditInfo, details, audit.getAuditDetails());
				} else {
					assertTrue("details does not matcher with regexp: (" + detailsPattern.pattern() + ")  ",
							detailsPattern.matcher(audit.getAuditDetails()).find());
				}
			}
		}

		if (null == operatorRoleId) {
				assertNull("operatorRoleId is not null for " + auditInfo, audit.getAuditOperatorRoleId());
		} else {
			if (IGNORE_INT != operatorRoleId.intValue()) {
				assertEquals("operatorRoleId wrong for " + auditInfo, operatorRoleId, audit.getAuditOperatorRoleId());
			}
		}

		if (null == ipAddress || ipAddress.isEmpty()) {
			assertNull("ipAddress is not null/empty for " + auditInfo, audit.getIpAddress());
		} else {
			assertEquals("ipAddress wrong for " + auditInfo, ipAddress, audit.getIpAddress());
		}

		if(compareTimestamps) {
			long logDateDiff = now - audit.getAuditTimestamp().getTime();
			assertTrue("Log date wrong for " + auditInfo + "; logDateDiff=" + logDateDiff,
					(logDateDiff >= (ALLOWED_MS * -1) && logDateDiff <= ALLOWED_MS));
		}

	}
}
