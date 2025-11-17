package com.kobil.ssms.utilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.StringReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.entity.KernelAuditing_;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelVersion;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.logic.KeystoreType;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.logic.permission.OperatorBlockData;
import com.kobil.ssms.kernel.logic.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.storage.period.StoragePeriodStatistic;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;
import com.kobil.utils.FileUtils;

import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;

public class KernelTestHelper {

	public static final String NOT_SET = "<not set>";

	public static final int IDX_MASTER = 0;
	public static final int IDX_TENANT = 1;

	public static KernelAuditing setupInDbAuditing(EntityManager em, Integer subject, Integer action, String moduleId,
			String subjectId, String details, Date timestamp, String operatorName, Integer operatorRoleId, KernelRole operatorRole, String ipAddress) {
		KernelAuditing auditingEntry = new KernelAuditing();
		auditingEntry.setAuditSubject(subject);
		auditingEntry.setAuditAction(action);
		auditingEntry.setAuditModuleId(moduleId);
		auditingEntry.setAuditSubjectId(subjectId);
		auditingEntry.setAuditDetails(details);
		if (timestamp == null) {
			timestamp = new Date();
		}
		auditingEntry.setAuditTimestamp(timestamp);
		auditingEntry.setAuditOperatorName(operatorName);
		auditingEntry.setAuditOperatorRoleId(operatorRoleId);
		auditingEntry.setKernelRole(operatorRole);
		auditingEntry.setIpAddress(ipAddress);

		em.getTransaction().begin();
		em.persist(auditingEntry);
		em.getTransaction().commit();
		return auditingEntry;
	}

	public static int[] getAuditCountsForMaster(EntityManager em) {
		int[] auditCounts = new int[1];
		auditCounts[IDX_MASTER] = getAuditCount(em);
		return auditCounts;
	}

	public static void noAuditsMustBeWrittenToMaster(int[] auditsCountsBefore, EntityManager em) {
		assertEquals("No audits must be written to MASTER", auditsCountsBefore[IDX_MASTER], getAuditCount(em));
	}

	public static void noAuditsMustBeWritten(int[] auditsCountsBefore, EntityManager em, TenantContext tenantCtx, UUID subTenantUUID) {
		tenantCtx.switchToMasterTenant();
		assertEquals("No audits must be written to MASTER", auditsCountsBefore[IDX_MASTER], KernelTestHelper.getAuditCount(em));
		
		tenantCtx.switchTenant(subTenantUUID);
		assertEquals("No audits must be written to tenant", auditsCountsBefore[IDX_TENANT], KernelTestHelper.getAuditCount(em));
	}

	public static int[] getAuditCounts(EntityManager em, TenantContext tenantCtx, UUID subTenantUUID) {
		int[] auditCounts = new int[2];
		tenantCtx.switchToMasterTenant();
		auditCounts[IDX_MASTER] = KernelTestHelper.getAuditCount(em);
		tenantCtx.switchTenant(subTenantUUID);
		auditCounts[IDX_TENANT] = KernelTestHelper.getAuditCount(em);
		return auditCounts;
	}

	public static int getAuditCount(EntityManager em) {
		return getAllAuditEntries(em).size();
	}

	public static void removeAllAuditEntries(EntityManager em) {
		List<KernelAuditing> audits = getAllAuditEntries(em);
		
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		for (KernelAuditing audit : audits) {
			em.remove(audit);
		}
		transaction.commit();
	}

	public static List<KernelAuditing> getAllAuditEntries(EntityManager em) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelAuditing> criteriaQuery = cb.createQuery(KernelAuditing.class);

		Root<KernelAuditing> auditingRoot = criteriaQuery.from(KernelAuditing.class);

		criteriaQuery.select(auditingRoot);
		criteriaQuery.orderBy(cb.asc(auditingRoot.get(KernelAuditing_.id)));
		
