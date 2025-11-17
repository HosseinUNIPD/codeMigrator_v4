package com.kobil.ssms.kernel.logic.logic.tenant;

import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_CA_KEY_STORE;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_COMMON_NAME;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_CONTACT_PHONE;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_COUNTRY_CODE;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_EMAIL;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_NEW_TENANT_ID;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_ORGANIZATION;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_PASS_PHRASE;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.INVALID_TENANT_ID;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.MASTER_MUST_BE_SHARED;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.PASS_PHRASES_NOT_SAME;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.TENANT_ALREADY_EXIST;
import static com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode.TENANT_NOT_FOUND;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Permission;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import iaik.utils.RFC2253NameParserException;
import com.kobil.ssms.kernel.logic.logic.dbresources.TextResourceLogicException;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.hibernate.internal.SessionImpl;
import org.jboss.weld.interceptor.util.proxy.TargetInstanceProxy;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.logic.entity.KernelRole_;
import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.entity.KernelTenantBase_;
import com.kobil.ssms.kernel.logic.entity.KernelTenantRolePermissionReferenceData;
import com.kobil.ssms.kernel.logic.entity.KernelTenantRoleReferenceData;
import com.kobil.ssms.kernel.logic.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.X500;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbresources.LocaleUtils;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.interfaces.asm.AsmInterface;
import com.kobil.ssms.kernel.logic.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.logic.permission.SimplePermission;
import com.kobil.ssms.kernel.logic.logic.role.KernelRoleException;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.KeyContainerTypes;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantCertificateException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.logic.util.HibernateUtils;
import com.kobil.ssms.kernel.logic.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.logic.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.logic.resources.SSMSMessages;
import com.kobil.ssms.pkitool.logic.InternalX509CA;
import com.kobil.utils.FileUtils;
import com.kobil.utils.ValidationUtils;

import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.CertificateBag;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.x509.X509ExtensionException;

