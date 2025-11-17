package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import javax.naming.InvalidNameException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import javax.security.auth.x500.X500Principal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.kernel.logic.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificateExtension;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificateExtension_;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate_;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.logic.iam.IamException;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.KeyStoreCreator;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.SignerKeyPairInfoObject;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.X509CertificateCreator;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantHelper;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.logic.util.StreamUtils;
import com.kobil.ssms.kernel.logic.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.logic.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;

import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;
import iaik.utils.RFC2253NameParserException;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;

/**
 * 
 * @author Christian Valentin
 * @author Roman Trenda
 *
 */

@ApplicationScoped
public class RoleCertificateManager {

	private static final Logger logger = LogManager.getLogger(RoleCertificateManager.class);

	@Inject
	EntityManager em;
	
	@Inject
	UserSession userSession;

	@Inject
	RolePermissionAssignment rolePermissionAssignment;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	private IamConfigHolder iamConfigHolder;

	@Inject
	SsmsAudit ssmsAudit;
	
	@Inject
	UpdateLoginDate updateLoginDate;
	
	@Inject
	X509CertificateLogic x509CertificateLogic;

	@Inject
	KernelCVCertificateLogic cvCertificateLogic;

	@Inject
	TenantContext tenantCtx;

	/**
	 * Changes the role and password of the certificate referenced by issuerDN and serial to the value of @param role.
	 *
	 * @param issuerDN
	 * @param certSN
	 * @param role			The new role.
	 * @param oldPassword	The old password.
	 * @param newPassword	The new password. WARNING: MUST BE CHECKED IF EMPTY. Not checked in here. Must be rejected before calling this method
	 *
	 * @throws RoleCertificateLogicException
	 */
	@Transactional
	public boolean changeCertificateRoleAndPassword(final X500Principal issuerDN,
			final BigInteger certSN, final KernelRole role, final String oldPassword, final String newPassword, String emailadr) throws RoleCertificateLogicException {
		assert em!=null : "entityManager is null";
		assert role != null : "role must not be null";

		boolean certChanged = false;

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if (cert == null) {
			logger.error("Could not change the certificate's role and password, certificate not found " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			throw new RuntimeException("Could not change the certificates role and password, certificate not found");
		} else {

			if(emailadr != null && !emailadr.isEmpty() && !cert.getEmail().equals(emailadr)){
				String old = cert.getEmail();
				cert.setEmail(emailadr);

				ssmsAudit.doAudit(KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
						KernelModuleControl.ID, cert.getName(),
						"Old mail: [" + old + "], New mail: [" + emailadr + "]");

				certChanged = true;
			}

			if((cert.getRole() == null && role != null) ||
			   (role.getId() != cert.getRole().getId())){
				String oldrole ="null";
				if (userSession != null && cert.getRole() != null) {
					oldrole = cert.getRole().getRole();
				}
				cert.setRole(role);
				cert.setRoleId(role.getId());

				ssmsAudit.doAudit(KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
						KernelModuleControl.ID, cert.getName(),
						"Old role: [" + oldrole + "], New role: [" + role.getRole() + "]");

				certChanged = true;
			}

			if (oldPassword != null && newPassword != null && !oldPassword.equals(newPassword)) {
				changePassword(cert, oldPassword, newPassword);

				ssmsAudit.doAudit(KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
						KernelModuleControl.ID, cert.getName(),
						"Password changed for Certificate " + issuerDN.getName() + ", " + certSN);

				certChanged = true;
			}

		}

		return certChanged;
	}

	/**
	 * Changes the role of the certificate referenced by issuerDN and serial to the value of @param role.
	 *
	 * @param issuerDN
	 * @param certSN
	 * @param role			The new role.
	 *
	 * @throws RoleCertificateLogicException
	 */
	@Transactional
	public boolean changeCertificateRole(final X500Principal issuerDN,
			final BigInteger certSN, final KernelRole role) throws RoleCertificateLogicException {
		assert em!=null : "entityManager is null";

		boolean certChanged = false;

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if (cert == null) {
			logger.error("Could not change the certificate's role, certificate not found " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			throw new RuntimeException("Could not change the certificates role, certificate not found");
		} else {
			if(role.getId() != cert.getRoleId()){
				cert.setRole(role);
				cert.setRoleId(role.getId());
				certChanged = true;
			}
		}

		return certChanged;
	}

	/**
	 * Changes the password of the certificate referenced by issuerDN and serial to the value of @param role.
	 *
	 * @param issuerDN
	 * @param certSN
	 * @param oldPassword	The old password.
	 * @param newPassword	The new password.
	 *
	 * @throws RoleCertificateLogicException
	 */
	@Transactional
	public boolean changeCertificatePassword(final X500Principal issuerDN,
			final BigInteger certSN, final String oldPassword, final String newPassword) throws RoleCertificateLogicException {
		assert em!=null : "entityManager is null";

		boolean certChanged = false;

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if (cert == null) {
			logger.error("Could not change the certificate's password, certificate not found " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			throw new RuntimeException("Could not change the certificates password, certificate not found");
		} else {
			if (oldPassword != null && newPassword != null && !oldPassword.equals(newPassword)) {
				changePassword(cert, oldPassword, newPassword);
				certChanged = true;
			}
		}

		return certChanged;
	}

	/**
	 * Changes the password of a certificate entity.
	 *
	 * @param cert
	 * @param oldPassword	The old password.
	 * @param newPassword	The new password.
	 *
	 * @throws RoleCertificateLogicException
	 */
      public void changePassword(KernelX509Certificate cert, final String oldPassword, final String newPassword) throws RoleCertificateLogicException {
		// old entities do not have saved the password in a separate column so we can not compare in these cases the old and new password
		if (cert.getPassword() != null) {
			if (!decryptData(cert.getPassword()).equals(oldPassword)) {
				logger.warn("Could not change the certificates role, old password wrong");
				throw new RoleCertificateLogicException(RoleCertificateErrorCode.WRONG_PASSWORD, "Could not change the certificates role, old password wrong");
			}
		}

        PKCS12 newP12 = null;
        try {
			newP12 = KeyStoreCreator.changePKCS12Password(cert.getPrivateKey(), oldPassword, newPassword);
		} catch (PKCSException e) {
			// not really nice this check but we have no other possibility to check for decrypting error
			if (e.getMessage().contains("decrypt")) {
				logger.warn("Exception while decrypting the private key part of the certificate: " + e.getMessage(), e);
				throw new RoleCertificateLogicException(RoleCertificateErrorCode.DECRYPTING_FAILED, "Exception while decrypting the private key part of the certificate.", e);
			}
			logger.warn("Exception while changing the private key part of the certificate: " + e.getMessage(), e);
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.GENERAL_ERROR, "Exception while changing the private key part of the certificate.", e);
		}

		try {
			cert.setPrivateKey(DerCoder.encode(newP12.toASN1Object()));
		} catch (PKCSException e) {
			logger.warn("Exception while setting the private key part of the certificate: " + e.getMessage(), e);
			throw new RoleCertificateLogicException("Exception while setting the private key part of the certificate.", e);
		}

		cert.setPassword(encryptData(newPassword));
	}

	private void changeCVCertificatePassword(KernelCvcertificate cvCACertificate, String oldPassword,
			String newPassword) throws RoleCertificateLogicException {


		EncryptedPrivateKeyInfo currentPrivateKeyInfo = null;
		try {
			currentPrivateKeyInfo = new EncryptedPrivateKeyInfo(cvCACertificate.getPrivateKey());
		} catch (InvalidKeyException e) {
			logger.warn("Exception while changing password for cv certificate: " + e.getMessage(), e);
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.GENERAL_ERROR, "Exception while changing password for cv certificate.", e);
		}

		PrivateKey privateKey;
		try {
			privateKey = currentPrivateKeyInfo.decrypt(oldPassword);
		} catch (GeneralSecurityException e) {
			logger.warn("Exception while decrypting the private key part of the certificate: " + e.getMessage(), e);
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.DECRYPTING_FAILED, "Exception while decrypting the private key part of the certificate.", e);
		}

		EncryptedPrivateKeyInfo newPrivateKeyInfo = null;
		try {
			newPrivateKeyInfo = KeyStoreCreator.generatePKCS8PassphraseEncrypted(privateKey, newPassword);
		} catch (NoSuchAlgorithmException | InvalidKeyException e) {
			logger.warn("Exception while generating new PKCS 8 for cv certificate: " + e.getMessage(), e);
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.GENERAL_ERROR, "Exception while changing password for cv certificate.", e);
		}
		cvCACertificate.setPrivateKey(DerCoder.encode(newPrivateKeyInfo.toASN1Object()));

	}

	/**
	 * Changes the SSMS-CA ca password.
	 *
	 * @param oldPassword	The old password.
	 * @param newPassword	The new password.
	 *
	 * @throws RoleCertificateLogicException
	 */
	@Transactional
	public void changeCaPassword(final String oldPassword, final String newPassword) throws RoleCertificateLogicException {
		KernelX509Certificate cert = getSsmcCACertificate();
		changePassword(cert, oldPassword, newPassword);
		
		KernelCvcertificate cvCACertificate = cvCertificateLogic.findCVCertificates(CVCertificateProfiles.CV_CA);
		changeCVCertificatePassword(cvCACertificate, oldPassword, newPassword);

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSX509CERTIFICATE.getKey(),
				KernelAuditingAction.SSMSCHANGEPASSWORDSSMSCA.getKey(), KernelModuleControl.ID,
				cert.getId().getIssuerDN() + "," + cert.getId().getCertSN(), "");

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSCVCERTIFICATE.getKey(),
				KernelAuditingAction.SSMSCHANGEPASSWORDSSMSCA.getKey(), KernelModuleControl.ID,
				cvCACertificate.getChr(), "");
	}

	/**
	 * Gets the SSMS-CA certificate.
	 *
	 * @return	The SSMS-CA certificate.
	 *
	 * @throws RoleCertificateLogicException
	 */
	public KernelX509Certificate getSsmcCACertificate() throws RoleCertificateLogicException {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> cQuery = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> root = cQuery.from(KernelX509Certificate.class);

		cQuery.select(root);

		Predicate predicate = cb.equal(root.get(KernelX509Certificate_.profile), CertificateProfiles.X509_CA.name());
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		cQuery.where(cb.and(predicate, tenantPredicate));

		KernelX509Certificate cert = null;

		try {
			cert = em.createQuery(cQuery).getSingleResult();
		} catch (NonUniqueResultException e) {
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.CERTIFICATE_NOT_UNIQUE, "Non unique result when getting CA.");
		} catch (NoResultException e) {
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND, "No SSMS-CA found");
		}

		return cert;
	}

	public KernelX509Certificate getOperatorCertificate(String issuerDn, BigInteger certSn) throws RoleCertificateLogicException {
		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDn, String.format("%032d", certSn)));

		if (cert == null) {
			logger.warn("Could not find certificate for issuerDn=" + issuerDn + " and serialNumber" + String.format("%032d", certSn));
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND, "Could not find operator.");
		}
		return cert;
	}

	/**
	 *
	 * @param issuerDN
	 * @param certSN
	 * @param status
	 */
	@Transactional
	public void changeCertificateStatus(final X500Principal issuerDN,
			final BigInteger certSN, final CertificateStates status) {

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if (cert == null) {
			logger.error("Could not change the certificate's state, certificate not found " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			// This may indeed happen if another admin changes the database meanwhile...
			throw new RuntimeException("Could not change the certificate's state, certificate not found");
		} else {
			cert.setState(status.name());
		}
	}

	/**
	 * locking/unlocking the certificate accordingly to the value of parameter blocked
	 * @param issuerDN - need to find the according certificate (part of PK)
	 * @param certSN - need to find the according certificate (part of PK)
	 * @param blocked - state to change the certificate blocked property to
	 * @throws RoleCertificateLogicException  - if session user is assigned to this certificate it is not possible to lock it
	 */
	@Transactional
	public void changeCertificateBlocked(final X500Principal issuerDN,
			final BigInteger certSN, final boolean blocked) throws RoleCertificateLogicException {

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if (cert == null) {
			logger.error("Could not change the certificate's blocked state, certificate not found " + issuerDN.getName() + ", " + certSN);
			// should not happen because the data result from a selection from the gui
			// This may indeed happen if another admin changes the database meanwhile...
			throw new RuntimeException("Could not change the certificate's blocked state, certificate not found");
		} else {
			if (blocked && cert.getName().equals(userSession.getName()) && cert.getRole().getId() == userSession.getRole().getId()) {
				throw new RoleCertificateLogicException(RoleCertificateErrorCode.IS_USER_CERTIFICATE, "Role is assigned to certificate(s).");
			}
			cert.setBlocked(blocked);

			ssmsAudit.doAudit(KernelAuditingSubject.SSMSOPERATOR.getKey(),
					(blocked ? KernelAuditingAction.SSMSLOCK.getKey() : KernelAuditingAction.SSMSUNLOCK.getKey()),
					KernelModuleControl.ID, cert.getName(), issuerDN.getName() + ", " + certSN);

		}
	}

	/**
	 * Returns an array of all CertificateInfoObjects
	 * where the profile value matched to the profile given as search criteria
	 * in the functions parameter.
	 * @param filterProfile	certificate profile to filter
	 * @return
	 */
	public CertificateInfoObject[] getCertificateEntriesByProfile(final CertificateProfiles filterProfile) {

		RangeResponse<KernelX509Certificate> results = executeQueryToGetCertificateEntries(filterProfile, null, null, null);
		return this.readCertificateInfoObjects(results.getValues());
	}


	/**
	 * Returns certificate objects for a specific profile and whose last used dates are before a given date
	 * If you have to filter data by more fields, please wrap it in another criteria object instead of adding another parameter
	 *
	 * @param filterProfile 	type of profile
	 * @param lastUsedBefore 	certificates used before that date is retrieved
	 * @param fetchLimit		limits number of records retrieved
	 * @return
	 */
	public RangeResponse<KernelX509Certificate> getCertificateEntriesByProfileAndLastUsedBefore(CertificateProfiles filterProfile, Date lastUsedBefore, RangeParams rangeParams, JPASortingColumnInfo sortColumnInfo) {
		return executeQueryToGetCertificateEntries(filterProfile, lastUsedBefore, rangeParams, sortColumnInfo);
	}

	private RangeResponse<KernelX509Certificate> executeQueryToGetCertificateEntries(final CertificateProfiles filterProfile, Date lastUsedBefore, RangeParams rangeParams, JPASortingColumnInfo sortingInfo) {

		boolean tenantChanged = false;
		if (!tenantCtx.isCurrentTenantMaster() && TenantHelper.isROOTorCA(filterProfile)) {
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}

		RangeResponse<KernelX509Certificate> resultRange = new RangeResponse<KernelX509Certificate>();

		CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();

		CriteriaQuery<KernelX509Certificate> x509CertificateQuery = criteriaBuilder.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> kernelx509certRoot = x509CertificateQuery.from(KernelX509Certificate.class);

		kernelx509certRoot.fetch(KernelX509Certificate_.certificateExtension, JoinType.LEFT);

		Predicate pred = criteriaBuilder.equal(kernelx509certRoot.get(KernelX509Certificate_.profile),  filterProfile.name());
		Predicate tenantPredicate = criteriaBuilder.equal(kernelx509certRoot.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());

		if ( lastUsedBefore != null ) {
			Path<Date> innerPath = kernelx509certRoot.get(KernelX509Certificate_.certificateExtension).get(KernelX509CertificateExtension_.lastUsed);
			pred = criteriaBuilder.and(pred, criteriaBuilder.lessThan(innerPath,  lastUsedBefore));
		}

		x509CertificateQuery.where(criteriaBuilder.and(pred, tenantPredicate));

		Expression<?> expression = null;
		boolean ascesing = true;
		
		if(sortingInfo != null) {
			expression = JPAFilterFactory.getExpression(kernelx509certRoot, sortingInfo);
			ascesing = sortingInfo.isAscending();
		} else {
			expression = kernelx509certRoot.get(KernelX509Certificate_.roleId);
			OrderResult order = new OrderResult("roleId", true);
			resultRange.setOrder(order);
		}

		if(ascesing) {
			x509CertificateQuery.orderBy(criteriaBuilder.asc(expression));
		} else {
			x509CertificateQuery.orderBy(criteriaBuilder.desc(expression));
		}
		
		TypedQuery<KernelX509Certificate> q = em.createQuery(x509CertificateQuery);

		int fetchLimitNorm = kernelSettings.getTableMaximumLength();
		
		Integer limit = null;
		if(rangeParams != null) {
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}

		if(rangeParams !=null) {
			q.setFirstResult(rangeParams.getFrom());
			q.setMaxResults(limit + 1);
		} else {
			q.setMaxResults(fetchLimitNorm);
		}
		List<KernelX509Certificate> resultList = q.getResultList();

		if (tenantChanged) {
			tenantCtx.switchBackToCurrentTenant();
		}

		resultRange.setMoreExist(false);
		if( rangeParams !=null && resultList != null && resultList.size() > limit) {
			resultRange.setMoreExist(true);
			resultList.remove(limit.intValue());
		}
		resultRange.setValues(resultList);
		return resultRange;
	}


	public KernelX509Certificate retrieveX509Certificate(final X500Principal issuerDN, final BigInteger certSN) {

		KernelX509Certificate result = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(),
				String.format("%032d", certSN)));
		if(result == null) {
			logger.error("Certificate not found in database: " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			throw new RuntimeException("Certificate not found in database");
		}
		return result;

	}

	/**
	 * Returns the certificate state fields inside of a certificateDataObject of the certificate
	 * referenced by issuerDN and serial.
	 * @param issuerDN
	 * @param certSN
	 * @return
	 * @throws RoleCertificateLogicException
	 */
	public CertificateDataObject retrieveCertifcateStatusFields(final X500Principal issuerDN, final BigInteger certSN) throws RoleCertificateLogicException {

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if(cert == null) {
			logger.error("Could not receive certificate's status fields, certificate not found " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND,
					"Could not receive certificate's status fields, certificate not found");
		}

		return this.readCertificateDataObjects(cert)[0];
	}

	/**
	 * Deletes the certificate referenced by issuerDN and serial number
	 * from the data base.
	 * @param issuerDN
	 * @param certSN
	 * @throws RoleCertificateLogicException - if session user is assigned to this certificate it is not possible to delete it
	 */
	@Transactional
	public void removeCertificate(final X500Principal issuerDN, final BigInteger certSN) throws RoleCertificateLogicException {

		KernelX509Certificate cert = em.find(KernelX509Certificate.class, new KernelX509CertificatePK(issuerDN.getName(), String.format("%032d", certSN)));
		if (cert == null) {
			logger.error("Could not delete certificate, certificate not found " + issuerDN.getName() + ", " + certSN);
			//should not happen because the data result from a selection from the gui
			throw new RoleCertificateLogicException(RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND,
					"Could not delete the certificate, certificate not found");
		} else {
			assert (userSession != null);

			if(cert.getName().equals(userSession.getName()) && cert.getRole().getId() == userSession.getRole().getId()){
				throw new RoleCertificateLogicException(RoleCertificateErrorCode.IS_USER_CERTIFICATE,
						"User is assigned to this certificate. User cannot remove its own operator certificate.");
			}

			ssmsAudit.doAudit(KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSREMOVE.getKey(),
					KernelModuleControl.ID, cert.getName(), issuerDN.getName() + ", " + certSN);

			if ( cert.getCertificateExtension() != null ) {
				em.remove(cert.getCertificateExtension());
				em.flush();
			}
			em.remove(cert);

		}
	}

	/**
	 * Creates an array of certificate info object obtained through a result set.
	 *
	 * @param certs
	 *            List of {@link KernelX509Certificate} to process
	 * @return array of certificate info objects
	 *
	 * @throws SQLException
	 *             if an error occurred while accessing the database
	 */
	public CertificateInfoObject[] readCertificateInfoObjects(final List<KernelX509Certificate> certs) {

		List<CertificateInfoObject> certInfoList = new ArrayList<>();
		CertificateInfoObject certInfo;

		for(KernelX509Certificate cert : certs) {

			certInfo = new CertificateInfoObject();

			certInfo.setIssuerDN(new X500Principal(cert.getId().getIssuerDN()));
			certInfo.setCertSN(new BigInteger(cert.getId().getCertSN()));
			certInfo.setSubjectDN(new X500Principal(cert.getSubjectDN()));
			certInfo.setNotBefore(cert.getNotBefore());
			certInfo.setNotAfter(cert.getNotAfter());
			certInfo.setProfile(CertificateProfiles.valueOf(cert.getProfile()));
			certInfo.setState(CertificateStates.valueOf(cert.getState()));
			certInfo.setBlocked(cert.getBlocked());
			certInfo.setName(cert.getName());
			certInfo.setEmail(cert.getEmail());
			certInfo.setRoleId(cert.getRoleId());
			if(cert.getRole() != null) {
				certInfo.setRole(cert.getRole());
			}
			certInfo.setLastUsed(cert.getLastUsed());
			certInfo.setFailedLogins(cert.getFailedLogins());

			// Add to list
			certInfoList.add(certInfo);
		}

		return certInfoList.toArray(new CertificateInfoObject[0]);
	}

	/**
	 *
	 * @param certs
	 * @return
	 * @throws RoleCertificateLogicException
	 */
	private CertificateDataObject[] createCertificateDataObjects(List<KernelX509Certificate> certs) throws RoleCertificateLogicException {

		CertificateDataObject[] result = new CertificateDataObject[certs.size()];

		int i = 0;

		for(KernelX509Certificate cert : certs) {

			CertificateDataObject stateObject = new CertificateDataObject();
	        stateObject.setIssuerDN(new X500Principal(cert.getId().getIssuerDN()));
	        stateObject.setCertSN(new BigInteger(cert.getId().getCertSN(), 10));
	        stateObject.setState(CertificateStates.valueOf(cert.getState()));
	        stateObject.setBlocked(cert.getBlocked());
	        stateObject.setNotBefore(cert.getNotBefore());
	        stateObject.setNotAfter(cert.getNotAfter());

        	stateObject.setKeyPass(decryptData(cert.getPassword()));

	        result[i++] = stateObject;
		}

		return result;
	}

	/**
	 *
	 * @param cert
	 * @return
	 * @throws RoleCertificateLogicException
	 */
	private CertificateDataObject[] readCertificateDataObjects(
			final KernelX509Certificate cert) throws RoleCertificateLogicException {

		ArrayList<KernelX509Certificate> certList = new ArrayList<>();
		certList.add(cert);
		return this.createCertificateDataObjects(certList);
	}

	private KeySubjectInfo[] retrieveKeyAndSubjectDN(final CertificateProfiles profile) throws RoleCertificateLogicException {
		boolean tenantChanged = false;
		if (!tenantCtx.isCurrentTenantMaster() && TenantHelper.isROOTorCA(profile)){
			tenantCtx.switchToMasterTenant();
			tenantChanged = true;
		}
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelX509Certificate> kernelCertQuery = cb.createQuery(KernelX509Certificate.class);
		Root<KernelX509Certificate> certRoot = kernelCertQuery.from(KernelX509Certificate.class);
		Predicate whereCond = cb.equal(certRoot.get(KernelX509Certificate_.profile), profile.name());
		Predicate tenantCond = cb.equal(certRoot.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		kernelCertQuery.where(cb.and(whereCond, tenantCond));
		
		List<KernelX509Certificate> queryResults = em.createQuery(kernelCertQuery).getResultList();

		KeySubjectInfo[] certInfos = new KeySubjectInfo[queryResults.size()];

		for(int i = 0; i < certInfos.length; i++) {
			KeySubjectInfo info = new KeySubjectInfo();
			try {
				info.setSubjectDN(queryResults.get(i).getSubjectDN());
			} catch (InvalidNameException e) {
				throw new RoleCertificateLogicException("Failed to process subjectDN.", e);
			}
			info.setKeyType(KeyContainerTypes.valueOf(queryResults.get(i).getPrivateKeyType()));
			
			ByteArrayInputStream bis = null;
			try {
				byte[] privateKey = queryResults.get(i).getPrivateKey();
				if (privateKey == null) {
					throw new RoleCertificateLogicException("No private Key found for " + info.getSubjectDN()); 
				}

				bis = new ByteArrayInputStream(privateKey);
				info.setKey(new PKCS12(bis));
			} catch (RuntimeException | PKCSParsingException | IOException e) {
				throw new RoleCertificateLogicException("Failed to process private key.", e);
			} finally {
				StreamUtils.close(bis);
				if (tenantChanged) {
					tenantCtx.switchBackToCurrentTenant();
					tenantChanged = false;
				}
			}
			certInfos[i] = info;
		}
		if (tenantChanged) {
			tenantCtx.switchBackToCurrentTenant();
		}
		return certInfos;
	}

	/**
	 * 
	 * @return
	 * @throws RoleCertificateLogicException
	 */
	private KeySubjectInfo retrieveCAKeyAndCASubjectDN() throws RoleCertificateLogicException {
		
		KeySubjectInfo[] infos = this.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA);
		
		switch (infos.length) {
			
		case 0:
			throw new RoleCertificateLogicException("No X509 CA certificate found in data base");
		case 1:
			return infos[0];
		default:
			throw new RoleCertificateLogicException("Ambiguous X509 CA certificate information retrieved from data base.");
		}
	}
	
	/**
	 * 
	 * @param certData
	 * @throws RoleCertificateLogicException
	 */
	private void addCertificateEntryStep2(final CertificateDataObject certData) throws RoleCertificateLogicException {
		
		KernelX509Certificate cert = new KernelX509Certificate();
		KernelX509CertificatePK certPK = new KernelX509CertificatePK();
		
		//create and fill the certificate's primary key
		certPK.setIssuerDN(certData.getNormalizedIssuerDN());
		certPK.setCertSN(String.format("%032d", certData.getCertSN()));
        // fill the certificate entity
		cert.setId(certPK);
		cert.setSubjectDN(certData.getNormalizedSubjectDN());
        
        cert.setNotBefore(certData.getNotBefore());
        cert.setNotAfter(certData.getNotAfter());
        cert.setProfile(certData.getProfile().toString());
        cert.setState(CertificateStates.PRODUCED.toString());
        cert.setBlocked(false);
        cert.setName(certData.getName());
        cert.setRoleId(certData.getRoleId());
        cert.setEmail(certData.getEmail());
        
        if (certData.getKeyPass() != null) {
        	cert.setPassword(encryptData(certData.getKeyPass()));
        }
        
        try {
			cert.setCert(certData.getCertificate().getEncoded());
		} catch (CertificateEncodingException e) {
			throw new RoleCertificateLogicException("Failed to set the client certificate to the entity bean: " + e.getMessage(), e);
		}
        try {
			cert.setPrivateKey(certData.getSignerKeyAsByteArray());
		} catch (PKCSException e) {
			throw new RoleCertificateLogicException("Failed to set the client certificate to the entity bean: " + e.getMessage(), e);
		}
        cert.setPrivateKeyType(certData.getSignerKeyType().toString());
        
        EntityTransaction t = null;
        try {
        	boolean isJoined = em.isJoinedToTransaction();
        	if(!isJoined) {
        		t = em.getTransaction();
        		t.begin();
        	}
        	em.persist(cert);
        	
        	ssmsAudit.doAudit(KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSADD.getKey(), 
					KernelModuleControl.ID, certData.getCn(), certData.toString());
        	if(!isJoined) {
        		t.commit();
        	}
        } catch (PersistenceException e) {
        	if (t != null && t.isActive()) {
        		try {
        			t.rollback();
        		} catch (PersistenceException e1) {
        			logger.error("rollback failed", e);
        		}
        	}
        }
	}
	
	private byte[] encryptData(final String data) throws RoleCertificateLogicException {
        try {
			return DatabaseEncryption.encryptDbData(data.getBytes(StandardCharsets.UTF_8));
		} catch (DatabaseDecryptionException e) {
			throw new RoleCertificateLogicException("Failed to encrypt the password: " + e.getMessage(), e);
		}
	}
	
	public String decryptData(final byte[] data) throws RoleCertificateLogicException {
		if (data == null) {
			return null;
		}
		
        try {
        	return new String(DatabaseEncryption.decryptDbData(data), StandardCharsets.UTF_8);
		} catch (DatabaseDecryptionException e) {
			logger.error("Decrypting password failed, database decryption error.");
			throw new RoleCertificateLogicException("Failed to decrypt the password: " + e.getMessage(), e);
		}
	}
	
	public void addCertificate(final CertificateDataObject certificateData) throws RoleCertificateLogicException {
		
		assert(certificateData != null);

		// -------------------------------------------------------------------------------------------
		// Parameter value check
		// -------------------------------------------------------------------------------------------
		String cn = certificateData.getCn();

		String keypass = certificateData.getKeyPass();
	
		String signerkey = certificateData.getSignerKeyPass();
	
		// -------------------------------------------------------------------------------------------
		// Retrieve necessary data and add certificate into the database
		// -------------------------------------------------------------------------------------------
	
		// Retrieve key and subject dn of the X509 ca certificate
		KeySubjectInfo caInfo	 = null;
		try {
			caInfo = retrieveCAKeyAndCASubjectDN();
		} catch (RoleCertificateLogicException e) {
			throw new RoleCertificateLogicException("Failed to retrieve x509 ca certificate info from data base: " + e.getMessage(),e);
		}
	
		// Create the clients private key store and certificate
		PKCS12 clientKeyStoreAndCertificate;
		try {
			clientKeyStoreAndCertificate = RoleCertificateManager.getSSLClient(cn, caInfo.getOrg(), caInfo.getCountry(), keypass, caInfo
					.getKey(), signerkey);
		} catch (Exception e) {
			throw new RoleCertificateLogicException("Failed to create ssl client certificate: " + e.getMessage(), e);
		} 
	
		try {
			CertificateDataObject.addTo(certificateData, clientKeyStoreAndCertificate, keypass.toCharArray(), 
					CertificateProfiles.X509_SSL_CLIENT);
		} catch (PKCSException e) {
			throw new RoleCertificateLogicException("Failed to generate the client certificate data object: " + e.getMessage());
		}
	
		addCertificateEntryStep2(certificateData);
	}

	/**
	 * Validates the email address string.
	 *
	 * Uses the pattern defined in ssms-gui-config.properties 
	 * roles.email.address.pattern
	 *
	 * @param emailAddressPattern 	the pattern to be used for email match
	 * @param emailAdress 	the string to be checked
	 */
	public static boolean checkStringForVaildEmailFormat(String emailAddressPattern, final String emailAdress) {
	
		try {
	    	if(emailAdress == null || emailAdress.isEmpty()){
	    		logger.error("No valid input for email address validation received");
	    		return false;
	    	}
	
	    	if (emailAddressPattern == null) {
	    		logger.error("Email address pattern was undefined");
	    		return false;
	    	}
	
	    	return emailAdress.matches(emailAddressPattern);
	
		} catch (RuntimeException t) {
	
			logger.warn("Email address pattern validation failed (" + emailAdress + ", " + emailAddressPattern + ")", t);
			return false;
		}
	}

	/**
	 * Creates a PKCS#12 Object containing the RSA private key 
	 * and the SSL client certificate with the corresponding public key.  
	 * @param cn, common name of the subjectDN
	 * @param org, organization of the subjectDN
	 * @param country, country of the subjectDN
	 * @param keyPass, pass phrase to protect the created certificate and private key
	 * @param signer, P12 key store contains the signers private key and certificate
	 * @param signerKeyPassphrase, pass phrase to access the signers key and certificate (from the p12)
	 * @return PKCS12
	 * @throws NoSuchAlgorithmException
	 * @throws PKCSException
	 * @throws CodingException
	 * @throws InvalidKeyException
	 * @throws X509ExtensionException
	 * @throws CertificateException
	 * @throws RFC2253NameParserException
	 * @throws LogicLayerException
	 */
	public static PKCS12 getSSLClient(String cn,
			String org, String country, String keyPass,
			PKCS12 signer, String signerKeyPassphrase)
			throws NoSuchAlgorithmException, PKCSException, CodingException,
			InvalidKeyException, X509ExtensionException, CertificateException, LogicLayerException,
			RFC2253NameParserException {

		KeyPair keyPair = Utils.createRSAKeyPair(2048);

		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(signer,
				signerKeyPassphrase);

		X509Certificate sslClientCertificate = X509CertificateCreator
				.createSSLClientCertificate(PKIUtils.createNameObject(cn, org, country),
						signerObject.getSignerCertificate(), PKIUtils
								.generateSerialNumberFromTimeStampAndRandom(),
						keyPair.getPublic(), PKIUtils.SHA256_WITH_RSA, signerObject
								.getSignerPrivateKey());

		return KeyStoreCreator.createPKCS12(keyPair.getPrivate(), sslClientCertificate, keyPass);
	}
	
	/**
	 * Checks first if user is eligible to login,
	 * if it is ok, update last login date in 'lastUsed' field and returns.
	 * 	
	 * @param kernelX509Certificate
	 * @param principalName
	 * @param isGUILogin
	 * @return
	 */
	private ManagementLoginResult verifyManagementLogin(KernelX509Certificate kernelX509Certificate, String principalName, boolean isGUILogin) {
		
		ManagementLoginResult managementLoginResult  = new ManagementLoginResult();
		managementLoginResult.setPrincipalName(principalName); // give more details in audit to the user, who tries to login

		if (kernelX509Certificate == null) {
			logger.warn("Login failed. Operator certificate not found for " + principalName);
			managementLoginResult.setErrorMessage("Operator certificate not found");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("Operator's certificate not found: " + principalName);
			return managementLoginResult;
		}

		managementLoginResult.setKernelX509Certificate(kernelX509Certificate);
		
		if (kernelX509Certificate.getBlocked() == true) {
			short failedLogins = processFailedLogin(kernelX509Certificate);
			logger.warn("Login failed. User certificate is blocked for " + principalName
					+ ". Number of failed login attempts: " + failedLogins);
			managementLoginResult.setErrorMessage("User certificate is blocked.");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("User certificate is blocked for " + principalName);
			return managementLoginResult;
		}

		if (kernelX509Certificate.getProfile().equals(CertificateProfiles.X509_SSL_CLIENT.name()) == false) {
			short failedLogins = processFailedLogin(kernelX509Certificate);
			logger.warn("User certificate has wrong profile for " + principalName
					+ ". Number of failed login attempts: " + failedLogins);
			managementLoginResult.setErrorMessage("User certificate has wrong profile");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("User certificate has wrong profile " + kernelX509Certificate.getProfile() + " for " + principalName);
			return managementLoginResult;
		}

		if (kernelX509Certificate.getRole() == null) {
			short failedLogins = processFailedLogin(kernelX509Certificate);
			logger.warn("User certificate for " + principalName + " is not assigned to any role"
					+ ". Number of failed login attempts: " + failedLogins);
			managementLoginResult.setErrorMessage("User certificate is not assigned to any role");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("User certificate for " + principalName + " is not assigned to any role");
			return managementLoginResult;
		}

		// check whether the role is supposed to have access to the UI
		KernelRole role = kernelX509Certificate.getRole();
		if (isGUILogin && iamConfigHolder.isEnableIAM(tenantCtx.getTenantId())) {
			boolean isEnableOperatorLogin = false;
			try {
				isEnableOperatorLogin = iamConfigHolder.isEnableOperatorLogin(tenantCtx.getTenantId());
			} catch (IamException e) {
				logger.warn("Failed to read Iam settings. Operator login is disabled.", e);
			}
			if (isEnableOperatorLogin) {
				boolean isSuperAdminRole = KernelRoles.SUPER_ADMIN.contentEquals(role.getRole());
				if (isSuperAdminRole) {
					// we do not log anything here because successful login is audited
					processSuccessfulLogin(kernelX509Certificate);
					managementLoginResult.setSuccessfulLogin(true);
				} else {
					short failedLogins = processFailedLogin(kernelX509Certificate);
					logger.warn("User certificate for " + principalName + " has not SuperAdmin Role if IAM enabled "
							+ ". Number of failed login attempts: " + failedLogins);
					managementLoginResult.setErrorMessage("Operator has not SuperAdmin Role.");
					managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
					managementLoginResult.setDetails("User certificate for " + principalName + " has not SuperAdmin Role ");
				}
			} else {
				short failedLogins = processFailedLogin(kernelX509Certificate);
				logger.warn("User certificate for " + principalName + " can't login because OperatorLogin is disabled on IamSettings. "
						+ ". Number of failed login attempts: " + failedLogins);
				managementLoginResult.setErrorMessage("OperatorLogin is disabled on IamSettings.");
				managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
				managementLoginResult.setDetails("User certificate for " + principalName + " can't login because OperatorLogin is disabled on IamSettings.");
			}
		}
		else if (rolePermissionAssignment.isUserInRole(role.getId(), KernelPermissions.SSMS_VIEW)) {
			// we do not log anything here because successful login is audited
			processSuccessfulLogin(kernelX509Certificate);
			managementLoginResult.setSuccessfulLogin(true);
		} else {
			short failedLogins = processFailedLogin(kernelX509Certificate);
			logger.warn("User certificate for " + principalName + " is missing permission "
					+ KernelPermissions.SSMS_VIEW.getName() + ". Number of failed login attempts: " + failedLogins);
			managementLoginResult.setErrorMessage("Missing permission for SSMS_VIEW");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("User certificate for " + principalName + " is missing permission");
		}
		return managementLoginResult;
		
	}
	
	/**
	 * Logins to management gui (or SOAP-MGT) with Operator Credentials, checks first if user is eligible to login,
	 * if it is ok, update last login date in 'lastUsed' field and returns.
	 * 
	 * @param operatorName name of Operator
	 * @param passPhrase X509Certificate to check validity of Operator Certificate
	 * @param isGUILogin it is true if only operator login
	 *  
	 * @return
	 */
	@Transactional
	public ManagementLoginResult verifyManagementLoginWithOperatorCredentials(String operatorName, byte[] passPhrase, boolean isGUILogin) {
		
		ManagementLoginResult managementLoginResult  = new ManagementLoginResult();
		
		if (operatorName == null || passPhrase == null || passPhrase.length == 0) {
			logger.warn("Login failed. OperatorCredentials missing or invalid.");
			managementLoginResult.setErrorMessage("Operator Credentials missing or invalid");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.OPERATOR_CREDENTIALS);
			managementLoginResult.setDetails("OperatorCredentials missing or invalid");
			return managementLoginResult;
		}

		KernelX509Certificate kernelX509Certificate = null;
		try {
			kernelX509Certificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		} catch (Exception exc) {
			logger.warn("Failure while retrieving operator certificate: " + exc.getMessage());
		}

		if (kernelX509Certificate == null) {
			logger.warn("Login failed. Operator not found: " + operatorName);
			managementLoginResult.setPrincipalName(operatorName); // give more details in audit to the user, who tries to login
			managementLoginResult.setErrorMessage("Operator not found");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.OPERATOR_CREDENTIALS);
			managementLoginResult.setDetails("Operator not found: " + operatorName);
			return managementLoginResult;
		} else {
			operatorName = kernelX509Certificate.getName();
			managementLoginResult.setPrincipalName(operatorName);
		}
		
		byte[] dbPassPhrase;
		
		try {
			dbPassPhrase = DatabaseEncryption.decryptDbData(kernelX509Certificate.getPassword());
		} catch (Exception e) {
			short failedLogins = processFailedLogin(kernelX509Certificate);
			logger.warn("Login failed. Password couldn't be decrypted for operator '" + operatorName +
					"'. Number of failed login attempts: " + failedLogins, e);
			managementLoginResult.setErrorMessage("Password couldn't be decrypted for operator");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.OPERATOR_CREDENTIALS);
			managementLoginResult.setDetails("Password couldn't be decrypted for operator " + operatorName);
			return managementLoginResult;
		}
		
		if (Arrays.equals(dbPassPhrase, passPhrase) == false) {
			short failedLogins = processFailedLogin(kernelX509Certificate);
			logger.warn("Login failed. Password does not match for operator '" + operatorName +
					"'. Number of failed login attempts: " + failedLogins);
			managementLoginResult.setErrorMessage("Incorrect password");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.OPERATOR_CREDENTIALS);
			managementLoginResult.setDetails("Password does not match for operator " + operatorName);
			return managementLoginResult;
		}

		return verifyManagementLogin(kernelX509Certificate, operatorName, isGUILogin);
	}
	
	/**
	 * IAM already authenticated operator, we just need to get the corresponding certificate and set all other necessary data. 
	 * 
	 * @param operatorName
	 * 
	 * @return
	 */
	@Transactional
	public ManagementLoginResult verifyManagementLoginWithIam(String operatorName) {

		ManagementLoginResult managementLoginResult = new ManagementLoginResult();

		if (operatorName == null) {
			logger.info("Login failed. Operatorname missing.");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.IAM_MISSING_OPERATOR);
			managementLoginResult.setDetails("Operatorname missing.");
			return managementLoginResult;
		}
		KernelX509Certificate kernelX509Certificate = x509CertificateLogic.getOperatorCertificate(operatorName);
		if (kernelX509Certificate == null) {
			logger.info("Login failed. Operator's certificate not found: " + operatorName);
			managementLoginResult.setPrincipalName(operatorName); // give more details in audit to the user, who tries to login
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("Operator's certificate not found: " + operatorName);
			return managementLoginResult;
		} else {
			operatorName = kernelX509Certificate.getName();
			managementLoginResult.setPrincipalName(operatorName);
		}

		return verifyManagementLogin(kernelX509Certificate, operatorName,false);
	}
	
	/**
	 * Logins to management gui, checks first if user is eligible to login,
	 * if it is ok, update last login date in 'lastUsed' field and returns.
	 * @param userCertificate
	 * @param isSoapRequest
	 * @return
	 */
	@Transactional
	public ManagementLoginResult verifyManagementLoginWithUserCert(java.security.cert.X509Certificate userCertificate, boolean isSoapRequest) {
		ManagementLoginResult managementLoginResult  = new ManagementLoginResult();
		
		if (userCertificate == null) {
			logger.info("Login failed. No certificate provided.");
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("No certificate provided");
			return managementLoginResult;
		}

		X500Principal principal = userCertificate.getSubjectX500Principal();
		String principalName = principal.getName(X500Principal.RFC2253);
		
		KernelX509Certificate kernelX509Certificate;
		try {
			kernelX509Certificate = retrieveX509Certificate(userCertificate.getIssuerX500Principal(), userCertificate.getSerialNumber());
		} catch (RuntimeException e) {
			logger.warn("Login failed" + (isSoapRequest ? " (SOAP)" : "") +
					": Error retrieving certificate for " + principalName + "; serialNumber=" + userCertificate.getSerialNumber(), e);
			managementLoginResult.setErrorCode(VerifyLoginResult.ErrorCode.CERTIFICATE_ERROR);
			managementLoginResult.setDetails("Error retrieving certificate for " + principalName +
					"; serialNumber=" + userCertificate.getSerialNumber());
			return managementLoginResult;
		}
		
		try {
			tenantCtx.initTenantInSessionContext(kernelX509Certificate.getKsTid());
		} catch (KernelTenantException e1) {
			logger.warn("Could not initialize Tenant", e1);
			ssmsAudit.doAuditLoginFailure(KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, principalName, e1.getMessage());
			managementLoginResult.setErrorMessage(e1.getMessage());
			return managementLoginResult;
		}

		return verifyManagementLogin(kernelX509Certificate, principalName, !isSoapRequest);
	}

	private void processSuccessfulLogin(KernelX509Certificate kernelX509Certificate) {
		if (updateLoginDate.isUpdateLoginDate()) {
			getCertExt(kernelX509Certificate).setLastUsed(new Date());
			// #49686 only count failed login attempts since last successful login
			getCertExt(kernelX509Certificate).setFailedLogins((short) 0);
		}
	}

	private KernelX509CertificateExtension getCertExt(KernelX509Certificate kernelX509Certificate) {
		KernelX509CertificateExtension certExtension = kernelX509Certificate.getCertificateExtension();

		if (certExtension == null) {
			certExtension = new KernelX509CertificateExtension();
			certExtension.setId(kernelX509Certificate.getId());
			kernelX509Certificate.setCertificateExtension(certExtension);
			em.merge(kernelX509Certificate);
			em.persist(certExtension);
		}

		return certExtension;
	}

	private short processFailedLogin(KernelX509Certificate kernelX509Certificate) {
		KernelX509CertificateExtension ext = getCertExt(kernelX509Certificate);
		short oldCounter = ext.getFailedLogins();

		if (oldCounter < Short.MAX_VALUE) {
			short newCounter = (short) (oldCounter + 1);
			ext.setFailedLogins(newCounter);
			return newCounter;
		} else {
			// we only increase counter up to its maximum
			return oldCounter;
		}
	}
}
