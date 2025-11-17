package com.kobil.ssms.kernel.logic.logic.x509;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import javax.naming.InvalidNameException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelRole_;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificatePK_;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate_;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.KeyContainerTypes;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantHelper;
import com.kobil.ssms.kernel.logic.logic.util.HibernateUtils;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;

import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs12.PKCS12;

/**
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
@ApplicationScoped
public class X509CertificateLogic implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * This is a part of the encryption key, used by {@link}DatabaseEncryption.java.
	 * This key is distributed and hidden in some non related classes for security reasons. 
	 */
	private static final String CODE_KEY_PART2 = "54414E746573744D";

	public static String getPart2() {
		return CODE_KEY_PART2;
	}

	@Inject
	transient EntityManager em;
	
	@Inject
	EntityManagerProducer emp;
	
	@Inject
	TenantContext tenantCtx;
	
	public KeySubjectInfo retrieveKeyAndSubjectDN(CertificateProfiles profile) throws LogicLayerInternalErrorException {

		if (profile == null) {
			throw new LogicLayerInternalErrorException(
					"Cannot retrieve key and subjectDN for X509 certificate, profile is null.");
		}
		boolean tenantChanged = false;
		if (tenantCtx.isCurrentTenantMaster() == false && TenantHelper.isROOTorCA(profile)) {
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cq = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> kernelX509CertificateRoot = cq.from(KernelX509Certificate.class);

		CriteriaQuery<KernelX509Certificate> select = cq.select(kernelX509CertificateRoot);
		Predicate whereCond = cb.equal(kernelX509CertificateRoot.get(KernelX509Certificate_.profile), profile.name());
		Predicate tenantPredicate = cb.equal(kernelX509CertificateRoot.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		select.where(cb.and(whereCond, tenantPredicate));
		cq.orderBy(cb.desc(kernelX509CertificateRoot.get(KernelX509Certificate_.notBefore)));

		List<KernelX509Certificate> certificates;
		try {
			certificates = em.createQuery(select).getResultList();
		} catch (PersistenceException e) {
			throw new LogicLayerInternalErrorException(
					"Cannot retrieve key and subjectDN for X509 certificate, database error.", e);
		} finally {
			if (tenantChanged) {
				tenantCtx.switchBackToCurrentTenant();
			}
		}

		KeySubjectInfo info;
		if (certificates.size() > 0) {

			KeyContainerTypes privateKeyType = KeyContainerTypes.valueOf(certificates.get(0).getPrivateKeyType());

			if (privateKeyType != KeyContainerTypes.PKCS12) {
				throw new LogicLayerInternalErrorException(
						"Cannot retrieve key and subjectDN for X509 certificate, other types than pkcs12 are not supported for this certifacte profile.");
			}

			ByteArrayInputStream bis = null;
			PKCS12 signer;
			try {
				byte[] privateKey = certificates.get(0).getPrivateKey();
				if (privateKey == null) {
					throw new LogicLayerInternalErrorException("No private key found for certificate");
				}

				bis = new ByteArrayInputStream(privateKey);
				signer = new PKCS12(bis);
			} catch (IOException | PKCSParsingException e) {
				throw new LogicLayerInternalErrorException(e.getMessage(), e);
			} finally {
				StreamUtils.close(bis);
			}

			info = new KeySubjectInfo();
			info.setKeyType(privateKeyType);
			info.setKey(signer);
			try {
				info.setSubjectDN(certificates.get(0).getSubjectDN());
			} catch (InvalidNameException e) {
				throw new LogicLayerInternalErrorException(e.getMessage(), e);
			}
		} else {
			throw new LogicLayerInternalErrorException("No certificates found for " + profile + ".");
		}

		return info;
	}

	/**
	 * the author should mention, that in case of a list of found certificates
	 * the value of the first in the result set is returned, the rest is ignored.
	 * 
	 * @param profile
	 * @return
	 * @throws LogicLayerInternalErrorException
	 */
	public byte[] retrieveCertificate(final CertificateProfiles profile) throws LogicLayerInternalErrorException {

		if (profile == null) {
			throw new IllegalArgumentException("profile must not be null");
		}

		boolean tenantChanged = false;
		if (tenantCtx.isCurrentTenantMaster() == false && TenantHelper.isROOTorCA(profile)) {
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<byte[]> cQuery = cb.createQuery(byte[].class);
		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);
		cQuery.select(root.get(KernelX509Certificate_.cert));
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		Predicate whereCond = cb.equal(root.get(KernelX509Certificate_.profile), profile.name());
		cQuery.where(cb.and(whereCond, tenantPredicate));
		cQuery.orderBy(cb.desc(root.get(KernelX509Certificate_.notBefore)));

		List<byte[]> resultList = em.createQuery(cQuery).getResultList();
		if (tenantChanged) {
			tenantCtx.switchBackToCurrentTenant();
		}
		if (resultList.isEmpty()) {
			throw new LogicLayerInternalErrorException("No certificate found for profile-" + profile.name());
		} else {
			return resultList.get(0);
		}

	}

	/**
	 * Checks whether at least one certificate is available with the given profile
	 * 
	 * @param profile
	 * @return true, if at least one certificate with this profile is available
	 */
	public boolean isCertificateAvailable(CertificateProfiles profile) {

		if (profile == null) {
			throw new IllegalArgumentException("profile must not be null");
		}

		boolean tenantChanged = false;
		if (tenantCtx.isCurrentTenantMaster() == false && TenantHelper.isROOTorCA(profile)) {
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);

		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);
		cQuery.where(cb.and(
				cb.equal(root.get(KernelX509Certificate_.profile), profile.name()),
				cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId())));
		
		cQuery.select(root.get(KernelX509Certificate_.id).get(KernelX509CertificatePK_.certSN));

		try {
			return em.createQuery(cQuery).setFirstResult(0).setMaxResults(1).getSingleResult() != null;
		} catch (NoResultException e) {
			return false;
		} finally {
			if (tenantChanged) {
				tenantCtx.switchBackToCurrentTenant();
			}
		}
	}

	public List<KernelX509Certificate> getKernelX509Certificates(CertificateProfiles profile) {

		if (profile == null) {
			throw new IllegalArgumentException("profile must not be null");
		}

		boolean tenantChanged = false;
		if (tenantCtx.isCurrentTenantMaster() == false && TenantHelper.isROOTorCA(profile)) {
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cQuery = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);

		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		Predicate whereCond = cb.equal(root.get(KernelX509Certificate_.profile), profile.name());

		cQuery.where(cb.and(whereCond, tenantPredicate));
		cQuery.orderBy(cb.desc(root.get(KernelX509Certificate_.notBefore)));

		List<KernelX509Certificate> result = em.createQuery(cQuery).getResultList();
		if (tenantChanged) {
			tenantCtx.switchBackToCurrentTenant();
		}
		return result;
	}

	/**
	 * Returns a not expired superadmin certificate.
	 *
	 * In case multiple superadmin certificates exists, 
	 * the one with the oldest notBefore date will be chosen.
	 *
	 * @return a superadmin certificate or null, if no valid superadmin certificate exists
	 */
	public KernelX509Certificate getSuperAdminCertificate(boolean ascending) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cQuery = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);
		Join<KernelX509Certificate, KernelRole> kernelRoleJoin = root.join(KernelX509Certificate_.role, JoinType.LEFT);
		
		cQuery.where(cb.and(
				cb.equal(root.get(KernelX509Certificate_.profile), CertificateProfiles.X509_SSL_CLIENT.name()),
				cb.equal(kernelRoleJoin.get(KernelRole_.role), KernelRoles.SUPER_ADMIN),
				cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId()),
				cb.greaterThanOrEqualTo(root.get(KernelX509Certificate_.notAfter), new Date())
		));
		if (ascending) {
			cQuery.orderBy(cb.asc(root.get(KernelX509Certificate_.notBefore)));
		} else {
			cQuery.orderBy(cb.desc(root.get(KernelX509Certificate_.notBefore)));
		}

		try {
			TypedQuery<KernelX509Certificate> typedQuery = em.createQuery(cQuery);
			typedQuery.setMaxResults(1);
			return typedQuery.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}

	public KernelX509Certificate retrieveKernelX509Certificate(CertificateProfiles profile)
			throws LogicLayerInternalErrorException {

		if (profile == null) {
			throw new IllegalArgumentException("profile must not be null");
		}

		List<KernelX509Certificate> certificates = getKernelX509Certificates(profile);
		if (certificates.isEmpty()) {
			throw new LogicLayerInternalErrorException("No certificates found for " + profile + ".");
		} else if (certificates.size() > 1) {
			throw new LogicLayerInternalErrorException("Multiple certificates found for " + profile + ".");
		}

		return certificates.get(0);
	}

	@Transactional
	public int deleteAllX509Certificates() {
		Query query = em.createQuery("DELETE FROM KernelX509Certificate");
		return query.executeUpdate();
	}

	/**
	 * returns the KernelX509Certificate object referenced by @param issuerDN and @param certSerial
	 * 	       null, if no such certificate was found in database.
	 * 
	 * @param issuerDN
	 * @param certSerial
	 * @return KernelX509Certificate
	 */
	public KernelX509Certificate getX509Certificate(String issuerDN, BigInteger certSerial) {

		if (issuerDN == null || certSerial == null) {
			throw new IllegalArgumentException("Parameters must not be null");
		}

		return em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN, certSerial.toString()));
	}

	public List<KernelX509Certificate> retrieveOperatorCerts(String operatorName) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> kernelCertQuery = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> certRoot = kernelCertQuery.from(KernelX509Certificate.class);
		Predicate tenantPredicate = cb.equal(certRoot.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		Predicate whereCond =  cb.equal(certRoot.get(KernelX509Certificate_.name), operatorName);
		kernelCertQuery.where(cb.and(whereCond, tenantPredicate));
		return em.createQuery(kernelCertQuery).getResultList();
	}
	
	
	/**
	 * Returns a SSL client certificate for the specified operator name.
	 *
	 * In case multiple certificates exists, 
	 * the one with the oldest notBefore date will be chosen.
	 *
	 * @return SSL client certificate or null, if no valid certificate exists
	 */
	public KernelX509Certificate getOperatorCertificate(String operator) {
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cQuery = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);
		Predicate whereCond = cb.equal(root.get(KernelX509Certificate_.name), operator);
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(cb.and(whereCond, tenantPredicate));
		cQuery.orderBy(cb.asc(root.get(KernelX509Certificate_.notBefore)));

		try {
			return em.createQuery(cQuery)
			.setHint(HibernateUtils.CACHEABLE, true)
			.setHint(HibernateUtils.CACHE_REGION, KernelX509Certificate.QUERY_REGION_OPERATOR_CERT)
			.setMaxResults(1)
			.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * Returns a SSL client certificate's private key for the specified ksTid.
	 *
	 * In case multiple certificates exists,
	 * the one with the oldest notBefore date will be chosen.
	 *
	 * @return Optional.of(byte[]) or Optional.empty(); if no valid certificate exists
	 */
	public Optional<byte[]> getSuperAdminCertificatePrivateKey(UUID ksTid) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<byte[]> cQuery = cb.createQuery(byte[].class);
		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);

		cQuery
				.where(cb.and(
						cb.equal(root.get(KernelX509Certificate_.profile), CertificateProfiles.X509_SSL_CLIENT.name()),
						cb.equal(root.get(KernelX509Certificate_.ksTid), ksTid)),
						cb.greaterThanOrEqualTo(root.get(KernelX509Certificate_.notAfter), new Date())
				)
				.orderBy(cb.asc(root.get(KernelX509Certificate_.notBefore)))
				.select(root.get(KernelX509Certificate_.privateKey));

		try {
			TypedQuery<byte[]> query = em.createQuery(cQuery);
			query.setMaxResults(1);
			return Optional.of(query.getSingleResult());
		} catch (NoResultException ex) {
			return Optional.empty();
		}
	}
	
	/**
	 * returns the KernelX509Certificate object referenced by @param issuerDN and @param certSerial
	 * 	       null, if no such certificate was found in database.
	 * 
	 * @param issuerDN
	 * @param certSerial
	 * @return KernelX509Certificate
	 */
	public KernelX509Certificate getKernelX509Certificate(String issuerDN, String certSerial) {
		
		if (issuerDN == null || issuerDN.trim().isEmpty()) {
			throw new IllegalArgumentException("issuerDN must not be null or empty");
		}

		if (certSerial == null || certSerial.trim().isEmpty()) {
			throw new IllegalArgumentException("certSerial must not be null or empty");
		}

		EntityManager unmanagedEM = null;
		try {
			unmanagedEM = emp.getUnmanagedEntitymanagerWithoutFilter();
			return unmanagedEM.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN, certSerial));

		} finally {
			EntityManagerHelper.close(unmanagedEM);
		}
	}

}