@ApplicationScoped
public class KernelTenantLogic implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4140396811589337052L;

	private static final Logger logger = LogManager.getLogger(KernelTenantLogic.class);

	private static final String MSG_TENANT_NOT_FOUND = "Tenant with tenantId[%s] not found.";
	private static final String MSG_TENANT_PASSIVE = "Tenant[%s] is Passive.";
	private static final String MSG_TENANT_SUSPENDED = "Tenant[%s] has been suspended.";
	private static final String MSG_TENANT_ALREADY_EXISTS = "Tenant already exists.";
	private static final String MESSAGE_INVALID_KS_TENANT_ID = "kernel.tenant.warning.message.invalid.ks.tenant.id";

	private static final int LOGIN_ID_MAX_LEN = 64;

	@Inject
	EntityManager em;

	@Inject
	X509CertificateLogic x509CertificateLogic;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	DefaultTenant defaultTenant;

	@Inject
	ReadonlyEntityManager readonlyEntityManager;

	@Inject
	Instance<AsmInterface> asmInterface;

	@Inject
	private transient LocaleBean locale;

	@Inject
	private SsmsAudit ssmsAudit;

	@Inject
	transient RolePermissionLogic rolePermissionLogic;

	@Inject
	EventRequestLogic eventRequestLogic;

	@Inject
	EntityManagerProducer  entityManagerProducer;
	/**
	 * Validates and returns {@link KernelTenant} object for given Tenant-ID
	 * {@code ksTenantId}. If given Tenant-ID({@code ksTenantId}) is null,
	 * it returns default Tenant.
	 * 
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 * @return The {@link KernelTenant} object.
	 * @throws KernelTenantException		If tenant has been suspended or deactivated.
	 * @throws KernelTenantRuntimeException	If default tenant not found.  
	 */
	public KernelTenant validateAndGetTenant(@Nullable UUID ksTenantId) throws KernelTenantException {
		KernelTenant kernelTenant = getTenantOrDefault(ksTenantId);
		validateTenant(kernelTenant);
		return kernelTenant;
	}

	/**
	 * Validates and returns {@link KernelTenant} object for given Tenant-ID
	 * {@code tenantId}. If given Tenant-ID({@code tenantId}) is null, then
	 * it returns default Tenant.
	 * 
	 * @param tenantId Tenant Login ID
	 * @return The {@link KernelTenant} object.
	 * @throws KernelTenantException		If tenant has been suspended or deactivated.
	 * @throws KernelTenantRuntimeException	If default tenant not found.  
	 */
	public KernelTenant validateAndGetTenant(@Nullable String tenantId) throws KernelTenantException {
		KernelTenant kernelTenant = getTenantOrDefault(tenantId);
		validateTenant(kernelTenant);
		return kernelTenant;
	}

	/**
	 * Validates with <b>less restrictions<b> and returns {@link KernelTenant} object for given Tenant-ID
	 * {@code ksTenantId}. If given Tenant-ID({@code ksTenantId}) is null,
	 * it returns default Tenant.
	 * 
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 * @return The {@link KernelTenant} object.
	 * @throws KernelTenantException		If tenant has been deactivated(Passive).
	 * @throws KernelTenantRuntimeException	If default tenant not found.  
	 */
	public KernelTenant validateAndGetTenantLight(@Nullable UUID ksTenantId) throws KernelTenantException {
		KernelTenant kernelTenant = getTenantOrDefault(ksTenantId);
		if (TenantStatus.INACTIVE.equals(kernelTenant.getStatus())) {
			throw new KernelTenantException(ErrorCode.TENANT_PASSIVE,
					String.format(MSG_TENANT_PASSIVE, kernelTenant.getTenantId()));
		}
		return kernelTenant;
	}

	/**
	 * Validates with <b>less restrictions<b> and returns {@link KernelTenant} object for given Tenant-ID
	 * {@code tenantId}. If given Tenant-ID({@code tenantId}) is null, then
	 * it returns default Tenant.
	 * 
	 * @param tenantId Tenant Login ID
	 * @return The {@link KernelTenant} object.
	 * @throws KernelTenantException		If tenant has been deactivated.
	 * @throws KernelTenantRuntimeException	If default tenant not found.  
	 */
	public KernelTenant validateAndGetTenantLight(@Nullable String tenantId) throws KernelTenantException {
		KernelTenant kernelTenant = getTenantOrDefault(tenantId);
		if (TenantStatus.INACTIVE.equals(kernelTenant.getStatus())) {
			throw new KernelTenantException(ErrorCode.TENANT_PASSIVE,
					String.format(MSG_TENANT_PASSIVE, kernelTenant.getTenantId()));
		}
		return kernelTenant;
	}

	/**
	 * Returns {@link KernelTenant} object for given Tenant-ID({@code ksTenantId}).
	 * If given Tenant-ID({@code ksTenantId}) is {@code null}, it returns default tenant.
	 * 
	 * @param ksTenantId
	 * @return The {@link KernelTenant} object
	 * @throws KernelTenantException If Tenant not found.
	 */
	public KernelTenant getTenantOrDefault(@Nullable UUID ksTenantId) throws KernelTenantException {
		KernelTenant kernelTenant;
		if (ksTenantId == null) {
			kernelTenant = defaultTenant.get();
		} else {
			kernelTenant = getKernelTenantByKsTenantId(ksTenantId);
		}

		if (kernelTenant == null) {
			throw new KernelTenantException(TENANT_NOT_FOUND,
					String.format(MSG_TENANT_NOT_FOUND, ksTenantId));
		}
		return kernelTenant;
	}

	private KernelTenant getTenantOrDefault(String tenantId) throws KernelTenantException {
		KernelTenant kernelTenant;
		if (ValidationUtils.checkNullOrEmpty(tenantId)) {
			kernelTenant = defaultTenant.get();
			logger.trace(() -> String.format("Default-Tenant:%s, will be in-use.", kernelTenant.getTenantId()));
		} else {
			kernelTenant = getKernelTenantByTenantId(tenantId);
		}

		if (kernelTenant == null) {
			throw new KernelTenantException(TENANT_NOT_FOUND,
					String.format(MSG_TENANT_NOT_FOUND, tenantId));
		}
		return kernelTenant;
	}

	private void validateTenant(@Nonnull KernelTenant kernelTenant) throws KernelTenantException {

		if (TenantStatus.INACTIVE.equals(kernelTenant.getStatus())) {
			throw new KernelTenantException(ErrorCode.TENANT_PASSIVE,
					String.format(MSG_TENANT_PASSIVE, kernelTenant.getTenantId()));
		}

		if (kernelTenant.isSuspended()) {
			throw new KernelTenantException(ErrorCode.TENANT_SUSPENDED,
					String.format(MSG_TENANT_SUSPENDED, kernelTenant.getTenantId()));
		}
	}
	
	/**
	 * Gets all tenants without any filter with {@link TenantStatus} != {@link TenantStatus#INACTIVE}
	 * 
	 * @return
	 *
	 */
	public List<KernelTenant> getAllActiveKernelTenants() {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelTenant> criteriaQuery = cb.createQuery(KernelTenant.class);
		Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);
		criteriaQuery.select(root);
		criteriaQuery.where(cb.notEqual(root.get(KernelTenant_.status), TenantStatus.INACTIVE));
		return em.createQuery(criteriaQuery).getResultList();
	}

	/**
	 * @return NOT_PASSIVE and SHARED tenants
	 *
	 */
	public List<KernelTenant> getKernelTenants() {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelTenant> criteriaQuery = cb.createQuery(KernelTenant.class);

		Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);
		CriteriaQuery<KernelTenant> select = criteriaQuery.select(root);
		Predicate isShared = cb.equal(root.get(KernelTenant_.shared), Boolean.TRUE);
		Predicate active = cb.notEqual(root.get(KernelTenant_.status), TenantStatus.INACTIVE);
		select.where(cb.and(isShared, active));
		criteriaQuery.orderBy(cb.asc(root.get(KernelTenant_.createDate)));
		return em.createQuery(criteriaQuery).getResultList();
	}

	/**
	 * @return
	 * @throws KernelTenantException
	 */
	public List<KernelTenant> getAllKernelTenantsWithoutFilter() throws KernelTenantException {
		return getAllKernelTenantsWithoutFilter(null, null, null).getValues();
	}
	
	/**
	 * @param allowedSortColumns 
	 * @param rangeParams
	 * @param orderInput
	 * @return
	 * @throws KernelTenantException
	 */
	public RangeResponse<KernelTenant> getAllKernelTenantsWithoutFilter(Map<String, JPAFilterColumnInfo> allowedSortColumns,
			RangeParams rangeParams, OrderInput orderInput) throws KernelTenantException {
		
		RangeResponse<KernelTenant> rangeResult = new RangeResponse<>();

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if (orderInput != null) {
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedSortColumns.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw new KernelTenantException(ErrorCode.ORDER_FIELD_INVALID,
						"sorting field [" + orderInput.getField() + "] is not allowed");
			}
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		Integer limit = null;
		if (rangeParams != null) {
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelTenant> criteriaQuery = cb.createQuery(KernelTenant.class);
		Root<KernelTenant> root = criteriaQuery.from(KernelTenant.class);
		criteriaQuery.select(root);

		Expression<?> expression = null;
		boolean ascesing = true;

		if (orderInput != null) {
			expression = JPAFilterFactory.getExpression(root, jpaSortingColumnInfo);
			ascesing = orderInput.isAscending();
			rangeResult.setOrder(new OrderResult(orderInput));
		} else {
			expression = root.get(KernelTenant_.id);
			OrderResult order = new OrderResult("id", true);
			rangeResult.setOrder(order);
		}

		if (ascesing)
			criteriaQuery.orderBy(cb.asc(expression));
		else
			criteriaQuery.orderBy(cb.desc(expression));

		TypedQuery<KernelTenant> typedQuery = em.createQuery(criteriaQuery);

		if (rangeParams != null) {
			typedQuery.setFirstResult(rangeParams.getFrom());
			typedQuery.setMaxResults(limit + 1);
		}

		List<KernelTenant> result = typedQuery.getResultList();

		if (rangeParams != null && result != null && result.size() > limit) {
			rangeResult.setMoreExist(true);
			result.remove(limit.intValue());
		}

		rangeResult.setValues(result);
		return rangeResult;
	}

	@Transactional
	public PKCS12 generateSuperAdminSSLClientCertificate(final UUID tenantID, final String commonName,
			final String organization, final String countryCode, final String passPhrase,
			final String caKeyStorePassphrase, final String email)
			throws KernelTenantCertificateException {

		if(tenantID == null){
			throw new IllegalArgumentException("tenantID must not be null");
		}

		ValidationUtils.validateNonEmptyString(commonName, "commonName must not be null or empty");
		ValidationUtils.validateNonEmptyString(organization, "organization must not be null or empty");
		ValidationUtils.validateNonEmptyString(countryCode, "countryCode must not be null or empty");
		ValidationUtils.validateNonEmptyString(passPhrase, "passPhrase must not be null or empty");
		ValidationUtils.validateNonEmptyString(caKeyStorePassphrase, "caKeyStorePassphrase must not be null or empty");
		ValidationUtils.validateNonEmptyString(email, "email must not be null or empty");

		KeySubjectInfo ksInfo;
		try {
			ksInfo = x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA);
		} catch (LogicLayerInternalErrorException e) {
			throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
					"Failed to retrieve the ca certificate private key", e);
		}

		PKCS12 sslClientCertificate;
		tenantCtx.switchTenant(tenantID);
		try {
			int superAdminRoleId = kernelRoleLogic.getRoleIDByName(KernelRoles.SUPER_ADMIN, true, true);
			logger.info("superAdminRoleId=" + superAdminRoleId);
			if (superAdminRoleId <= 0) {
				throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INVALID_ROLE_NAME,
						"Failed to fetch id of SuperAdmin.");
			}
			sslClientCertificate = InternalX509CA.getSSLClient(commonName, organization, countryCode, passPhrase,
					ksInfo.getKey(), caKeyStorePassphrase);

			// write tenant super_admin SSL_CLIENT cert to db
			this.writeEEKeyStoreIntoDatabase(sslClientCertificate, passPhrase, superAdminRoleId, email, commonName);

			return sslClientCertificate;

		} catch (CertificateException | NoSuchAlgorithmException | CodingException | X509ExtensionException |
				PKCSException | InvalidKeyException | LogicLayerException | RFC2253NameParserException e) {
			throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
					"Failed to create the remote console certificate", e);
		} finally {
			tenantCtx.switchBackToCurrentTenant();
		}
	}

	public UUID updateMasterTenantName(String masterTenantName) {

		KernelTenant tenantToAdd = masterTenant.getMasterTenant();
		try {
			tenantToAdd.setTenantId(masterTenantName.trim());
			em.merge(tenantToAdd);
			em.flush();
		} catch (PersistenceException e) {
			logger.warn("Failed to update master tenant name to " + masterTenantName.trim(), e);
		}

		return tenantToAdd.getId();
	}

	@Transactional
	void writeEEKeyStoreIntoDatabase(final PKCS12 eeKeyStore, String passPhrase, int roleId, String email, String name)
			throws KernelTenantCertificateException {

		ValidationUtils.validateNotNull(eeKeyStore, "eeKeyStore must not be null");
		ValidationUtils.validateNonEmptyString(passPhrase, "passPhrase must not be null or empty");

		KernelX509Certificate eeCertEntity = createKernelX509Certificate(eeKeyStore, passPhrase.toCharArray());
		eeCertEntity.setRoleId(roleId);
		eeCertEntity.setEmail(email);
		eeCertEntity.setName(name);
		if(tenantCtx.isCurrentTenantMaster()){
			eeCertEntity.setKsTid(tenantCtx.getKsTenantId());
		}
		try {
			eeCertEntity.setPassword(DatabaseEncryption.encryptDbData(passPhrase.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception e) {
			logger.error("couldn't encrypt password", e);
		}
		em.persist(eeCertEntity);
	}

	private static KernelX509Certificate createKernelX509Certificate(final PKCS12 p12, final char[] keypass)
			throws KernelTenantCertificateException {

		if (p12 == null) {
			throw new IllegalArgumentException("Parameter for PKCS12 keystore must not be null.");
		}

		if (keypass == null || keypass.length < 1) {
			throw new IllegalArgumentException("Parameter for PKCS12 keystore passphrase must not be null/empty.");
		}

		try {
			p12.decrypt(keypass);
		} catch (PKCSException e) {
			throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.P12_DECRYPT_FAILED,
					e.getMessage(), e);
		}

		// Get cert data ... if the p12 is already decrypted
		CertificateBag[] certBags = p12.getCertificateBags();
		if (certBags.length != 1) {
			throw new IllegalArgumentException("the p12 contained an invalid number of certificates: " + certBags.length);
		}

		X509Certificate cert = certBags[0].getCertificate();

		KernelX509Certificate x509Certificate = new KernelX509Certificate();
		KernelX509CertificatePK x509CertificatePK = new KernelX509CertificatePK();

		//create and fill the certificate's primary key
		if (cert.getIssuerX500Principal() != null) {
			x509CertificatePK.setIssuerDN(cert.getIssuerX500Principal().getName(X500.DN_STRING_FORMAT));
		}

		x509CertificatePK.setCertSN(String.format("%032d", cert.getSerialNumber()));
		// fill the certificate entity
		x509Certificate.setId(x509CertificatePK);
		if (cert.getSubjectX500Principal() != null) {
			x509Certificate.setSubjectDN(cert.getSubjectX500Principal().getName(X500.DN_STRING_FORMAT));
		}

		x509Certificate.setNotBefore(cert.getNotBefore());
		x509Certificate.setNotAfter(cert.getNotAfter());
		x509Certificate.setProfile(CertificateProfiles.X509_SSL_CLIENT.name());
		x509Certificate.setState(CertificateStates.PRODUCED.toString());
		x509Certificate.setBlocked(false);

		// Don't need to set Name, Role and Email for the certificate here.
		try {
			x509Certificate.setCert(cert.getEncoded());
		} catch (CertificateEncodingException e) {
			throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
					"Error encoding certificate." + e.getMessage(), e);
		}
		try {
			x509Certificate.setPrivateKey(DerCoder.encode(p12.toASN1Object()));
		} catch (PKCSException e) {
			throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
					"Failed to set the client certificate to the entity bean: " + e.getMessage(), e);
		}
		x509Certificate.setPrivateKeyType(KeyContainerTypes.PKCS12.name());

		return x509Certificate;
	}

	public void storeCertificateOnFileSystem(PKCS12 p12, String tenantLoginId) throws KernelTenantCertificateException {
		try {
			if (p12 != null) {
				byte[] privateKey = DerCoder.encode(p12.toASN1Object());
				String fileName = String.format("SSMS_%s_superadmin_certificate.p12", tenantLoginId);
				File backupFolderPath = new File(SettingsProducer.getSsmsInstall() + "/backup/portal");

				if (!backupFolderPath.exists()) {
					boolean flag = backupFolderPath.mkdirs();
					if (!flag) {
						throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
								"Failed to create backupFolder: " + backupFolderPath.getAbsolutePath());
					}
				}
				File clientCertFile = new File(backupFolderPath, fileName);
				if (clientCertFile.exists()) {
					boolean flag = clientCertFile.delete();
					if (!flag) {
						throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
								"Failed to delete client certificate: " + clientCertFile.getAbsolutePath());
					}
				}
				logger.info("write certificate to file " + clientCertFile.getAbsolutePath());
				FileUtils.writeBinaryToFile(clientCertFile, privateKey);
			}
		} catch (PKCSException | IOException e) {
			throw new KernelTenantCertificateException(KernelTenantCertificateException.ErrorCode.INTERNAL_SERVER_ERROR,
					"Failed to store client certificate : " + e.getMessage(), e);
		}
	}

	/**
	 * @return
	 * @throws KernelRoleException
	 * 
	 * @Deprecated - KernelRoleLogic should be used
	 */
	@Deprecated
	public List<KernelRole> getAllRolesByTenant() throws KernelRoleException {
		return getAllRolesByTenant(null, null, null).getValues();
	}

	/**
	 * @param allowedFilters
	 * @param rangeParams
	 * @param orderInput
	 * @return
	 * @throws KernelRoleException
	 * 
	 * @Deprecated - KernelRoleLogic should be used
	 */
	@Deprecated
	public RangeResponse<KernelRole> getAllRolesByTenant(Map<String, JPAFilterColumnInfo> allowedFilters,
			RangeParams rangeParams, OrderInput orderInput) throws KernelRoleException {
		RangeResponse<KernelRole> rangeResult = new RangeResponse<>();

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if (orderInput != null) {
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedFilters.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw new KernelRoleException(KernelRoleException.ErrorCode.ORDER_FIELD_INVALID,
						"sorting field [" + orderInput.getField() + "] is not allowed");
			}
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		Integer limit = null;
		if (rangeParams != null) {
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelRole> cQuery = cb.createQuery(KernelRole.class);
		Root<KernelRole> root = cQuery.from(KernelRole.class);

		cQuery.select(root);
		Predicate tenantPredicate = cb.equal(root.get(KernelTenantBase_.ksTid), tenantCtx.getKsTenantId());
		cQuery.where(tenantPredicate);

		Expression<?> expression = null;
		boolean ascesing = true;

		if (orderInput != null) {
			expression = JPAFilterFactory.getExpression(root, jpaSortingColumnInfo);
			ascesing = orderInput.isAscending();
			rangeResult.setOrder(new OrderResult(orderInput));
		} else {
			expression = root.get(KernelRole_.role);
			OrderResult order = new OrderResult("role", true);
			rangeResult.setOrder(order);
		}

		if (ascesing)
			cQuery.orderBy(cb.asc(expression));
		else
			cQuery.orderBy(cb.desc(expression));

		TypedQuery<KernelRole> typedQuery = em.createQuery(cQuery);
		if (rangeParams != null) {
			typedQuery.setFirstResult(rangeParams.getFrom());
			typedQuery.setMaxResults(limit + 1);
		}

		List<KernelRole> result = typedQuery.getResultList();
		if (rangeParams != null && result != null && result.size() > limit) {
			rangeResult.setMoreExist(true);
			result.remove(limit.intValue());
		}

		rangeResult.setValues(result);

		return rangeResult;
	}

	/**
	 * Generates ASM certificates and imports all CAs to SVM (if modules are installed).
	 *
	 * @param caPassPhrase	The SSMS CA pass phrase.
	 * @param tenantId	created for which tenant.
	 *
	 * @throws CACreationLogicException if something goes wrong
	 */
	public void generateAsmCAsAndImportToSvm(AsmInterface asm, String caPassPhrase, UUID tenantId)
			throws CACreationLogicException {

		// generate ASM CAs
		tenantCtx.switchTenant(tenantId);
		try {
			asm.generateAndImportAsmCAfromMaster(caPassPhrase.toCharArray());
		} finally {
			tenantCtx.switchBackToCurrentTenant();
		}
	}

	private void storeUserLockReasonsToDbTextResources(AsmInterface asm, UUID tenantId)
			throws TextResourceLogicException {

		tenantCtx.switchTenant(tenantId);
		try {
			asm.storeUserLockReasonsToDbTextResources();
		} finally {
			tenantCtx.switchBackToCurrentTenant();
		}
	}

	/**
	 * Gets the ASM interface, if ASM module is installed.
	 *
	 * @return	The ASM interface, if ASM is installed, else null.
	 */
	public AsmInterface getInterface() {

		if (asmInterface == null) {
			return null;
		}

		// we just want the interface for ASM. if other modules implement this interface, we ignore them
		for (AsmInterface asm : asmInterface) {
			if (asm.getModuleID() == AsmInterface.Modules.ASM) {
				return asm;
			}
		}

		return null;
	}

	public void enableFilter(UUID toChangeFilterParam) {
		Session session;
		if (em instanceof SessionImpl) {
			session = em.unwrap(Session.class);
		} else {
			session = ((EntityManager) ((TargetInstanceProxy) em).getTargetInstance()).unwrap(Session.class);
		}
		String filterName = "tenantFilter";
		if (DatabaseTypes.POSTGRESQL.equals(entityManagerProducer.getDBMSType())) {
			filterName = filterName + "PostgreSQL";
		}
		Filter filterManaged = session.enableFilter(filterName);
		filterManaged.setParameter("ks_tid", toChangeFilterParam);
		filterManaged.validate();
	}

	public KernelTenant getKernelTenantByTenantId(String tenantId) throws KernelTenantException {
		// Sanitize call: When postgresSql is used, we'd run into NullPointerException otherwise 
		if (tenantId == null) {
			return null;
		}

		CriteriaBuilder cb = readonlyEntityManager.getCriteriaBuilder();
		CriteriaQuery<KernelTenant> cQuery = cb.createQuery(KernelTenant.class);
		Root<KernelTenant> root = cQuery.from(KernelTenant.class);
		cQuery.where(cb.equal(root.get(KernelTenant_.tenantId), tenantId));

		if (DatabaseTypes.POSTGRESQL.equals(entityManagerProducer.getDBMSType())) {
			cQuery.where(cb.equal(cb.lower(root.get(KernelTenant_.tenantId)), tenantId.toLowerCase()));
		} else {
			cQuery.where(cb.equal(root.get(KernelTenant_.tenantId), tenantId));
		}

		try {
			Map<String, Object> hints = new HashMap<>();
			hints.put(HibernateUtils.CACHEABLE, true);
			hints.put(HibernateUtils.CACHE_REGION, KernelTenant.QUERY_REGION_LOGIN_ID);
			return readonlyEntityManager.getSingleResultUsingHints(cQuery, hints);
		} catch (NoResultException | EntityNotFoundException e) {
			return null;
		}
	}

	public String getTenantLoginIdByTenantId(UUID ksTenantId) throws KernelTenantException {
		KernelTenant kernelTenant = getKernelTenantByKsTenantId(ksTenantId);
		return kernelTenant.getTenantId();
	}

	public UUID getKsTenantIdByTenantId(String tenantId) throws KernelTenantException {
		if (ValidationUtils.checkNullOrEmpty(tenantId)) {
			throw new KernelTenantException(INVALID_TENANT_ID, "TenantLoginId must not be null or empty.");
		}
		CriteriaBuilder cb = readonlyEntityManager.getCriteriaBuilder();
		CriteriaQuery<UUID> cQuery = cb.createQuery(UUID.class);
		Root<KernelTenant> root = cQuery.from(KernelTenant.class);
		cQuery.select(root.get(KernelTenant_.id));
		cQuery.where(cb.equal(root.get(KernelTenant_.tenantId), tenantId));
		try {
			return readonlyEntityManager.getSingleResult(cQuery);
		} catch (NoResultException | EntityNotFoundException e) {
			return null;
		}
	}

	public KernelTenant getKernelTenantByKsTenantId(UUID ksTenantId) throws KernelTenantException {
		validateKsTenantId(ksTenantId);
		KernelTenant kernelTenant = readonlyEntityManager.find(KernelTenant.class, ksTenantId);
		//if readonlyEntityManager has no tenant we are trying to find it in em transaction(for addTenant functionality)
		return kernelTenant != null ? kernelTenant : em.find(KernelTenant.class, ksTenantId);
	}

	public KernelTenant getTenantByIdAndValidateLight(UUID ksTenantId) throws KernelTenantException {
		KernelTenant kernelTenant = getKernelTenantByKsTenantId(ksTenantId);
		if (kernelTenant == null) {
			throw new KernelTenantException(TENANT_NOT_FOUND,
					String.format(MSG_TENANT_NOT_FOUND, ksTenantId));
		}
		if (TenantStatus.INACTIVE.equals(kernelTenant.getStatus())) {
			throw new KernelTenantException(ErrorCode.TENANT_PASSIVE,
					String.format(MSG_TENANT_PASSIVE, kernelTenant.getTenantId()));
		}
		return kernelTenant;
	}

	/**
	 * validate tenant login ID.
	 *
	 * @param tenantId
	 * @throws KernelTenantException
	 */
	public void validateTenantId(String tenantId) throws KernelTenantException {
		if (ValidationUtils.checkNullOrEmpty(tenantId)) {
			throw new KernelTenantException(INVALID_TENANT_ID, "Invalid tenant Id.");
		}

		if (tenantId.length() > LOGIN_ID_MAX_LEN) {
			throw new KernelTenantException(INVALID_TENANT_ID,
					"Tenant-ID exceeds maximum limit of " + LOGIN_ID_MAX_LEN + " characters.");
		}

		String pattern = "[a-zA-Z0-9\\-]+";
		if (!tenantId.matches(pattern)) {
			throw new KernelTenantException(INVALID_TENANT_ID, "Invalid tenant Id: " + tenantId);
		}
	}

	private void validateNewTenantId(String tenantId) throws KernelTenantException {
		try {
			validateTenantId(tenantId);
		} catch (KernelTenantException e) {
			throw new KernelTenantException(INVALID_NEW_TENANT_ID, e.getMessage());
		}
	}

	/**
	 *
	 * @param ksTenantId (it's the primary key value of the database table kernel_tenants by the column name ks_id)
	 * @throws KernelTenantException
	 */
	public void validateKsTenantId(UUID ksTenantId) throws KernelTenantException {
		if (ksTenantId == null) {
			throw new KernelTenantException(INVALID_TENANT_ID, SSMSMessages.getMessage(MESSAGE_INVALID_KS_TENANT_ID, locale.getLocale()));
		}
	}

	@Transactional
	public TenantBaseModel createTenantBase(KernelTenantOperator kernelTenantOperator)
			throws KernelTenantException, CACreationLogicException, KernelTenantCertificateException,
			RolePermissionLogicException, TextResourceLogicException {

		TenantBaseModel result = new TenantBaseModel();

		UUID savedTenantId = addTenant(kernelTenantOperator);

		if (savedTenantId == null) {
			throw new KernelTenantException(ErrorCode.GENERAL_ERROR,
					String.format("Could not add Tenant[%s].", kernelTenantOperator.getKernelTenant().getTenantId()));
		}

		try {
			tenantCtx.switchTenant(savedTenantId);
			result.setRoles(createTenantInitialRolesAndPermissions());
		} finally {
			tenantCtx.switchBackToCurrentTenant();
		}

		generateSuperAdminSSLClientCertificate(savedTenantId, kernelTenantOperator);

		// generate and import CAs to SVM if ASM module exists
		AsmInterface asm = getInterface();
		if (asm != null) {
			generateAsmCAsAndImportToSvm(asm, kernelTenantOperator.getOperator().getCaKeyStorePassphrase(), savedTenantId);
			storeUserLockReasonsToDbTextResources(asm, savedTenantId);
		}

		result.setTenantId(savedTenantId);
		return result;
	}

	private void generateSuperAdminSSLClientCertificate(UUID savedTenantId , KernelTenantOperator kernelTenantOperator)
			throws KernelTenantCertificateException {
		generateSuperAdminSSLClientCertificate(savedTenantId,
				kernelTenantOperator.getOperator().getCommonName(),
				kernelTenantOperator.getOperator().getOrganization(),
				kernelTenantOperator.getOperator().getCountryCode(),
				kernelTenantOperator.getOperator().getPassPhrase(),
				kernelTenantOperator.getOperator().getCaKeyStorePassphrase(),
				kernelTenantOperator.getKernelTenant().getContactEmail());
	}

	private List<KernelTenantRoleReferenceData> getKernelTenantRolesReferenceData() {
		CriteriaQuery<KernelTenantRoleReferenceData> cQuery = em.getCriteriaBuilder()
				.createQuery(KernelTenantRoleReferenceData.class);
		Root<KernelTenantRoleReferenceData> root = cQuery.from(KernelTenantRoleReferenceData.class);
		cQuery.select(root);
		return em.createQuery(cQuery).getResultList();
	}

	private Map<Integer, List<Permission>> getAssignedPermissionsOfRole() {		
		Map<Integer, List<Permission>> rolePermissionsMap = new HashMap<>();
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelTenantRolePermissionReferenceData> cQuery = cb.createQuery(KernelTenantRolePermissionReferenceData.class);
		Root<KernelTenantRolePermissionReferenceData> root = cQuery.from(KernelTenantRolePermissionReferenceData.class);
		cQuery.select(root);

		List<KernelTenantRolePermissionReferenceData> list = em.createQuery(cQuery).setHint(HibernateUtils.CACHEABLE, true).getResultList();

		for (KernelTenantRolePermissionReferenceData data : list) {
			Integer roleId = data.getId().getRoleID();
			
			List<Permission> rolePermissionsList = rolePermissionsMap.get(roleId);
			if(rolePermissionsList == null ) {
				rolePermissionsList = new ArrayList<>();
				rolePermissionsMap.put(roleId, rolePermissionsList);
			}
			rolePermissionsList.add(new SimplePermission(data.getId().getPermission()));
		}
		return Collections.unmodifiableMap(rolePermissionsMap);
	}
	
	private Set<Integer> createTenantInitialRolesAndPermissions() throws RolePermissionLogicException {
		List<KernelRolePermissionPK> newRolePermissions = new ArrayList<>();
		// Get data for all roles at once 
		Map<Integer, List<Permission>> rolePermossionsMap = getAssignedPermissionsOfRole();
		for (KernelTenantRoleReferenceData tenantRole : getKernelTenantRolesReferenceData()) {
			String roleName = tenantRole.getRole();
			int roleId = tenantRole.getId();
			kernelRoleLogic.addRole(roleName, true, true, false); // add a system role
			logger.info("Reference role added: " + roleName);

			// update role permissions according to selected role to copy the role permission assignments of
			List<KernelRole> newRoleList = kernelRoleLogic.getKernelRoles(roleName, true, true);
			if (newRoleList.isEmpty()) {
				throw new RolePermissionLogicException(RolePermissionLogicException.RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
						String.format("Role [%s] could not be found.", roleName));
			}
			KernelRole newRole = newRoleList.get(0);
			int newRoleId = newRole.getId();

			logger.info("Try to add role permission of role id:{}", roleId);
			List<Permission> permsOfRoleToCopyFrom = rolePermossionsMap.get(roleId);
			if (CollectionUtils.isEmpty(permsOfRoleToCopyFrom)) {
				logger.error("Failed to add role permissions of role with id {} to new role {}, id {}", roleId, newRole.getRole(), newRoleId);
				throw new RolePermissionLogicException(RolePermissionLogicException.RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
						"Adding the role was successful but adding the role permissions failed.");
			}

			permsOfRoleToCopyFrom.forEach(copyPerm -> newRolePermissions.add(new KernelRolePermissionPK(newRoleId, copyPerm.getName())));
		}

		return rolePermissionLogic.addRolePermissions(newRolePermissions);
	}
	
	@Transactional
	public UUID addTenant(KernelTenantOperator kernelTenantOperator) throws KernelTenantException {
		return addOrUpdateTenantWithoutDBTransaction(kernelTenantOperator, true);
	}

	@Transactional
	public UUID updateTenant(KernelTenantOperator kernelTenantOperator) throws KernelTenantException {
		return addOrUpdateTenantWithoutDBTransaction(kernelTenantOperator, false);
	}

	private UUID addOrUpdateTenantWithoutDBTransaction(KernelTenantOperator kernelTenantOperator, boolean addition)
			throws KernelTenantException {
		validateKernelTenantOperator(kernelTenantOperator, addition);

		validateDefaultTenantAlreadyExist(kernelTenantOperator);

		KernelTenant newOrModifiedTenant;
		KernelAuditingAction kernelAuditingAction;
		String auditDetails;
		if (addition) {
			newOrModifiedTenant = new KernelTenant();
			newOrModifiedTenant.setTenantId(kernelTenantOperator.getKernelTenant().getTenantId().trim());
			newOrModifiedTenant.setId(kernelTenantOperator.getKernelTenant().getId());
			newOrModifiedTenant.setCreateDate(new Date());
			newOrModifiedTenant.setFullName(kernelTenantOperator.getOperator().getOrganization());
			kernelAuditingAction = KernelAuditingAction.SSMSADD;
			auditDetails = newOrModifiedTenant.getTenantId();
		} else {
			newOrModifiedTenant = fetchTenantByIdOrTenantId(kernelTenantOperator.getKernelTenant().getId(),
					kernelTenantOperator.getKernelTenant().getTenantId());

			if (newOrModifiedTenant == null) {
				throw new KernelTenantException(TENANT_NOT_FOUND, "Tenant not found.");
			}

			if (newOrModifiedTenant.isMaster() && !kernelTenantOperator.getKernelTenant().isShared()) {
				throw new KernelTenantException(MASTER_MUST_BE_SHARED, "Master tenant must be shared.");
			}

			String newTenantLoginId;
			String oldTenantLoginId = newOrModifiedTenant.getTenantId();
			if (!ValidationUtils.checkNullOrEmpty(kernelTenantOperator.getNewTenantLoginId())) {
				// tenantLoginId changed by SOAP; parameter kernelTenantOperator.getNewTenantLoginId() is only set by SOAP
				newTenantLoginId = kernelTenantOperator.getNewTenantLoginId().trim();
			} else {
				// tenantLoginId changed by GUI
				newTenantLoginId = kernelTenantOperator.getKernelTenant().getTenantId().trim();
			}
			newOrModifiedTenant.setTenantId(newTenantLoginId);

			kernelAuditingAction = KernelAuditingAction.SSMSMODIFY;
			auditDetails = getAuditDetailsForEditTenantOperation(kernelTenantOperator, newOrModifiedTenant,
					newTenantLoginId, oldTenantLoginId);
		}

		newOrModifiedTenant.setShared(kernelTenantOperator.getKernelTenant().isShared());
		newOrModifiedTenant.setDefaultTenant(kernelTenantOperator.getKernelTenant().isDefaultTenant());
		newOrModifiedTenant.setContactEmail(kernelTenantOperator.getKernelTenant().getContactEmail());
		newOrModifiedTenant.setContactPhone(kernelTenantOperator.getKernelTenant().getContactPhone());

		if (addition) {
			em.persist(newOrModifiedTenant);
		} else {
			em.merge(newOrModifiedTenant);
		}
		em.flush();

		// do audit
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSTENANT.getKey(), kernelAuditingAction.getKey(),
				KernelModuleControl.ID, newOrModifiedTenant.getId().toString(), auditDetails);

		logger.info("Tenant [" + auditDetails + "] stored successfully.");

		return newOrModifiedTenant.getId();
	}

	private void validateKernelTenantOperator(KernelTenantOperator kernelTenantOperator, boolean addition)
			throws KernelTenantException {


		if (addition) {
			validateTenantId(kernelTenantOperator.getKernelTenant().getTenantId());
			validateAddTenantOperator(kernelTenantOperator);
		} else {
			validateUpdateTenantOperator(kernelTenantOperator);
		}
	}

	private void validateAddTenantOperator(KernelTenantOperator kernelTenantOperator)
			throws KernelTenantException {
		String errMsg;
		if (getKernelTenantByTenantId(kernelTenantOperator.getKernelTenant().getTenantId()) != null) {
			throw new KernelTenantException(TENANT_ALREADY_EXIST, MSG_TENANT_ALREADY_EXISTS);
		}

		if ((errMsg = isInputFieldInvalid("Common Name", kernelTenantOperator.getOperator().getCommonName(),
				Boolean.TRUE, null, Constants.MAX_LENGTH_OPERATOR_NAME, null)) != null) {
			throw new KernelTenantException(INVALID_COMMON_NAME, errMsg);
		}

		if ((errMsg = isInputFieldInvalid("Organization", kernelTenantOperator.getOperator().getOrganization(),
				Boolean.TRUE, null, Constants.MAX_LENGTH_ORGANIZATION, null)) != null) {
			throw new KernelTenantException(INVALID_ORGANIZATION, errMsg);
		}

		if (ValidationUtils.checkNullOrEmpty(kernelTenantOperator.getOperator().getCountryCode())) {
			throw new KernelTenantException(INVALID_COUNTRY_CODE, "Country Code must not be empty.");
		}

		if (!LocaleUtils.isValidCountryCode(kernelTenantOperator.getOperator().getCountryCode().toUpperCase())) {
			throw new KernelTenantException(INVALID_COUNTRY_CODE, "Invalid Country Code.");
		}

		if ((errMsg = isInputFieldInvalid("Contact Email", kernelTenantOperator.getKernelTenant().getContactEmail(),
				Boolean.TRUE, null, Constants.MAX_LENGTH_EMAIL, LocaleUtils.EMAIL_PATTERN)) != null) {
			throw new KernelTenantException(INVALID_EMAIL, errMsg);
		}

		if ((errMsg = isInputFieldInvalid("Contact Phone", kernelTenantOperator.getKernelTenant().getContactPhone(),
				Boolean.TRUE, null, Constants.MAX_LENGTH_PHONE, null)) != null) {
			throw new KernelTenantException(INVALID_CONTACT_PHONE, errMsg);
		}

		if ((errMsg = isInputFieldInvalid("Transport Key Password", kernelTenantOperator.getOperator().getPassPhrase(),
				Boolean.TRUE, Constants.MIN_LENGTH_SSMS_PASSWORD, null, null)) != null) {
			throw new KernelTenantException(INVALID_PASS_PHRASE, errMsg);
		}

		if (!kernelTenantOperator.getOperator().getPassPhrase()
				.equals(kernelTenantOperator.getOperator().getConfirmPassPhrase())) {
			throw new KernelTenantException(PASS_PHRASES_NOT_SAME,
					"Transport Key Password and Confirm Password are not same.");
		}

		if ((errMsg = isInputFieldInvalid("CA KeyStore Password",
				kernelTenantOperator.getOperator().getCaKeyStorePassphrase(), Boolean.TRUE, null, null,
				null)) != null) {
			throw new KernelTenantException(INVALID_CA_KEY_STORE, errMsg);
		}
	}

	private static String getAuditDetailsForEditTenantOperation(final KernelTenantOperator newTenantParams,
			final KernelTenant oldTenantParams, final String newTenantLoginId, final String oldTenantLoginId) {

		StringBuffer sb = new StringBuffer(256);

		if (StringUtils.isBlank(newTenantLoginId) == false && newTenantLoginId.equals(oldTenantLoginId) == false) {
			sb.append("Old tenant login Id=" + oldTenantLoginId + ", New tenant login Id=" + newTenantLoginId + "; ");
		}

		String newContactEmail = newTenantParams.getKernelTenant().getContactEmail();
		String oldContactEmail = oldTenantParams.getContactEmail();
		if (StringUtils.isBlank(newContactEmail) == false && newContactEmail.equals(oldContactEmail) == false) {
			sb.append("Old contact email=" + oldContactEmail + ", New contact email=" + newContactEmail + "; ");
		}

		String newContactPhone = newTenantParams.getKernelTenant().getContactPhone();
		String oldContactPhone = oldTenantParams.getContactPhone();
		if (StringUtils.isBlank(newContactPhone) == false && newContactPhone.equals(oldContactPhone) == false) {
			sb.append("Old contact phone=" + oldContactPhone + ", New contact phone=" + newContactPhone + "; ");
		}

		boolean newSharedStatus = newTenantParams.getKernelTenant().isShared();
		boolean oldSharedStatus = oldTenantParams.isShared();
		if (newSharedStatus != oldSharedStatus) {
			sb.append("Old shared status=" + oldSharedStatus + ", New shared status=" + newSharedStatus + "; ");
		}

		boolean newDefaultTenantStatus = newTenantParams.getKernelTenant().isDefaultTenant();
		boolean oldDefaultTenantStatus = oldTenantParams.isDefaultTenant();
		if (newDefaultTenantStatus != oldDefaultTenantStatus) {
			sb.append("Old default tenant status=" + oldDefaultTenantStatus + ", New default tenant status="
					+ newDefaultTenantStatus + ";");
		}

		return sb.toString().trim();
	}

	private void validateUpdateTenantOperator(KernelTenantOperator kernelTenantOperator)
			throws KernelTenantException {
		String errMsg;

		KernelTenant tenantFromDB = getKernelTenantByTenantId(kernelTenantOperator.getKernelTenant().getTenantId());

		if (kernelTenantOperator.getKernelTenant().getId() == null) {
			// SOAP validation for renaming tenant
			if (!ValidationUtils.checkNullOrEmpty(kernelTenantOperator.getNewTenantLoginId())) {
				validateNewTenantId(kernelTenantOperator.getNewTenantLoginId());

				if (getKernelTenantByTenantId(kernelTenantOperator.getNewTenantLoginId()) != null) {
					throw new KernelTenantException(TENANT_ALREADY_EXIST, MSG_TENANT_ALREADY_EXISTS);
				}
			}
		} else {
			// GUI validation for renaming tenant
			if (tenantFromDB != null && !tenantFromDB.getId().equals(kernelTenantOperator.getKernelTenant().getId())) {
				throw new KernelTenantException(TENANT_ALREADY_EXIST, MSG_TENANT_ALREADY_EXISTS);
			}
		}

		if (kernelTenantOperator.getKernelTenant().isDefaultTenant() && tenantFromDB != null
				&& (!tenantFromDB.isTenantActive() || CollectionUtils
						.isNotEmpty(eventRequestLogic.getRequestsForTenantByTypeAndStatus(tenantFromDB.getId(),
								EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING)))) {
			// we attempt to make not-ACTIVE tenant as default - it is prohibited
			throw new KernelTenantException(NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT,
					"Only ACTIVE (and not requested for deactivation) tenants can be made default");
		}

		if ((errMsg = isInputFieldInvalid("Contact Email", kernelTenantOperator.getKernelTenant().getContactEmail(),
				Boolean.TRUE, null, Constants.MAX_LENGTH_EMAIL, LocaleUtils.EMAIL_PATTERN)) != null) {
			throw new KernelTenantException(INVALID_EMAIL, errMsg);
		}

		if ((errMsg = isInputFieldInvalid("Contact Phone", kernelTenantOperator.getKernelTenant().getContactPhone(),
				Boolean.TRUE, null, Constants.MAX_LENGTH_PHONE, null)) != null) {
			throw new KernelTenantException(INVALID_CONTACT_PHONE, errMsg);
		}
	}

	private static String isInputFieldInvalid(String fieldName, String input, boolean preventNullOrEmpty, Integer minLength,
			Integer maxLength, String pattern) {

		return isInputFieldInvalid(fieldName, input, preventNullOrEmpty, minLength, maxLength, pattern, Boolean.TRUE);
	}

	private static String isInputFieldInvalid(String fieldName, String input, boolean preventNullOrEmpty, Integer minLength,
			Integer maxLength, String pattern, boolean preventControlCharacters) {
		

		if (preventNullOrEmpty && ValidationUtils.checkNullOrEmpty(input)) {
			return fieldName + " must not be empty.";
		}

		if (input != null && input.length() > 0) {

			if (minLength != null && minLength > 0 && input.length() < minLength) {
				return fieldName + " length must be at least " + minLength + " characters.";
			}

			if (maxLength != null && maxLength > 0 && input.length() > maxLength) {
				return fieldName + " length must not be more than " + maxLength + " characters.";
			}

			if (!ValidationUtils.checkNullOrEmpty(pattern) && !input.matches(pattern)) {
				return "invalid " + fieldName + " format.";
			}

			if (preventControlCharacters) {
				Pattern p = Pattern.compile("\\p{Cntrl}");
				Matcher matcher = p.matcher(input);

				if (matcher.find()) {
					return fieldName + " must not contain Control[Ctrl] character.";
				}
			}
		}

		return null;
	}

	private KernelTenant fetchTenantByIdOrTenantId(UUID id, String tenantId) throws KernelTenantException {
		if (id != null) {
			return getKernelTenantByKsTenantId(id);
		}
		return getKernelTenantByTenantId(tenantId);
	}

	/**
	 * Returns default tenant entity from DB, no other conditions (status, suspension state, etc.) are applied
	 * @return {@link KernelTenant}
	 */
	public KernelTenant getDefaultKernelTenant() {

		CriteriaBuilder cb = readonlyEntityManager.getCriteriaBuilder();
		CriteriaQuery<KernelTenant> cQuery = cb.createQuery(KernelTenant.class);
		Root<KernelTenant> root = cQuery.from(KernelTenant.class);
		cQuery.where(cb.isTrue(root.get(KernelTenant_.defaultTenant)));

		try {
			return readonlyEntityManager.getSingleResult(cQuery);
		} catch (NoResultException | EntityNotFoundException e) {
			return null;
		}
	}

	private void validateDefaultTenantAlreadyExist(KernelTenantOperator kernelTenantOperator)
			throws KernelTenantException {
		KernelTenant defTenant = getDefaultKernelTenant();
		if (defTenant != null) {
			KernelTenant tenant = kernelTenantOperator.getKernelTenant();
			boolean theSameTenant = tenant.getId() != null ? defTenant.getId().equals(tenant.getId())
					: defTenant.getTenantId().equals(tenant.getTenantId());
			if (tenant.isDefaultTenant() && !theSameTenant) {
				throw new KernelTenantException(ErrorCode.DEFAULT_TENANT_ALREADY_EXIST, "Default Tenant already exists.");
			}
		}
	}

	@Transactional
	public void acceptDeactivation(UUID tenantUuid) throws KernelTenantException {
		if (tenantCtx.isCurrentTenantMaster()) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ACCESS,
					"MASTER tenant can not accept deactivation process.");
		}

		if (!tenantCtx.getKsTenantId().equals(tenantUuid)) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ACCESS,
					"Tenant can not accept deactivation process for another tenant");
		}

		KernelTenant currentTenant = em.find(KernelTenant.class, tenantUuid);

		currentTenant.setStatus(TenantStatus.INACTIVE);
		em.merge(currentTenant);
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSTENANT.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, currentTenant.getTenantId(),
				"Deactivation Request approved. Tenant status has been changed to 'INACTIVE'.");
	}
}