		TypedQuery<KernelAuditing> auditTQ = em.createQuery(criteriaQuery);
		List<KernelAuditing> allAudits = auditTQ.getResultList();
		return allAudits;
	}

	public static KernelAuditing getLastButOneAuditing(EntityManager em) {
		List<KernelAuditing> allAudits = getAllAuditEntries(em);

		if (allAudits.size() > 1) {
			return allAudits.get(allAudits.size() - 2);
		}

		return null;
	}

	public static KernelAuditing getLastAuditing(EntityManager em) {
		List<KernelAuditing> allAudits = getAllAuditEntries(em);

		if (allAudits.size() > 0) {
			return allAudits.get(allAudits.size() - 1);
		}

		return null;
	}

	public static void validateAudit(KernelAuditing kernelAuditing, String details, int subject, int action, String moduleId,
			String subjectid, String operatorName, Integer operatorRoleId, String ipAddress) {
		validateAudit(kernelAuditing, details, subject, action, moduleId, subjectid, operatorName, operatorRoleId,
				ipAddress, true);
	}

	public static void validateAudit(KernelAuditing kernelAuditing, String details, int subject, int action,
			String moduleId, String subjectid, String operatorName, Integer operatorRoleId, String ipAddress, boolean compareTimestamps) {
		assertNotNull("kernelAuditing must not be null", kernelAuditing);
		assertEquals("wrong action", action, kernelAuditing.getAuditAction().intValue());
		assertEquals("wrong moduleId", moduleId, kernelAuditing.getAuditModuleId());
		assertEquals("wrong AuditSubject", subject, kernelAuditing.getAuditSubject().intValue());
		assertEquals("wrong AuditSubjectId", subjectid, kernelAuditing.getAuditSubjectId());
		if (details == null || details.isEmpty()) {
			assertTrue("details must be null or empty", kernelAuditing.getAuditDetails() == null || kernelAuditing.getAuditDetails().isEmpty());
		} else {
			assertEquals("wrong details", details, kernelAuditing.getAuditDetails());
		}

		if(compareTimestamps) {
			long now = System.currentTimeMillis() + 1000; // 1s tolerance, because some database round up the milliseconds
			long auditTimestamp = kernelAuditing.getAuditTimestamp().getTime();
			assertTrue("wrong TimeStamp: " + now + " / " + auditTimestamp, (now >= auditTimestamp - 1000) && ((now - 5000) <= auditTimestamp));
		}

		assertEquals("wrong OperatorName", operatorName, kernelAuditing.getAuditOperatorName());
		if (operatorRoleId == null) {
			assertNull("operatorRoleId must be null", kernelAuditing.getAuditOperatorRoleId());
		} else {
			assertEquals("wrong OperatorRoleId", operatorRoleId.intValue(), kernelAuditing.getAuditOperatorRoleId().intValue());
		}
		if (ipAddress == null) {
			assertNull("IpAddress must be null", kernelAuditing.getIpAddress());
		} else {
			assertEquals("wrong ipAddress", ipAddress, kernelAuditing.getIpAddress());
		}
	}

	public static void validateAuditWithTenant(KernelAuditing kernelAuditing, String details, int subject, int action,
			String moduleId, String subjectid, String operatorName, Integer operatorRoleId, String ipAddress, boolean compareTimestamps, UUID ksTid) {
		assertNotNull("kernelAuditing must not be null", kernelAuditing);
		assertEquals("wrong action", action, kernelAuditing.getAuditAction().intValue());
		assertEquals("wrong moduleId", moduleId, kernelAuditing.getAuditModuleId());
		assertEquals("wrong AuditSubject", subject, kernelAuditing.getAuditSubject().intValue());
		assertEquals("wrong AuditSubjectId", subjectid, kernelAuditing.getAuditSubjectId());
		if (details == null || details.isEmpty()) {
			assertTrue("details must be null or empty", kernelAuditing.getAuditDetails() == null || kernelAuditing.getAuditDetails().isEmpty());
		} else {
			assertEquals("wrong details", details, kernelAuditing.getAuditDetails());
		}

		if(compareTimestamps) {
			long now = System.currentTimeMillis() + 1000; // 1s tolerance, because some database round up the milliseconds
			long auditTimestamp = kernelAuditing.getAuditTimestamp().getTime();
			assertTrue("wrong TimeStamp: " + now + " / " + auditTimestamp, (now >= auditTimestamp - 1000) && ((now - 5000) <= auditTimestamp));
		}

		assertEquals("wrong OperatorName", operatorName, kernelAuditing.getAuditOperatorName());
		if (operatorRoleId == null) {
			assertNull("operatorRoleId must be null", kernelAuditing.getAuditOperatorRoleId());
		} else {
			assertEquals("wrong OperatorRoleId", operatorRoleId.intValue(), kernelAuditing.getAuditOperatorRoleId().intValue());
		}
		if (ipAddress == null) {
			assertNull("IpAddress must be null", kernelAuditing.getIpAddress());
		} else {
			assertEquals("wrong ipAddress", ipAddress, kernelAuditing.getIpAddress());
		}
		if (ksTid == null) {
			assertNull("ksTid must be null", kernelAuditing.getKsTid());
		} else {
			assertEquals("wrong ksTid", ksTid, kernelAuditing.getKsTid());
		}
	}

	public static KernelVersion setupKernelVersion(final String key, final String version) {
		KernelVersion kernelVersion = new KernelVersion();
		kernelVersion.setKey(key);
		kernelVersion.setVersion(version);
		return kernelVersion;
	}

	public static SsmsNode setupSsmsNodeSimple(final String nodeId, final SsmsNodeType ssmsNodeType)
			throws MalformedURLException {
		SsmsNode ssmsNode = new SsmsNode();
		ssmsNode.setNodeID(nodeId);
		ssmsNode.setNodeType(ssmsNodeType);
		return ssmsNode;
	}

	public static SsmsNode setupSsmsNode(final String nodeId, final SsmsNodeState nodeState, final boolean online,
			final SsmsNodeType ssmsNodeType, final URL externalUrl, final URL internalUrl)
			throws MalformedURLException {
		SsmsNode ssmsNode = new SsmsNode();
		ssmsNode.setNodeID(nodeId);
		ssmsNode.setNodeState(nodeState);
		ssmsNode.setOnline(online);
		ssmsNode.setNodeType(ssmsNodeType);
		ssmsNode.setExternalUrl(externalUrl);
		ssmsNode.setInternalUrl(internalUrl);
		return ssmsNode;
	}

	public static Object unmarshall(final String xml, final Class<?> clazz) throws Exception {
		JAXBContext jc = JAXBContext.newInstance(clazz);
		Unmarshaller unmarshaller = jc.createUnmarshaller();
		return unmarshaller.unmarshal(new StringReader(xml));
	}

	public static List<ZipEntry> extractZipEntries(final byte[] content) throws Exception {
	    List<ZipEntry> entries = new ArrayList<>();

	    ZipInputStream zi = null;
	    try {
	        zi = new ZipInputStream(new ByteArrayInputStream(content));

	        ZipEntry zipEntry = null;
	        while ((zipEntry = zi.getNextEntry()) != null) {
	            entries.add(zipEntry);
	        }
	    } finally {
	        if (zi != null) {
	            zi.close();
	        }
	    }
	    return entries;
	}

	public static void validateZipEntriesNameAndLength(final byte[] zipFileBytes, final int expectedSize, final String[] expectedNames, final int[] expectedLength) throws Exception {
		List<ZipEntry> zipEntries = extractZipEntries(zipFileBytes);
		assertEquals("wrong size of zipEntries", expectedSize, zipEntries.size());
		
		for (int i = 0; i < expectedNames.length; i++) {
			ZipEntry zipEntry = pickZipEntryByName(zipEntries, expectedNames[i]);
			assertEquals("wrong length of zipEntry", expectedLength[i], zipEntry.getSize());
		}
	}

	public static ZipEntry pickZipEntryByName(final List<ZipEntry> zipEntries, final String entryName) {
		for (ZipEntry zipEntry : zipEntries) {
			if (entryName.equals(zipEntry.getName())) {
				return zipEntry;
			}
		}
		fail("no zipEntry found with name=" + entryName);
		return null;
	}

	public static File copyFileToTestLocation(final String filename, final File sourceDir, final File targetDir) throws Exception {
		File source = new File(sourceDir, filename);
		File target = new File(targetDir, filename);
		FileUtils.fileCopy(source, target);
		assertTrue("file must exist: " + target.getAbsolutePath(), target.exists() == true && target.isDirectory() == false);
		return target;
	}

	public static void setSpecialVariable(KernelSettings kernelSettings, String newKeyValue) {
		kernelSettings.setSpecialVariables(newKeyValue);
		updateSpecialVariablesMap(kernelSettings);
	}

	private static void updateSpecialVariablesMap(KernelSettings kernelSettings) {
		String specialVariables = kernelSettings.getSpecialVariables();

		String[] properties = specialVariables.split(Constants.SEP_SEMI);
		HashMap<String, String> map = new HashMap<String, String>(properties.length);
		kernelSettings.setSpecialVariablesMap(map);

		for (String property : properties) {
			String[] keyValuePair = property.split(Constants.SEP_EQU);
			if (keyValuePair != null && keyValuePair.length == 2 && keyValuePair[0] != null && keyValuePair[1] != null
					&& keyValuePair[0].trim().isEmpty() == false && keyValuePair[1].trim().isEmpty() == false) {
				String key= keyValuePair[0].trim();
				String value= keyValuePair[1].trim();
				map.put(key, value);
			} else {
				fail("Invalid key/value: " + property);
			}
		}
	}

	public static Date yearsAgo(int years) {
		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		int year = calendar.get(Calendar.YEAR) - years;
		calendar.set(Calendar.YEAR, year);
		return calendar.getTime();
	}

	public static Date beforeOneYear() {
		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		int year = calendar.get(Calendar.YEAR) - 1;
		calendar.set(Calendar.YEAR, year);
		return calendar.getTime();
	}

	public static Date beforeOneMonth() {
		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		int month = calendar.get(Calendar.MONTH) - 1;
		calendar.set(Calendar.MONTH, month);
		return calendar.getTime();
	}

	public static void validateCombinedStatistic(Map<String, Integer> map, String moduleId, int countOfItemsToBeDeleted) {
		Integer removals = map.get(moduleId);
		assertNotNull("removals must not be null for module=" + moduleId, removals);
		assertEquals("wrong count of removed items for module=" + moduleId, countOfItemsToBeDeleted, removals.intValue());
	}

	public static void validateNewestStatistic(Map<String, StoragePeriodStatistic> map, String moduleId, int storageTime, int countOfItemsToBeDeleted) {
		StoragePeriodStatistic storagePeriodStatistic = map.get(moduleId);
		assertNotNull("storagePeriodStatistic must not be null for module=" + moduleId, storagePeriodStatistic);
		// at least the last removal must be inside the list
		assertEquals("wrong storage time for module=" + moduleId, storageTime, storagePeriodStatistic.getStoragePeriod());
		assertEquals("wrong AmountOfRemovedObjects for module=" + moduleId, countOfItemsToBeDeleted, storagePeriodStatistic.getAmountOfRemovedObjects());
		long twoMinutesAgo = System.currentTimeMillis() - 120 * 1000;
		assertTrue("timestamp is too old for module=" + moduleId, storagePeriodStatistic.getTime().getTime() > twoMinutesAgo);
	}

	public static Date yearsAndDaysInPast(int years, int days) {
		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		int year = calendar.get(Calendar.YEAR) - years;
		calendar.set(Calendar.YEAR, year);
		int day = calendar.get(Calendar.DAY_OF_MONTH) - days;
		calendar.set(Calendar.DAY_OF_MONTH, day);
		return calendar.getTime();
	}

	public static KernelX509Certificate createKernelX509Certificate(final X509Certificate certificate, final PKCS12 p12,
			final EntityManager em, final String name, final String password, final CertificateProfiles profile,
			final CertificateStates state, final boolean setSuperadminRole) throws Exception {
		return createKernelX509Certificate(certificate, p12, em, name, password, profile, state, setSuperadminRole,
				true);
	}

	public static KernelX509Certificate createKernelX509Certificate(final X509Certificate certificate, final PKCS12 p12,
			final EntityManager em, final String name, final String password, final CertificateProfiles profile,
			final CertificateStates state, final boolean setSuperadminRole, final boolean cutOutCertainBlanks)
			throws Exception {

		assert certificate != null : "certificate must not be null";
		assert em != null : "em must not be null";
		assert profile != null : "profile must not be null";
		assert state != null : "state must not be null";

		// Note: be careful regarding blanks after the separating comma !
		String issuerDn;
		String serial;
		if (cutOutCertainBlanks) {
			issuerDn = cutOutCertainBlanks(certificate.getIssuerDN().getName());
			serial = String.format("%032d", certificate.getSerialNumber());
		} else {
			issuerDn = certificate.getIssuerDN().getName();
			serial = certificate.getSerialNumber().toString();
		}

		KernelX509CertificatePK kernelX509CertificatePK = new KernelX509CertificatePK(issuerDn, serial);

		KernelX509Certificate kernelX509Certificate = new KernelX509Certificate();
		kernelX509Certificate.setId(kernelX509CertificatePK);
		kernelX509Certificate.setSubjectDN(certificate.getSubjectDN().getName());
		kernelX509Certificate.setNotBefore(certificate.getNotBefore());
		kernelX509Certificate.setNotAfter(certificate.getNotAfter());
		kernelX509Certificate.setProfile(profile.name());
		kernelX509Certificate.setState(state.name());
		kernelX509Certificate.setBlocked(false);
		kernelX509Certificate.setCert(certificate.getEncoded());

		if (p12 != null) {
			kernelX509Certificate.setPrivateKey(DerCoder.encode(p12.toASN1Object()));
			kernelX509Certificate.setPrivateKeyType(KeystoreType.PKCS12.name());
		}

		if (name != null) {
			kernelX509Certificate.setName(name);
			kernelX509Certificate.setEmail(name + "@kobil.com");
		}

		if (password != null) {
			kernelX509Certificate.setPassword(DatabaseEncryption.encryptDbData(password.getBytes()));
		}

		if (setSuperadminRole) {
			KernelRole kernelRoleSuperAdmin = em
					.createQuery("select kr from KernelRole kr where kr.role=:role", KernelRole.class)
					.setParameter("role", KernelRoles.SUPER_ADMIN).getSingleResult();
			kernelX509Certificate.setRole(kernelRoleSuperAdmin);
			kernelX509Certificate.setRoleId(kernelRoleSuperAdmin.getId());
		}

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		return kernelX509Certificate;
	}

	/**
	 * @deprecated Use
	 *             {@link #createKernelX509Certificate(X509Certificate, PKCS12, EntityManager, String, String, CertificateProfiles, CertificateStates, boolean)}
	 *             instead.
	 */
	@Deprecated
	public static KernelX509Certificate createFakeKernelX509Certificate(final String issuerDn, final String serialNo,
			final String subjectDn, final String operatorName, final byte[] passPhrase, final String email,
			final CertificateProfiles certificateProfiles, final CertificateStates state, final EntityManager em)
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {
		return createFakeKernelX509Certificate(issuerDn, serialNo, subjectDn, operatorName, passPhrase, email,
				certificateProfiles, state, em, new Date(), new Date(), KernelRoles.SUPER_ADMIN);
	}

	/**
	 * @deprecated Use
	 *             {@link #createKernelX509Certificate(X509Certificate, PKCS12, EntityManager, String, String, CertificateProfiles, CertificateStates, boolean)}
	 *             instead.
	 */
	@Deprecated
	public static KernelX509Certificate createFakeKernelX509Certificate(final String issuerDn, final String serialNo,
			final String subjectDn, final String operatorName, final byte[] passPhrase, final String email,
			final CertificateProfiles certificateProfiles, final CertificateStates state, final EntityManager em,
			final Date notBefore, final Date notAfter, final String role)
			throws CertificateEncodingException, PKCSException, DatabaseDecryptionException {

		KernelX509CertificatePK kernelX509CertificatePK = new KernelX509CertificatePK(issuerDn, serialNo);

		KernelX509Certificate kernelX509Certificate = new KernelX509Certificate();

		kernelX509Certificate.setId(kernelX509CertificatePK);
		kernelX509Certificate.setSubjectDN(subjectDn);
		kernelX509Certificate.setNotBefore(notBefore);
		kernelX509Certificate.setNotAfter(notAfter);
		kernelX509Certificate.setProfile(certificateProfiles.name());
		kernelX509Certificate.setState(state.name());
		kernelX509Certificate.setBlocked(false);
		kernelX509Certificate.setCert(new byte[] { 45 });
		kernelX509Certificate.setPrivateKey(new byte[] { 1 });
		kernelX509Certificate.setPrivateKeyType(KeystoreType.PKCS12.name());
		kernelX509Certificate.setName(operatorName);
		kernelX509Certificate.setEmail(email);

		if (passPhrase != null) {
			kernelX509Certificate.setPassword(DatabaseEncryption.encryptDbData(passPhrase));
		}

		KernelRole kernelRole = em.createQuery("select kr from KernelRole kr where kr.role=:role", KernelRole.class)
				.setParameter("role", role).getSingleResult();
		kernelX509Certificate.setRole(kernelRole);
		kernelX509Certificate.setRoleId(kernelRole.getId());

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();

		return kernelX509Certificate;
	}

	public static void setBlockedValueForSuperAdminCertificate(EntityManager em, boolean flag,
			KernelX509CertificatePK certificatePK) {
		em.getTransaction().begin();
		KernelX509Certificate cert = em.find(KernelX509Certificate.class, certificatePK);
		cert.setBlocked(flag);
		em.persist(cert);
		em.getTransaction().commit();
	}

	public static String cutOutCertainBlanks(String s) {
		String out = s.replace(", ", ",");
		return out;
	}

	public static void validateBlockData(OperatorBlockData data, String operator, int expctedBlockDuration) {
		assertNotNull("OperatorBlockData must exist for " + operator, data);
		assertEquals("wrong BlockDuration", expctedBlockDuration, data.getBlockDuration());
		assertTrue("wrong BlockedSince", data.getBlockedSince() >= (System.currentTimeMillis() - 1000));
	}

	public static int getCountOfBlockedOperators(TemporaryBlockedOperators tempBloOps) {
		return tempBloOps.getCountOfBlockedOperators();
	}

	public static Integer getBlockDurationFor(String name, TemporaryBlockedOperators tempBloOps) {
		OperatorBlockData data = tempBloOps.getBlockDataForOperator(name);
		if (data != null) {
			return data.getBlockDuration();
		}
		return null;
	}
}
