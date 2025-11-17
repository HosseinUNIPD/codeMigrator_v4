package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Permission;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.validation.constraints.NotNull;
import javax.xml.ws.Holder;

import org.apache.commons.lang.reflect.FieldUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.codec.asn1.cv.CVKeyContainerTypes;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;
import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelCvcertificate;
import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelUserBase_;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.AdvancedSettingsWsProxy;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.KeystoreType;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingBuffer;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogic;
import com.kobil.ssms.kernel.logic.cert.KernelCertificateLogic;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.internalpki.x509.KeyStoreCreator;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceManagementLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantTestHelper;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantRoleHelper;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.utils.FileUtils;
import com.kobil.utils.ReflectionUtils;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.pkcs.pkcs8.EncryptedPrivateKeyInfo;

/**
 * @author Tarana Desai, Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelTenantManagementWsAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingAssignment.class,
				KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
				LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class,
				PathProvider.class, LicenceService.class, ServerLogic.class, UpdateLoginDate.class,
				KernelAuditingLogic.class, KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class,
				KernelModuleControlMgt.class, SsmsSyncServiceBuffer.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class, AdvancedSettingsWsProxy.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, KernelCVCertificateLogic.class,
				LocaleBean.class, KernelCVCertificateLogic.class, LocaleBean.class, KernelTenantRoleHelper.class,
				KernelRoleLogic.class, JSFKernelBean.class, TenantContextMock.class, DefaultTenant.class,
				TenantManager.class, IamSettingsProducer.class, IamLogin.class, SsmsTasksManager.class,
				SsmsMonitorManager.class, KernelModuleMonitor.class, RequestsStatisticsManager.class,
				EventRequestLogic.class, EventRequestManager.class, LicenceManagementLogic.class,
				KernelAuditingBuffer.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private UserManager userManager;

	@Inject
	private EntityManager em;

	@Inject
	private UserSession userSession;

	@Inject
	private KernelGroupLogic kernelGroupLogic;

	@Inject
	private RenameUserLogic renameUserLogic;

	@Inject
	private MonitorLogic monitorLogic;

	@Inject
	private ModuleManager moduleManager;

	@Inject
	private DbTextResources dbTextResources;

	@Inject
	private LicenceService licenceService;

	@Inject
	private LicenceManagementLogic licenceManagementLogic;

	@Inject
	private KernelAuditingWSLogicWrapper kernelAuditingWSLogicWrapper;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private TenantManager tenantManager;

	@Inject
	private MasterTenant masterTenant;

	@Inject
	private AdvancedSettingsWsProxy advancedSettingsWsProxy;

	@Inject
	private KernelConfigLogic kernelConfigLogic;

	@Inject
	private KernelTenantRoleHelper kernelTenantRoleHelper;

	@Inject
	private KernelTenantLogic kernelTenantLogic;

	@Inject
	private KernelCommunicationInterface kernelCommunication;

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	@Named("iamSettings")
	private IamSettings iamSettings;

	@Inject
	private RolePermissionAssignment rolePermissionAssignment;

	@Inject
	private EventRequestLogic eventRequestLogic;

	@Inject
	private EventRequestManager requestManager;

	private KernelManagementWs kernelManagementWs;

	private static boolean firstRun = true;

	@Inject
	private X509CertificateLogic x509CertificateLogic;

	@Inject
	private RoleCertificateManager roleCertificateManager;

	private static final String CN_OPERATOR_CERT = "commonNameOperatorCert";

	private static final int OPERATOR_ROLE_ID = 1;
	private static final String OPERATOR_NAME = AuditingTestUtils.operatorName;

	private static final boolean NO_SHARED_TENANT = false;
	private static final boolean NO_DEFAULT_TENANT = false;

	private static final String DEFAULT_PHONE_NUMBER_OPERATOR = "1234567890";
	private static final String DEFAULT_PHONE_NUMBER_TENANT = "1234456677890";
	private static final String DEFAULT_EMAIL = "qq@qq.qq";

	protected static void setupBeforeDatabaseInitialization(DatabaseTypes databaseType) throws Exception {
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);

		EntityManagerProducer emp = CDIUtils.getReference(EntityManagerProducer.class);
		emp.setDbtype(databaseType);
	}

	@BeforeClass
	public static void setupClass() {
		firstRun = true;
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
					CertificateStates.PRODUCED);
			createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
					CertificateStates.PRODUCED);

			KernelCvcertificate cvCertificate = createCVCACertificate();
			KernelTenant subTenant = KernelTenantTestHelper.createSubTenant();
			em.getTransaction().begin();
			em.persist(cvCertificate);
			em.persist(subTenant);
			em.getTransaction().commit();

			KernelX509Certificate x509CaCertificateSubtenantEntity = createKernelX509CertificateFromFile(
					"test-ssms-asmca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
					CertificateStates.PRODUCED);
			x509CaCertificateSubtenantEntity.setKsTid(subTenant.getId());
			x509CaCertificateSubtenantEntity.setName("subTenant");

			KernelX509Certificate superadmin_kernel = KernelTestHelper.createFakeKernelX509Certificate("ISSUER_DN",
					"abcde", "SUBJECT_DN", "test1", "111111".getBytes(), "email1@kobil.com",
					CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, em);
			userSession.setOperator(superadmin_kernel);

			em.getTransaction().begin();
			em.persist(x509CaCertificateSubtenantEntity);
			em.getTransaction().commit();

			byte[] licenceFileBytes = FileUtils.readBinaryFromFile(new File("testdata/licence/licence_294.xml"));
			licenceManagementLogic.writeLicenceToDB(new String(licenceFileBytes));
		}
		SettingsProducer.setMgtRunning(true);

		kernelManagementWs = setupKernelManagementWs();

		cleanupPortalServices();
	}

	private void cleanupPortalServices() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelConfig kc where kc.key=:key").setParameter("key", "KernelPortalServices")
				.executeUpdate();
		transaction.commit();

	}

	@After
	public void tearDown() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelUser").executeUpdate();
		transaction.commit();

		EntityManagerHelper.close(em);
	}

	@Test
	public void addTenant_NoPermission() throws Exception {
		String userLoginId = "addUser_NoPermission";

		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(
				userLoginId);

		try {
			kernelManagementWs_WithoutPermission.addTenant(null);
			fail("KernelManagementWSFault expected: permission denied");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CommonNameIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CommonNameIsNull");
		kernelTenantParam.setCommonName(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COMMON_NAME, e.getErrorCode());
			assertEquals("Wrong error message", "Common Name must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CommonNameIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CommonNameIsEmpty");
		kernelTenantParam.setCommonName("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COMMON_NAME, e.getErrorCode());
			assertEquals("Wrong error message", "Common Name must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CommonNameIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CommonNameIsBlank");
		kernelTenantParam.setCommonName(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COMMON_NAME, e.getErrorCode());
			assertEquals("Wrong error message", "Common Name must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CommonNameIsTooLong() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CommonNameIsTooLong");
		kernelTenantParam.setCommonName("cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COMMON_NAME, e.getErrorCode());
			assertEquals("Wrong error message", "Common Name length must not be more than 64 characters.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_EmailIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("EmailIsNull");
		kernelTenantParam.setContactEmail(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_EMAIL, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Email must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_EmailIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("EmailIsEmpty");
		kernelTenantParam.setContactEmail("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_EMAIL, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Email must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_EmailIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("EmailIsBlank");
		kernelTenantParam.setContactEmail(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_EMAIL, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Email must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_EmailIsInvalid() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("EmailIsInvalid");
		kernelTenantParam.setContactEmail("abc     @ hh. yy");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_EMAIL, e.getErrorCode());
			assertEquals("Wrong error message", "invalid Contact Email format.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PhoneNumberIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PhoneNumberIsNull");
		kernelTenantParam.setContactPhone(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CONTACT_PHONE, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Phone must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PhoneNumberIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PhoneNumberIsEmpty");
		kernelTenantParam.setContactPhone("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CONTACT_PHONE, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Phone must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PhoneNumberIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PhoneNumberIsBlank");
		kernelTenantParam.setContactPhone(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CONTACT_PHONE, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Phone must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PhoneNumberIsTooLong() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PhoneNumberIsTooLong");
		kernelTenantParam.setContactPhone("1111111111111111111111111111111111111111111");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CONTACT_PHONE, e.getErrorCode());
			assertEquals("Wrong error message", "Contact Phone length must not be more than 32 characters.",
					e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CountryIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CountryIsNull");
		kernelTenantParam.setCountryCode(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COUNTRY_CODE, e.getErrorCode());
			assertEquals("Wrong error message", "Country Code must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CountryIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CountryIsEmpty");
		kernelTenantParam.setCountryCode("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COUNTRY_CODE, e.getErrorCode());
			assertEquals("Wrong error message", "Country Code must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CountryIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CountryIsBlank");
		kernelTenantParam.setCountryCode(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COUNTRY_CODE, e.getErrorCode());
			assertEquals("Wrong error message", "Country Code must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CountryIsInvalid() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CountryIsInvalid");
		kernelTenantParam.setCountryCode("YYYY"); // not in ISO 3166
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_COUNTRY_CODE, e.getErrorCode());
			assertEquals("Wrong error message", "Invalid Country Code.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_OrganizationIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("OrganizationIsNull");
		kernelTenantParam.setOrganization(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORGANIZATION, e.getErrorCode());
			assertEquals("Wrong error message", "Organization must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_OrganizationIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("OrganizationIsEmpty");
		kernelTenantParam.setOrganization("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORGANIZATION, e.getErrorCode());
			assertEquals("Wrong error message", "Organization must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_OrganizationIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("OrganizationIsBlank");
		kernelTenantParam.setOrganization(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORGANIZATION, e.getErrorCode());
			assertEquals("Wrong error message", "Organization must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_OrganizationIsTooLong() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("OrganizationIsTooLong");
		kernelTenantParam.setOrganization("oooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooo");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORGANIZATION, e.getErrorCode());
			assertEquals("Wrong error message", "Organization length must not be more than 65 characters.",
					e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_OrganizationIsInvalid() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("OrganizationIsInvalid");
		kernelTenantParam.setOrganization("oooooooooorg\r");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_ORGANIZATION, e.getErrorCode());
			assertEquals("Wrong error message", "Organization must not contain Control[Ctrl] character.",
					e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PassphraseIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PassphraseIsNull");
		kernelTenantParam.setPassPhrase(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_PASS_PHRASE, e.getErrorCode());
			assertEquals("Wrong error message", "Transport Key Password must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PassphraseIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PassphraseIsEmpty");
		kernelTenantParam.setPassPhrase("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_PASS_PHRASE, e.getErrorCode());
			assertEquals("Wrong error message", "Transport Key Password must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PassphraseIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PassphraseIsBlank");
		kernelTenantParam.setPassPhrase(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_PASS_PHRASE, e.getErrorCode());
			assertEquals("Wrong error message", "Transport Key Password must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PassphraseIsTooShort() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PassphraseIsTooShort");
		kernelTenantParam.setPassPhrase("123");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_PASS_PHRASE, e.getErrorCode());
			assertEquals("Wrong error message", "Transport Key Password length must be at least 4 characters.",
					e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_PassPhraseRepetitionIsWrong() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("PassPhraseRepetitionIsWrong");
		kernelTenantParam.setConfirmPassPhrase("anotherPw");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.PASS_PHRASES_NOT_SAME, e.getErrorCode());
			assertEquals("Wrong error message", "Transport Key Password and Confirm Password are not same.",
					e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CaKeystorePassphraseIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CaKeystorePassphraseIsNull");
		kernelTenantParam.setCaKeyStorePassphrase(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CA_KEY_STORE, e.getErrorCode());
			assertEquals("Wrong error message", "CA KeyStore Password must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CaKeystorePassphraseIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CaKeystorePassphraseIsEmpty");
		kernelTenantParam.setCaKeyStorePassphrase("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CA_KEY_STORE, e.getErrorCode());
			assertEquals("Wrong error message", "CA KeyStore Password must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_CaKeystorePassphraseIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("CaKeystorePassphraseIsBlank");
		kernelTenantParam.setCaKeyStorePassphrase(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_CA_KEY_STORE, e.getErrorCode());
			assertEquals("Wrong error message", "CA KeyStore Password must not be empty.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_TenantLoginIdIsNull() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(null);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_TENANT_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Invalid tenant Id.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_TenantLoginIdIsEmpty() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_TENANT_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Invalid tenant Id.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_TenantLoginIdIsBlank() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(" ");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_TENANT_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Invalid tenant Id.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_TenantLoginIdIsTooLong() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("12345678901234567890123456789012345678901234567890123456789012345");
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_TENANT_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Tenant-ID exceeds maximum limit of 64 characters.", e.getMessage());
		}
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void addTenant_TenantLoginIdWithIncorrectChars() {
		String tenantLoginId = "tenantLoginId$char";

		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		assertTrue("only master-tenant is able to create tenant.", tenantCtx.isCurrentTenantMaster());
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.INVALID_TENANT_ID, e.getErrorCode());
			assertEquals("Wrong error message", "Invalid tenant Id: " + tenantLoginId, e.getMessage());
		}
		assertTrue("after addTenant() tenant changed.", tenantCtx.isCurrentTenantMaster());
	}

	@Test
	public void addTenant_AlreadyExists() throws KernelTenantException {
		String tenantLoginId = "addTenantAlreadyExists";

		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantLoginId);
		assertTrue("only master-tenant is able to create tenant.", tenantCtx.isCurrentTenantMaster());

		UUID id = kernelTenantLogic.addTenant(kernelTenantOperator);
		assertNotNull("Tenant was not created", id);
		assertTrue("after addTenant() tenant changed.", tenantCtx.isCurrentTenantMaster());

		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.TENANT_ALREADY_EXIST, e.getErrorCode());
			assertEquals("Wrong error message", "Tenant already exists.", e.getMessage());
		}

		assertTrue("after addTenant() tenant changed.", tenantCtx.isCurrentTenantMaster());
	}

	@Test
	public void addTenant_defaultTenantAlreadyDefined() {
		AddKernelTenantParam kernelTenantParam = createKernelTenantParam("addTenantDefaultTenantDefined");
		kernelTenantParam.setDefaultTenant(true);
		try {
			kernelManagementWs.addTenant(kernelTenantParam);
			fail("In case of existing defaultTenant, a new defaultTenant MUST NOT be accepted.");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.DEFAULT_TENANT_ALREADY_EXIST, e.getErrorCode());
			assertEquals("Wrong error message", "Default Tenant already exists.", e.getMessage());
		}
	}

	@Test
	public void addTenant_success() throws Exception {
		String tenantLoginId = "addTenant-Success";

		tenantCtx.initTenantLight((UUID) null);
		
		assertNull("Tenant must not exist: " + tenantLoginId, kernelTenantLogic.getKernelTenantByTenantId(tenantLoginId));

		AddKernelTenantParam kernelTenantParam = createKernelTenantParam(tenantLoginId);
		assertTrue("only master-tenant is able to create tenant.", tenantCtx.isCurrentTenantMaster());
		assertTrue("Add tenant failed", kernelManagementWs.addTenant(kernelTenantParam));
		assertTrue("after addTenant() tenant changed.", tenantCtx.isCurrentTenantMaster());

		// check existence of new tenant
		KernelTenant kernelTenant = kernelTenantLogic.getKernelTenantByTenantId(tenantLoginId);
		assertNotNull("kernelTenant must not be null", kernelTenant);
		UUID uuidTenant = kernelTenant.getId();
		assertEquals("Tenant's tenantId is wrong", kernelTenantParam.getTenantLoginId(), kernelTenant.getTenantId());
		assertEquals("Tenant's fullname is wrong", kernelTenantParam.getOrganization(), kernelTenant.getFullName());
		assertEquals("Tenant's status is wrong", TenantStatus.ACTIVE, kernelTenant.getStatus());
		assertEquals("Tenant's email is wrong", kernelTenantParam.getContactEmail(), kernelTenant.getContactEmail());
		assertEquals("Tenant's contactPhone is wrong", kernelTenantParam.getContactPhone(), kernelTenant.getContactPhone());

		List<KernelRole> roles = tenantCtx.execute(uuidTenant, () -> kernelRoleLogic.getKernelRoles());
		assertEquals("Number of roles is wrong", 4, roles.size());
		List<String> kernelRoles = Arrays.asList(KernelRoles.SUPER_ADMIN, KernelRoles.ADMIN, KernelRoles.HELPDESK,
				KernelRoles.REVIEWER);
		assertTrue("Created roles for tenant are not valid", kernelRoles.stream().allMatch(role -> {
			Optional<KernelRole> kr = roles.stream().filter(r -> role.equals(r.getRole())).findFirst();
			return kr.isPresent() && kr.get().isSystemRole() && kr.get().isActive() && !kr.get().isAccessToAllUsers();
		}));

		em.clear();

		// check existence of according operator cert
		KernelX509Certificate x509 = tenantCtx.execute(uuidTenant,	() -> x509CertificateLogic.getOperatorCertificate(CN_OPERATOR_CERT));
		assertNotNull("Operator's certificate not found", x509);
		assertFalse("Certificate is blocked", x509.getBlocked());
		assertEquals("Operator's email is wrong", kernelTenantParam.getContactEmail(), x509.getEmail());
		assertEquals("Operator's name is wrong", kernelTenantParam.getCommonName(), x509.getName());
		assertEquals("Certificate's profile is wrong", CertificateProfiles.X509_SSL_CLIENT.name(), x509.getProfile());
		assertEquals("Certificate's state is wrong", CertificateStates.PRODUCED.name(), x509.getState());
		assertEquals("Certificate's key type is wrong", KeystoreType.PKCS12.name(), x509.getPrivateKeyType());
		assertEquals("Certificate's role is wrong", KernelRoles.SUPER_ADMIN, x509.getRole().getRole());
		assertArrayEquals("Operator's password is wrong", kernelTenantParam.getPassPhrase().getBytes(),
				DatabaseEncryption.decryptDbData(x509.getPassword()));

		List<KernelAuditing> auditings = AuditingTestUtils.getLastAuditsByModuleId(em, KernelModuleControl.ID, 9);

		// VerifyAuditDirectly was changed by verifyAuditDirectlyIgnoreTimestamps.
		// Because when test runs on jenkins server then time for audit more than
		// ALLOWED_MS, which is used for many other tests (locally this time less than
		// ALLOWED_MS).
		AuditingTestUtils.verifyAuditDirectlyIgnoreTimestamps(auditings.get(0), KernelAuditingSubject.SSMSTENANT,
				KernelAuditingAction.SSMSADD,
				kernelTenantLogic.getKernelTenantByTenantId(tenantLoginId).getId().toString(), tenantLoginId,
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void addTenant_tenantSwitch() throws Exception {
		tenantCtx.initTenantLight((UUID) null);

		String tenantLoginId = "addTenantTenantSwitch";
		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantLoginId);
		assertTrue("only master-tenant is able to create tenant.", tenantCtx.isCurrentTenantMaster());
		kernelTenantRoleHelper.addTenant(kernelTenantOperator);
		assertTrue("after addTenant() tenant changed.", tenantCtx.isCurrentTenantMaster());
	}

	@Test
	public void addTenant_RuntimeException() throws Exception {
		String tenantLoginId = "addTenant_RuntimeException";

		KernelManagementWs kernelManagementWs1 = setupKernelManagementWs();
		kernelManagementWs1.kernelTenantRoleHelper = null; // will force a RuntimeException
		try {
			kernelManagementWs1.addTenant(createKernelTenantParam(tenantLoginId));
			fail("KernelManagementWSFault expected");
		} catch (KernelManagementWSFault e) {
			assertEquals("Wrong error code", ErrorCodes.GENERAL_ERROR, e.getErrorCode());
			assertEquals("Wrong error message", "Error, adding tenant failed.", e.getMessage());
		}
	}

	@Test
	public void editTenant_NoPermission() throws Exception {
		String userLoginId = "editTenant_NoPermission";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(
				userLoginId);

		assertThrows("Permission must be denied", ErrorCodes.PERMISSION_DENIED, "Permission denied.",
				() -> kernelManagementWs_WithoutPermission.editTenant(null));

		// Validation of audit data not needed here
	}

	/**This test updates email and phone.
	 */
	@Test
	public void editTenant_success() throws KernelTenantException, KernelManagementWSFault {
		String tenantLoginId = "editTenantSuccess";

		createTenantOperator(tenantLoginId);

		String email = tenantLoginId + "@kobil.com";
		String phone = "56781";
		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, email, phone,
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertTrue("edit tenant failed", kernelManagementWs.editTenant(kernelTenantParam));

		KernelTenant tenant = kernelTenantLogic.getKernelTenantByTenantId(tenantLoginId);
		verifyTenant(tenant, tenantLoginId, email, phone, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		String expectedAuditDetails = "Old contact email=" + DEFAULT_EMAIL + ", New contact email=" + email
				+ "; Old contact phone=" + DEFAULT_PHONE_NUMBER_TENANT + ", New contact phone=" + phone + ";";
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTENANT, KernelAuditingAction.SSMSMODIFY,
				tenant.getId().toString(), expectedAuditDetails, KernelModuleControl.ID, OPERATOR_NAME,
				OPERATOR_ROLE_ID, null);
	}

	/**This test renames the tenant and updates its email and phone.
	 */
	@Test
	public void editTenant_renameTenantLoginId_success() throws KernelTenantException, KernelManagementWSFault {
		String oldTenantLoginId = "oldRenameTenantSuccess";

		createTenantOperator(oldTenantLoginId);

		String newTenantLoginId = "newRenameTenantSuccess";
		String email = newTenantLoginId + "@kobil.com";
		String phone = "56781";
		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(oldTenantLoginId, newTenantLoginId, email,
				phone, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertTrue("edit tenant failed", kernelManagementWs.editTenant(kernelTenantParam));
		assertNull("tenant was not renamed", kernelTenantLogic.getKernelTenantByTenantId(oldTenantLoginId));

		KernelTenant tenant = kernelTenantLogic.getKernelTenantByTenantId(newTenantLoginId);
		verifyTenant(tenant, newTenantLoginId, email, phone, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		String expectedAuditDetails = "Old tenant login Id=" + oldTenantLoginId + ", New tenant login Id="
				+ newTenantLoginId + "; Old contact email=" + DEFAULT_EMAIL + ", New contact email=" + email
				+ "; Old contact phone=" + DEFAULT_PHONE_NUMBER_TENANT + ", New contact phone=" + phone + ";";
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTENANT, KernelAuditingAction.SSMSMODIFY,
				tenant.getId().toString(), expectedAuditDetails, KernelModuleControl.ID, OPERATOR_NAME,
				OPERATOR_ROLE_ID, null);
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_newTenantLoginIdTooLong() throws KernelTenantException {
		String tenantLoginId = "editTenantNewTenantLoginIdTooLong";

		createTenantOperator(tenantLoginId);

		String newTenantLoginId = "12345678901234567890123456789012345678901234567890123456789012345";
		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, newTenantLoginId, null,
				null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because new tenantId is too long", ErrorCodes.INVALID_NEW_TENANT_ID,
				"Tenant-ID exceeds maximum limit of 64 characters.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		validateOriginalTenantWasNotChanged(tenantLoginId);

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_newTenantLoginIdContainsInvalidCharacters() throws KernelTenantException {
		String tenantLoginId = "editTenantNewTenantLoginIdContainsInvalidCharacters";

		createTenantOperator(tenantLoginId);

		String newTenantLoginId = "tenantLoginId\n";
		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, newTenantLoginId, null,
				null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because new tenantId contains invalid characters", ErrorCodes.INVALID_NEW_TENANT_ID,
				"Invalid tenant Id: " + newTenantLoginId, () -> kernelManagementWs.editTenant(kernelTenantParam));

		validateOriginalTenantWasNotChanged(tenantLoginId);

		// Validation of audit data not needed here
	}

	@Test
	public void editTenant_newTenantLoginIdAlreadyExists() throws KernelTenantException {
		String tenantLoginId = "alreadyExistingTenant";
		String tenantLoginId2 = "tenantToBeModified";

		createTenantOperator(tenantLoginId);
		createTenantOperator(tenantLoginId2);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId2, tenantLoginId, null, null,
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because new tenantId already exists", ErrorCodes.TENANT_ALREADY_EXIST,
				"Tenant already exists.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		validateOriginalTenantWasNotChanged(tenantLoginId);
		validateOriginalTenantWasNotChanged(tenantLoginId2);

		// Validation of audit data not needed here
	}

	@Test
	public void editTenant_inactiveTenantCannotBeDefault() throws KernelTenantException {
		makeMasterDefault(false);

		String tenantLoginId = "editTenantInactiveTenantCannotBeDefault";

		createTenantOperator(tenantLoginId);
		UUID id = kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId);

		try {
			modifyTenantStatus(id, TenantStatus.INACTIVE);

			EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, null, null,
					NO_SHARED_TENANT, true);

			assertThrows("must fail because tenant is inactive", ErrorCodes.NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT,
					"Only ACTIVE (and not requested for deactivation) tenants can be made default",
					() -> kernelManagementWs.editTenant(kernelTenantParam));
		} finally {
			makeMasterDefault(true);
			validateOriginalTenantWasNotChanged(tenantLoginId);
		}

		// Validation of audit data not needed here
	}

	@Test
	public void editTenant_tenantWithDeactivationRequestedCannotBeDefault()
			throws KernelTenantException, KernelManagementWSFault {
		makeMasterDefault(false);

		String tenantLoginId = "editTenantTenantWithDeactivationRequestedCannotBeDefault";

		createTenantOperator(tenantLoginId);

		try {
			kernelManagementWs.deactivateTenant(tenantLoginId);

			EditKernelTenantParam editKernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, null, null,
					NO_SHARED_TENANT, true);

			assertThrows("must fail because tenant is already selecte for deactivation",
					ErrorCodes.NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT,
					"Only ACTIVE (and not requested for deactivation) tenants can be made default",
					() -> kernelManagementWs.editTenant(editKernelTenantParam));
		} finally {
			makeMasterDefault(true);
			validateOriginalTenantWasNotChanged(tenantLoginId);
		}

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_emailIsNull() throws KernelTenantException {
		String tenantLoginId = "editTenantEmailIsNull";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, null, null,
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail address is null", ErrorCodes.INVALID_EMAIL,
				"Contact Email must not be empty.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_emailIsEmpty() throws KernelTenantException {
		String tenantLoginId = "editTenantEmailIsEmpty";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "", null,
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail address is empty", ErrorCodes.INVALID_EMAIL,
				"Contact Email must not be empty.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_emailLengthExceededMaxSize() throws KernelTenantException {
		String tenantLoginId = "editTenantLengthExceededMaxSize";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null,
				"12345678901234567890123@kobil.com", null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail address has exceeded the maximum size", ErrorCodes.INVALID_EMAIL,
				"Contact Email length must not be more than 32 characters.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_emailFormatInvalid() throws KernelTenantException {
		String tenantLoginId = "editTenantEmailFormatInvalid";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "@kobil.com", null,
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail format is invalid (missing local part)", ErrorCodes.INVALID_EMAIL,
				"invalid Contact Email format.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		EditKernelTenantParam kernelTenantParam2 = createEditKernelTenantParam(tenantLoginId, null,
				"0123456789kobil.com", null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail format is invalid (missing @)", ErrorCodes.INVALID_EMAIL,
				"invalid Contact Email format.", () -> kernelManagementWs.editTenant(kernelTenantParam2));

		EditKernelTenantParam kernelTenantParam3 = createEditKernelTenantParam(tenantLoginId, null, "0123456789@kobil",
				null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail format is invalid (missing top level domain)", ErrorCodes.INVALID_EMAIL,
				"invalid Contact Email format.", () -> kernelManagementWs.editTenant(kernelTenantParam3));

		EditKernelTenantParam kernelTenantParam4 = createEditKernelTenantParam(tenantLoginId, null,
				"0123456789\n@kobil.com", null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because e-mail format is invalid (contains a control character)",
				ErrorCodes.INVALID_EMAIL, "invalid Contact Email format.",
				() -> kernelManagementWs.editTenant(kernelTenantParam4));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_phoneIsNull() throws KernelTenantException {
		String tenantLoginId = "editTenantPhoneIsNull";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "admin@kobil.com",
				null, NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because phone is null", ErrorCodes.INVALID_CONTACT_PHONE,
				"Contact Phone must not be empty.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_phoneIsEmpty() throws KernelTenantException {
		String tenantLoginId = "editTenantPhoneIsEmpty";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "admin@kobil.com",
				"", NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because phone is empty", ErrorCodes.INVALID_CONTACT_PHONE,
				"Contact Phone must not be empty.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_phoneExceededMaxSize() throws KernelTenantException {
		String tenantLoginId = "editTenantPhoneExceededMaxSize";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "admin@kobil.com",
				"999999999999999999999999999999999", NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because phone has exceeded the maximum size", ErrorCodes.INVALID_CONTACT_PHONE,
				"Contact Phone length must not be more than 32 characters.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_phoneContainsInvalidCharacters() throws KernelTenantException {
		String tenantLoginId = "editTenantPhoneContainsInvalidCharacters";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "admin@kobil.com",
				"99\n99", NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because phone contains invalid characters", ErrorCodes.INVALID_CONTACT_PHONE,
				"Contact Phone must not contain Control[Ctrl] character.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	@Test
	public void editTenant_defaultTenantAlreadyExists() throws KernelTenantException {
		String tenantLoginId = "editTenantDefaultTenantAlreadyExists";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "admin@kobil.com",
				"56781", NO_SHARED_TENANT, true);

		assertThrows("must fail because a default tenant already exists", ErrorCodes.DEFAULT_TENANT_ALREADY_EXIST,
				"Default Tenant already exists.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_tenantLoginIdIsNull() throws KernelTenantException {
		String tenantLoginId = "editTenantTenantLoginIdIsNull";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(null, null, "admin@kobil.com", "56781",
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because tenantLoginId is null", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	/**The validation of passed parameters is done deep in the logic code. Therefore IT-tests (instead of unit tests) were written to check for invalid parameters.
	 */
	@Test
	public void editTenant_tenantLoginIdIsEmpty() throws KernelTenantException {
		String tenantLoginId = "editTenantTenantLoginIdIsEmpty";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam("", null, "admin@kobil.com", "56781",
				NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because tenantLoginId is empty", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	@Test
	public void editTenant_tenantLoginIdNotFound() throws KernelTenantException {
		String tenantLoginId = "editTenantTenantLoginIdNotFound";

		createTenantOperator(tenantLoginId);

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam("notExistingTenantLoginId", null,
				"admin@kobil.com", "56781", NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because tenantLoginId does not exist", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.editTenant(kernelTenantParam));

		// Validation of audit data not needed here
	}

	@Test
	public void editTenant_masterMustBeShared() throws KernelTenantException {
		String tenantLoginId = masterTenant.getMasterTenant().getTenantId();

		EditKernelTenantParam kernelTenantParam = createEditKernelTenantParam(tenantLoginId, null, "admin@kobil.com",
				"56781", NO_SHARED_TENANT, NO_DEFAULT_TENANT);

		assertThrows("must fail because master tenant must be shared", ErrorCodes.GENERAL_ERROR,
				"Master tenant must be shared.", () -> kernelManagementWs.editTenant(kernelTenantParam));

		validateMasterTenantWasNotChanged();

		// Validation of audit data not needed here
	}

	@Test
	public void deactivateTenant_NoPermission() throws Exception {
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission("abcde");

		assertThrows("Must deny permission.", ErrorCodes.PERMISSION_DENIED, "Permission denied.",
				() -> kernelManagementWs_WithoutPermission.deactivateTenant(null));
		// Validation of audit data not needed here
	}

	/**Note: The original code does not validate the given subTenantId (for null, empty, blank). The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) 
	 * will do a check for null. If null the code will return a TENANT_NOT_FOUND. For backward compatibility the code flow was not changed.
	 * Therefore this test ensures the return value TENANT_NOT_FOUND. It is an IT-test to avoid mocking of kernelTenantLogic.
	 * 
	 * @throws Exception
	 */
	@Test
	public void deactivateTenant_SubTenantIdIsNull() throws Exception {
		String tenantId = null;
		assertThrows("Tenant is already active.", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.deactivateTenant(tenantId));
	}

	/**Note: The original code does not validate the given subTenantId (for null, empty, blank). The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) 
	 * will do a check for null. If null the code will return a TENANT_NOT_FOUND. For backward compatibility the code flow was not changed.
	 * Therefore this test ensures the return value TENANT_NOT_FOUND. It is an IT-test to avoid mocking of kernelTenantLogic.
	 * 
	 * @throws Exception
	 */
	@Test
	public void deactivateTenant_SubTenantIdIsEmpty() throws Exception {
		String tenantId = "";
		assertThrows("Tenant is already active.", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.deactivateTenant(tenantId));
	}

	/**Note: The original code does not validate the given subTenantId (for null, empty, blank). The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) 
	 * will do a check for null. If null the code will return a TENANT_NOT_FOUND. For backward compatibility the code flow was not changed.
	 * Therefore this test ensures the return value TENANT_NOT_FOUND. It is an IT-test to avoid mocking of kernelTenantLogic.
	 * 
	 * @throws Exception
	 */
	@Test
	public void deactivateTenant_SubTenantIdIsBlank() throws Exception {
		String tenantId = " ";
		assertThrows("Tenant is already active.", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.deactivateTenant(tenantId));
	}

	@Test
	public void deactivateTenant_TenantNotFound() throws Exception {
		String tenantId = "unknownTenant";
		assertThrows("Must fail for non-existing tenant", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.deactivateTenant(tenantId));
	}

	@Test
	public void deactivateTenant_AlreadyInactive() throws Exception {
		String tenantId = "deactivateTenantInactive";

		// setup an inactive tenant
		UUID ksTenantId = addTenantToDb(tenantId);
		modifyTenantStatus(ksTenantId, TenantStatus.INACTIVE);

		assertThrows("must fail if already inactive", ErrorCodes.INVALID_TENANT_ID, "Tenant is not active.",
				() -> kernelManagementWs.deactivateTenant(tenantId));
	}

	/**A sub-tenant is not allowed to deactivate tenants.
	 * @throws Exception
	 */
	@Test
	public void deactivateTenant_InvalidTenantAccess() throws Exception {
		// Create a sub-tenant, which will then try to deactivate another tenant.
		String tenantId = "deactTenaInvalidTenantAccess";
		UUID ksTenantId = addTenantToDb(tenantId);
		String tenantId2 = "deactTenaInvalidTenantAccess2";
		addTenantToDb(tenantId2);

		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId);
			assertEquals("sub-tenant initialisation failed", ksTenantId, tenantCtx.getKsTenantId());

			assertThrows("A sub-tenant is not allowed to deactivate tenants.", ErrorCodes.INVALID_TENANT_ACCESS,
					"Only Master tenant can use this functionality.", () -> kernelManagementWs.deactivateTenant(tenantId2));
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		}
	}

	/**A master tenant cannot deactivate himself.
	 * @throws Exception
	 */
	@Test
	public void deactivateTenant_MasterHimself() throws Exception {
		String masterTenantId = tenantCtx.getTenantId();

		assertThrows("MASTER must not be deactivated", ErrorCodes.INVALID_TENANT_ID,
				TenantManager.ERROR_MESSAGE_INVALID_TENANT, () -> kernelManagementWs.deactivateTenant(masterTenantId));
	}

	@Test
	public void deactivateTenant_DeactivationRequestIsInProgress() throws Exception {
		String tenantId = "deactivateTenantAlreadyRequested";

		// Add a tenant and launch a deactivation request for it.
		UUID ksTenantId = addTenantToDb(tenantId);
		assertTrue("deactivate tenant failed", kernelManagementWs.deactivateTenant(tenantId));
		assertEquals("here status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertTrue("Tenant must receive deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).get(0);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// A second deactivation must fail.
		assertThrows("Must fail if deactivation has already been requested", ErrorCodes.INVALID_TENANT_ID,
				"Tenant already has deactivation event request with status: WAITING",
				() -> kernelManagementWs.deactivateTenant(tenantId));
	}

	/**Success means here that a deactivation request was launched.
	 * @throws Exception
	 */
	@Test
	public void deactivateTenant_success() throws Exception {
		String tenantId = "deactivateTenantSuccess";
		UUID ksTenantId = addTenantToDb(tenantId);

		assertTrue("deactivate tenant failed", kernelManagementWs.deactivateTenant(tenantId));

		// The tenant is still active, a deactivation request must be created.
		assertEquals("status must be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertTrue("Tenant MUST receive deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).get(0);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
	}

	@Test
	public void activateTenant_NoPermission() throws Exception {
		String userLoginId = "activateTenantNoPermission";
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission(userLoginId);
		
		assertThrows("Must deny permission.", ErrorCodes.PERMISSION_DENIED, "Permission denied.",
				() -> kernelManagementWs_WithoutPermission.activateTenant("DoesNotMatter"));
		// no report is written
		// Validation of audit data not needed here
	}

	/**Note: The original code does not validate the given subTenantId (for null, empty, blank). The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) 
	 * will do a check for null. If null the code will return a TENANT_NOT_FOUND. For backward compatibility the code flow was not changed.
	 * Therefore this test ensures the return value TENANT_NOT_FOUND. It is an IT-test to avoid mocking of kernelTenantLogic.
	 */
	@Test
	public void activateTenant_SubTenantIdIsNull() {
		String tenantId = null;
		assertThrows("must fail because subTenantId is null", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.activateTenant(tenantId));
	}

	/**Note: The original code does not validate the given subTenantId (for null, empty, blank). The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) 
	 * will do a check for null. If null the code will return a TENANT_NOT_FOUND. For backward compatibility the code flow was not changed.
	 * Therefore this test ensures the return value TENANT_NOT_FOUND. It is an IT-test to avoid mocking of kernelTenantLogic.
	 */
	@Test
	public void activateTenant_SubTenantIdIsEmpty() {
		String tenantId = "";
		assertThrows("must fail because subTenantId is empty", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.activateTenant(tenantId));
	}

	/**Note: The original code does not validate the given subTenantId (for null, empty, blank). The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) 
	 * will do a check for null. If null the code will return a TENANT_NOT_FOUND. For backward compatibility the code flow was not changed.
	 * Therefore this test ensures the return value TENANT_NOT_FOUND. It is an IT-test to avoid mocking of kernelTenantLogic.
	 */
	@Test
	public void activateTenant_SubTenantIdIsBlank() {
		String tenantId = " ";
		assertThrows("must fail because subTenantId is blank", ErrorCodes.TENANT_NOT_FOUND, "Tenant not found.",
				() -> kernelManagementWs.activateTenant(tenantId));
	}

	@Test
	public void activateTenant_TenantAlreadyActive() throws Exception {
		String tenantId = "activateTenantAlreadyActive";
		createTenantOperator(tenantId);

		assertThrows("must fail because tenant is already active.", ErrorCodes.TENANT_ALREADY_ACTIVED,
				"Tenant is already active.", () -> kernelManagementWs.activateTenant(tenantId));
	}

	@Test
	public void activateTenant_TenantNotFound() {
		String tenantId = "unknownTenant";

		try {
			kernelManagementWs.activateTenant(tenantId);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.TENANT_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong error message", "Tenant not found.", e.getMessage());
		}
	}

	/**A sub-tenant is not allowed to activate tenants.
	 * @throws Exception
	 */
	@Test
	public void activateTenant_InvalidTenantAccess() throws Exception {
		// Create a sub-tenant, which will then try to activate another tenant.
		String tenantId = "actiTenantInvalidTenantAccess";
		UUID ksTenantId = addTenantToDb(tenantId);
		String tenantId2 = "actiTenantInvalidTenantAccess2";
		UUID ksTenantId2 = addTenantToDb(tenantId2);
		// Deactivate the just created tenant, so we can activate it later on.
		modifyTenantStatus(ksTenantId2, TenantStatus.INACTIVE);

		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId);
			assertEquals("sub-tenant initialisation failed", ksTenantId, tenantCtx.getKsTenantId());

			assertThrows("A sub-tenant is not allowed to activate tenants.", ErrorCodes.INVALID_TENANT_ACCESS,
					TenantManager.ERROR_MESSAGE_SUBTENANT, () -> kernelManagementWs.activateTenant(tenantId2));
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());

			assertEquals("status must be INACTIVE", TenantStatus.INACTIVE, em.find(KernelTenant.class, ksTenantId2).getStatus());
		}
	}

	/**A master tenant cannot activate himself.
	 * @throws KernelTenantException 
	 */
	@Test
	public void activateTenant_InvalidTenantId() throws KernelTenantException {
		String masterTenantId = tenantCtx.getTenantId();
		assertTrue("tenant is not master tenant",
				kernelTenantLogic.getKernelTenantByTenantId(masterTenantId).isMaster());

		try {
			kernelManagementWs.activateTenant(masterTenantId);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault e) {
			assertEquals("wrong error code", ErrorCodes.INVALID_TENANT_ID, e.getErrorCode());
			assertEquals("wrong error message", "Master tenant can not activate itself.", e.getMessage());
		}
	}

	@Test
	public void activateTenant_maxPortalsRestrictionsFailure() throws Exception {
		String tenantId = "activateTenantMaxPortals";
		UUID ksTenantId = addTenantToDb(tenantId);

		// Deactivate the just created tenant, so we can activate it later on.
		deactivateTenant(ksTenantId);
		em.clear();

		// Switch to sub-tenant and populate it with maximum amount of portals (4) and then complete deactivation.
		tenantCtx.initTenantByKsTenantId(ksTenantId);
		PortalServicesConfig portalServicesConfigSubTenant = new PortalServicesConfig();
		for (int i = 1; i <= 4; i++) {
		    portalServicesConfigSubTenant.getPortals().put("portalId" + i,
		        new PortalService("portalId" + i, "sharedSecret" + i, "comments" + i));
		}
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfigSubTenant);
		kernelManagementWs.acceptTenantDeactivation();
		assertEquals("status must be INACTIVE", TenantStatus.INACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		em.clear();

		// Add a portal to master. With this portal we will exceed the limit of 4.
		tenantCtx.switchToMasterTenant();
		PortalServicesConfig portalServicesConfigMaster = new PortalServicesConfig();
		portalServicesConfigMaster.getPortals().put("portalId1",
				new PortalService("portalId1", "sharedSecret1", "comments1"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfigMaster);

		try {
			kernelManagementWs.activateTenant(tenantId);
			fail("KernelManagementWSFault must be thrown");
		} catch (KernelManagementWSFault ex) {
			assertEquals("wrong error code", ErrorCodes.FAILED_DUE_TO_MAX_PORTALS_RESTRICTIONS, ex.getErrorCode());
			assertEquals("wrong error message", "Cannot be re-activated due to max portals number restrictions.",
					ex.getMessage());
		}
	}

	@Test
	public void activateTenant_success() throws Exception {
		String tenantId = "activateTenantSuccess";
		UUID ksTenantId = addTenantToDb(tenantId);

		// Deactivate the just created tenant, so we can activate it later on.
		// We only switch the according flag in database instead of launching a deactivation-request.
		em.getTransaction().begin();
		KernelTenant kernelTenant = em.find(KernelTenant.class, ksTenantId);
		kernelTenant.setStatus(TenantStatus.INACTIVE);
		em.persist(kernelTenant);
		em.getTransaction().commit();
		assertEquals("status must be INACTIVE", TenantStatus.INACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());

		boolean result = kernelManagementWs.activateTenant(tenantId);
		assertTrue("activation failed", result);
		assertEquals("status must be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertFalse("Tenant MUST loose deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSTENANT, KernelAuditingAction.SSMSMODIFY,
				tenantId, "Tenant status has been changed to 'ACTIVE'.", KernelModuleControl.ID, OPERATOR_NAME,
				OPERATOR_ROLE_ID, null);
	}

	@Test
	public void acceptTenantDeactivation_success() throws Exception {
		String tenantId = "deactTenantSuccessWithDeact";
		UUID ksTenantId = addTenantToDb(tenantId);

		// Deactivate the tenant. The tenant must still be active and a deactivation request must be created.
		assertTrue("deactivate tenant failed", kernelManagementWs.deactivateTenant(tenantId));
		assertEquals("here status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertTrue("Tenant MUST receive deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).get(0);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The operator of the tenant to be deactivated must accept the deactivation request.
		// We perform the according SOAP call.
		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId);
			assertEquals("sub-tenant initialisation failed", ksTenantId, tenantCtx.getKsTenantId());

			assertTrue("acceptTenantDeactivation returned false", kernelManagementWs.acceptTenantDeactivation());
			assertEquals("status must be INACTIVE", TenantStatus.INACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
			assertFalse("Tenant must loose deactivation request", tenantManager.isDeactivationRequested(ksTenantId));

			// Audits must be written. Validate these and the request must now be in state APPROVED.
			AuditingTestUtils.verifyLastButOneAudit(em, KernelAuditingSubject.SSMSTENANT, KernelAuditingAction.SSMSMODIFY, tenantId,
					"Deactivation Request approved. Tenant status has been changed to 'INACTIVE'.",
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSMODIFY, kernelEventRequest.getType().name(),
					String.format("Event request[ID=%s,TYPE=%s] was updated. Status was changed from WAITING to APPROVED.", kernelEventRequest.getId(), kernelEventRequest.getType()),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
			KernelEventRequest currentKernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
					EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.APPROVED).get(0);
			assertEquals("UUIDs must not differ", kernelEventRequest.getId(), currentKernelEventRequest.getId());
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		}
	}

	@Test
	public void acceptTenantDeactivation_otherTenant() throws Exception {
		String tenantId = "deactTenantOtherTenant";
		UUID ksTenantId = addTenantToDb(tenantId);
		String tenantId2 = "deactTenantOtherTenant2";
		UUID ksTenantId2 = addTenantToDb(tenantId2);

		// Deactivate the tenant. The tenant must still be active and a deactivation request must be created.
		assertTrue("deactivate tenant failed", kernelManagementWs.deactivateTenant(tenantId));
		assertEquals("here status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertTrue("Tenant MUST receive deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).get(0);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The operator of the tenant to be deactivated must accept the deactivation request.
		// But in this test another tenant tries to accept the deactivation request.
		// We perform the according SOAP call.
		// Note: the other tenant will not see the requests for the one tenant. This we validate in this test.
		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId2);
			assertEquals("sub-tenant initialisation failed", ksTenantId2, tenantCtx.getKsTenantId());

			assertThrows("wrong error message", ErrorCodes.INVALID_TENANT_ID,
					"There is no deactivation request to accept/reject.", () -> kernelManagementWs.acceptTenantDeactivation());

			assertEquals("status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		}
	}

	/**A master-tenant is not allowed to accept deactivation requests.
	 * @throws Exception
	 */
	@Test
	public void acceptTenantDeactivation_calledByMaster() throws Exception {
		String tenantId = "acceptTenantDeactivationCalledByMaster";
		UUID ksTenantId = addTenantToDb(tenantId);

		assertTrue("current-tenant must be master-tenant.", tenantCtx.isCurrentTenantMaster());

		// Note: This test does not require an existing deactivation request, because the check for master is
		// done before retrieving the request from database.

		assertThrows("wrong error message", ErrorCodes.INVALID_TENANT_ACCESS,
				"MASTER tenant can not accept/reject deactivation process.", () -> kernelManagementWs.acceptTenantDeactivation());

		assertEquals("status must still be ACTIVE", TenantStatus.ACTIVE,
				em.find(KernelTenant.class, ksTenantId).getStatus());
	}

	@Test
	public void acceptTenantDeactivation_noDeactivationRequest() throws Exception {
		String tenantId = "acceptTenantDeactivationNoRequest";
		UUID ksTenantId = addTenantToDb(tenantId);

		assertTrue("current-tenant must be master-tenant.", tenantCtx.isCurrentTenantMaster());

		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId);
			assertFalse("current-tenant must be sub-tenant.", tenantCtx.isCurrentTenantMaster());

			assertThrows("wrong error message", ErrorCodes.INVALID_TENANT_ID,
					"There is no deactivation request to accept/reject.", () -> kernelManagementWs.acceptTenantDeactivation());

			assertEquals("status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		}
	}

	@Test
	public void rejectTenantDeactivation_success() throws Exception {
		String tenantId = "rejectTenantDeactivationSuccess";
		UUID ksTenantId = addTenantToDb(tenantId);

		assertTrue("current-tenant must be master-tenant.", tenantCtx.isCurrentTenantMaster());

		// Deactivate the tenant. The tenant must still be active and a deactivation request must be created.
		assertTrue("deactivate tenant failed", kernelManagementWs.deactivateTenant(tenantId));
		assertEquals("here status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertTrue("Tenant MUST receive deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).get(0);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);

		// The operator of the tenant to be deactivated can now reject the deactivation request.
		// We perform the according SOAP call.
		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId);
			assertFalse("current-tenant must be sub-tenant.", tenantCtx.isCurrentTenantMaster());

			assertTrue("rejectTenantDeactivation failed", kernelManagementWs.rejectTenantDeactivation());
			assertEquals("status after rejectTenantDeactivation must be ACTIVE", TenantStatus.ACTIVE,
					em.find(KernelTenant.class, ksTenantId).getStatus());
			assertFalse("Tenant must loose deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSMODIFY,
					EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
					String.format("Event request[ID=%s,TYPE=%s] was updated. Status was changed from %s to %s.",
							kernelEventRequest.getId(), EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
							EventRequestStatus.WAITING.name(), EventRequestStatus.REJECTED.name())
							+ " Result was changed.",
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
			KernelEventRequest currentKernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
					EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.REJECTED).get(0);
			assertEquals("UUIDs must not differ", kernelEventRequest.getId(), currentKernelEventRequest.getId());
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		}
	}

	@Test
	public void rejectTenantDeactivation_calledByMaster() throws Exception {
		String tenantId = "rejectTenantDeactivationCalledByMaster";
		UUID ksTenantId = addTenantToDb(tenantId);

		assertTrue("current-tenant must be master-tenant.", tenantCtx.isCurrentTenantMaster());

		// Note: This test does not require an existing deactivation request, because the check for master is
		// done before retrieving the request from database.

		assertThrows("wrong error message", ErrorCodes.INVALID_TENANT_ACCESS,
				"MASTER tenant can not accept/reject deactivation process.", () -> kernelManagementWs.rejectTenantDeactivation());

		assertEquals("status must still be ACTIVE", TenantStatus.ACTIVE,
				em.find(KernelTenant.class, ksTenantId).getStatus());
	}

	@Test
	public void rejectTenantDeactivation_noDeactivationRequest() throws Exception {
		String tenantId = "rejectTenantDeactivationNoRequest";
		UUID ksTenantId = addTenantToDb(tenantId);

		assertTrue("current-tenant must be master-tenant.", tenantCtx.isCurrentTenantMaster());

		try {
			tenantCtx.initTenantByKsTenantId(ksTenantId);
			assertFalse("current-tenant must be sub-tenant.", tenantCtx.isCurrentTenantMaster());

			assertThrows("wrong error message", ErrorCodes.INVALID_TENANT_ID,
					"There is no deactivation request to accept/reject.", () -> kernelManagementWs.rejectTenantDeactivation());

			assertEquals("status must still be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		} finally {
			// back to master to don't break any other master coupled test.
			tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		}
	}

	@Test
	public void getTenants_NoPermission() throws Exception {
		KernelManagementWs kernelManagementWs_WithoutPermission = setupKernelManagementWs_WithoutPermission("abcde");

		try {
			kernelManagementWs_WithoutPermission.getTenants(null, null, null);
			fail("KernelManagementWSFault expected: permission denied");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("Wrong error message", "Permission denied.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getTenants_success() throws Exception {

		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());

		String tenant1 = "GetTenant1Active";
		String tenant2 = "GetTenant2Deleted";
		String tenant3 = "MASTER";

		createTenantOperator(tenant1);

		KernelTenantOperator kernelTenantOperator2 = createKernelTenantOperator(tenant2);
		UUID id2 = kernelTenantLogic.addTenant(kernelTenantOperator2);
		tenantManager.createTenantDeactivationRequest(id2);
		assertNotNull("Tenant was not created", id2);

		List<KernelTenantDto> allTenants = kernelManagementWs.getTenants(null, null, null);

		assertNotNull(allTenants.stream().filter(tenant -> tenant.getTenantId().equals(tenant1)).findFirst().get());
		assertNotNull(allTenants.stream().filter(tenant -> tenant.getTenantId().equals(tenant2)).findFirst().get());
		assertNotNull(allTenants.stream().filter(tenant -> tenant.getTenantId().equals(tenant3)).findFirst().get());

		// Range/Order validation
		RangeInput rangeInput = new RangeInput(0, 2);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		allTenants = kernelManagementWs.getTenants(rangeInput, null, paginationHolder);
		assertNotNull(allTenants);
		assertEquals(rangeInput.getLimit().intValue(), allTenants.size());

		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getRange());
		assertTrue(paginationHolder.value.getRange().getLimit() == rangeInput.getLimit());
		assertTrue(paginationHolder.value.getRange().getFrom() == rangeInput.getFrom());

		OrderInput orderInput = new OrderInput("invalidSortField", false);

		// Invalid Order
		try {
			kernelManagementWs.getTenants(rangeInput, orderInput, paginationHolder);
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.INVALID_ORDER.name(), e.getErrorCode().name());
		}
		orderInput.setField("tenantId");

		// Valid Order
		allTenants = kernelManagementWs.getTenants(rangeInput, orderInput, paginationHolder);
		assertNotNull(allTenants);
		assertEquals(rangeInput.getLimit().intValue(), allTenants.size());
		// assertEquals("Wrong tenant order", tenant3, allTenants.get(0).getTenantId());

		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getOrder());
		assertTrue(paginationHolder.value.getOrder().getField() == orderInput.getField());
		assertTrue(paginationHolder.value.getOrder().isAscending() == orderInput.isAscending());
	}

	@Test
	public void suspendTenant_success() throws Exception {

		String tenantId = "suspendTenant";

		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantId);
		UUID id = kernelTenantLogic.addTenant(kernelTenantOperator);
		assertNotNull("Tenant was not created", id);

		tenantCtx.initTenantByKsTenantId(id);

		try {
			boolean result = kernelManagementWs.suspendTenant();
			assertTrue(result);
		} catch (KernelManagementWSFault ex) {
			fail("error while sub-tenant suspending itself.");
		}
	}

	@Test
	public void suspendTenant_nonActiveTenant() throws Exception {

		String tenantId = "suspendTenantNonActive";

		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantId);
		UUID id = kernelTenantLogic.addTenant(kernelTenantOperator);
		assertNotNull("Tenant was not created", id);

		tenantCtx.initTenantByKsTenantId(id);
		tenantManager.suspendTenant(id);

		assertThrows("suspended tenenats cannot be suspended.", ErrorCodes.TENANT_SUSPENDED,
				"Tenant is in 'suspended' state.", () -> kernelManagementWs.suspendTenant());
	}

	@Test
	public void resumeTenant_success() throws Exception {

		String tenantId = "resumeTenant";

		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantId);
		UUID id = kernelTenantLogic.addTenant(kernelTenantOperator);
		assertNotNull("Tenant was not created", id);

		tenantCtx.initTenantByKsTenantId(id);
		tenantManager.suspendTenant(id); // before resume tenant, it must be "suspended" state.

		assertTrue("Resume failed", kernelManagementWs.resumeTenant());
	}

	@Test
	public void resumeTenant_nonSuspendedTenant() throws Exception {

		String tenantId = "resumeTenantFail";

		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantId);
		UUID id = kernelTenantLogic.addTenant(kernelTenantOperator);
		assertNotNull("Tenant was not created.", id);

		tenantCtx.initTenantByKsTenantId(id);

		try {
			kernelManagementWs.resumeTenant();
			fail("Exception expected, non-suspended tenant has been resumed.");
		} catch (KernelManagementWSFault ex) {
			assertEquals(ErrorCodes.TENANT_ALREADY_ACTIVED, ex.getErrorCode());
			assertEquals("wrong error message", "Tenant is not in 'suspended' state.", ex.getMessage());
		}
	}

	protected String composeEmail(String operatorName) {
		return operatorName + "@kobil.com";
	}

	private UUID addTenantToDb(String tenantId) throws Exception {
		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantId);
		UUID ksTenantId = kernelTenantLogic.addTenant(kernelTenantOperator);
		assertNotNull("Tenant was not created", ksTenantId);
		assertEquals("status must be ACTIVE", TenantStatus.ACTIVE, kernelTenantLogic.getKernelTenantByKsTenantId(ksTenantId).getStatus());
		return ksTenantId;
	}

	private KernelEventRequest deactivateTenant(UUID ksTenantId) throws Exception {
		tenantManager.createTenantDeactivationRequest(ksTenantId);
		assertEquals("status must be ACTIVE", TenantStatus.ACTIVE, em.find(KernelTenant.class, ksTenantId).getStatus());
		assertTrue("Tenant MUST receive deactivation request", tenantManager.isDeactivationRequested(ksTenantId));
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequestsForTenantByTypeAndStatus(ksTenantId,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).get(0);
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_ROLE_ID, null);
		return kernelEventRequest;
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, CertificateStates state) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf.generateCertificate(
				new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/", certFilename)));

		PKCS12 p12 = null;
		if (p12Filename != null) {
			p12 = new PKCS12(new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/", p12Filename)));
		}

		return KernelTestHelper.createKernelX509Certificate(certificate, p12, em, null, null, profile, state, false);
	}

	private KernelManagementWs setupKernelManagementWs_WithoutPermission(String userLoginId) throws Exception {
		kernelManagementWs.userSession = mock(UserSession.class);
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		when(kernelManagementWs.userSession.isUserinRole((Permission) any())).thenReturn(false);
		when(kernelManagementWs.userSession.getName()).thenReturn(userLoginId);
		return kernelManagementWs;
	}

	private KernelManagementWs setupKernelManagementWs() throws Exception {
		KernelManagementWs kernelManagementWs = new KernelManagementWs();
		kernelManagementWs.userSession = userSession;
		userSession.setCommonName(OPERATOR_NAME);
		KernelRole sysRole = kernelRoleLogic.getKernelRoleById(OPERATOR_ROLE_ID);
		userSession.setRole(sysRole);

		// give required permissions to the operator for IAM-processing
		Map<Integer, Set<Permission>> map = rolePermissionAssignment.getUnifiedRolePermissionMap();
		Set<Permission> permissions = map.get(OPERATOR_ROLE_ID);
		permissions.add(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
		permissions.add(KernelPermissions.KERNEL_IAM_SETTINGS_MANAGE);
		permissions.add(KernelPermissions.SSMS_TENANT_SUSPEND);
		permissions.add(KernelPermissions.SSMS_TENANT_DELETE_MANAGE);
		permissions.add(KernelPermissions.SSMS_TENANT_RESUME);
		permissions.add(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);

		X509CertificateLogic x509CertificateLogic = new X509CertificateLogic();
		ReflectionUtils.setSuperclassPrivateField(X509CertificateLogic.class, x509CertificateLogic, "em", em);
		ReflectionUtils.setPrivateField(x509CertificateLogic, "tenantCtx", tenantCtx);
		KernelCertificateLogic kernelCertificateLogic = new KernelCertificateLogic();
		ReflectionUtils.setPrivateField(kernelCertificateLogic, "x509CertificateLogic", x509CertificateLogic);
		kernelManagementWs.kernelCertificateLogic = kernelCertificateLogic;
		kernelManagementWs.userManager = userManager;
		kernelManagementWs.kernelGroupLogic = kernelGroupLogic;
		kernelManagementWs.renameUserLogic = renameUserLogic;
		kernelManagementWs.monitorLogic = monitorLogic;
		kernelManagementWs.kernelAuditingWSLogicWrapper = kernelAuditingWSLogicWrapper;
		kernelManagementWs.moduleManager = moduleManager;
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		kernelManagementWs.dbTextResources = dbTextResources;
		kernelManagementWs.tenantCtx = tenantCtx;
		kernelManagementWs.kernelConfigLogic = kernelConfigLogic;
		kernelManagementWs.kernelTenantLogic = kernelTenantLogic;
		kernelManagementWs.tenantManager = tenantManager;
		kernelManagementWs.kernelTenantRoleHelper = kernelTenantRoleHelper;
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		kernelManagementWs.eventRequestLogic = eventRequestLogic;
		kernelManagementWs.requestManager = requestManager;
		kernelManagementWs.licenceService = licenceService;
		kernelManagementWs.roleCertificateManager = roleCertificateManager;

		kernelManagementWs.kernelCommunicationInterface = kernelCommunication;

		// kernelManagementWs.fillAllowedFilters();
		ReflectionUtils.invokeMethod(kernelManagementWs, "fillAllowedFilters", new Object[] {});

		Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<>();
		allowedFilters.put("userID", new JPAFilterColumnInfo(KernelUserBase_.userLoginId, FilterType.STRING));
		allowedFilters.put("groupName", new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING));

		kernelManagementWs.allowedFilters = allowedFilters;

		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		ReflectionUtils.setPrivateField(kernelManagementWs, "kernelSettings", new KernelSettingsMaster());

		return kernelManagementWs;
	}

	private void createTenantOperator(String tenantLoginId) throws KernelTenantException {
		KernelTenantOperator kernelTenantOperator = createKernelTenantOperator(tenantLoginId);
		UUID id = kernelTenantLogic.addTenant(kernelTenantOperator);

		assertNotNull("Tenant was not created", id);
	}

	private static final KernelTenantOperator createKernelTenantOperator(String tenantLoginId) {
		return createKernelTenantOperator(tenantLoginId, null);
	}

	private static final KernelTenantOperator createKernelTenantOperator(String tenantLoginId, String email) {
		String contEmail = email != null ? email : DEFAULT_EMAIL;
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
		kernelTenantOperator.getKernelTenant().setTenantId(tenantLoginId);
		kernelTenantOperator.getKernelTenant().setContactEmail(contEmail);
		kernelTenantOperator.getKernelTenant().setContactPhone(DEFAULT_PHONE_NUMBER_TENANT);
		kernelTenantOperator.getKernelTenant().setCreateDate(new Date());
		kernelTenantOperator.getKernelTenant().setFullName(tenantLoginId + "FullName");
		kernelTenantOperator.getKernelTenant().setMaster(false);
		kernelTenantOperator.getKernelTenant().setStatus(TenantStatus.ACTIVE);
		kernelTenantOperator.getOperator().setCaKeyStorePassphrase("123456");
		kernelTenantOperator.getOperator().setCommonName(tenantLoginId);
		kernelTenantOperator.getOperator().setConfirmPassPhrase("123456");
		kernelTenantOperator.getOperator().setCountryCode("DE");
		kernelTenantOperator.getOperator().setEmail("operator@qq.qq");
		kernelTenantOperator.getOperator().setOrganization("organization");
		kernelTenantOperator.getOperator().setPassPhrase("123456");
		kernelTenantOperator.getOperator().setPhone(DEFAULT_PHONE_NUMBER_OPERATOR);
		kernelTenantOperator.getOperator().setTransportKeyPassPhrase("123456");

		return kernelTenantOperator;
	}

	private static final AddKernelTenantParam createKernelTenantParam(String tenantLoginId) {
		AddKernelTenantParam kernelTenantParam = new AddKernelTenantParam();
		kernelTenantParam.setTenantLoginId(tenantLoginId);
		kernelTenantParam.setContactEmail("test@email.com");
		kernelTenantParam.setContactPhone("1234567890");
		kernelTenantParam.setShared(false);
		kernelTenantParam.setDefaultTenant(false);
		kernelTenantParam.setOrganization("organization");
		kernelTenantParam.setPassPhrase("123456");
		kernelTenantParam.setCountryCode("DE");
		kernelTenantParam.setCaKeyStorePassphrase("123456");
		kernelTenantParam.setCommonName(CN_OPERATOR_CERT);
		kernelTenantParam.setConfirmPassPhrase("123456");

		return kernelTenantParam;
	}

	private static EditKernelTenantParam createEditKernelTenantParam(String tenantLoginId, String newTenantLoginId,
			String email, String phone, boolean shared, boolean defaultenant) {
		EditKernelTenantParam kernelTenantParam = new EditKernelTenantParam();
		kernelTenantParam.setTenantLoginId(tenantLoginId);
		kernelTenantParam.setNewTenantLoginId(newTenantLoginId);
		kernelTenantParam.setContactEmail(email);
		kernelTenantParam.setContactPhone(phone);
		kernelTenantParam.setShared(shared);
		kernelTenantParam.setDefaultTenant(defaultenant);

		return kernelTenantParam;
	}

	private void modifyTenantStatus(UUID id, TenantStatus status) {
		KernelTenant tenant = em.find(KernelTenant.class, id);
		em.getTransaction().begin();
		tenant.setStatus(status);
		em.getTransaction().commit();
		
		assertEquals("status must be " + status.name(), status, em.find(KernelTenant.class, id).getStatus());
	}

	private void makeMasterDefault(boolean isDefault) {
		KernelTenant master = em.find(KernelTenant.class, masterTenant.getKsTenantId());
		em.getTransaction().begin();
		master.setDefaultTenant(isDefault);
		em.getTransaction().commit();
	}

	private void validateMasterTenantWasNotChanged() throws KernelTenantException {
		KernelTenant tenant = kernelTenantLogic.getKernelTenantByTenantId("MASTER");
		verifyTenant(tenant, "MASTER", null, null, true, true);
	}

	private void validateOriginalTenantWasNotChanged(String tenantId) throws KernelTenantException {
		KernelTenant tenant = kernelTenantLogic.getKernelTenantByTenantId(tenantId);
		verifyTenant(tenant, tenantId, DEFAULT_EMAIL, DEFAULT_PHONE_NUMBER_TENANT, NO_SHARED_TENANT, NO_DEFAULT_TENANT);
	}

	private static void verifyTenant(final KernelTenant tenantFromDb, final String tenantLoginId, final String email,
			final String phone, final boolean shared, final boolean defaultTenant) {
		assertNotNull("tenantFromDb must not be null", tenantFromDb);
		assertEquals("tenantLoginId wrong", tenantLoginId, tenantFromDb.getTenantId());
		assertEquals("email wrong", email, tenantFromDb.getContactEmail());
		assertEquals("phone wrong", phone, tenantFromDb.getContactPhone());
		assertEquals("shared wrong", shared, tenantFromDb.isShared());
		assertEquals("defaultTenant wrong", defaultTenant, tenantFromDb.isDefaultTenant());
	}

	private static final KernelCvcertificate createCVCACertificate()
			throws IOException, PKCSException, InvalidKeyException, NoSuchAlgorithmException, CodingException {

		EncryptedPrivateKeyInfo cvcaPrivateKey = KeyStoreCreator
				.generatePKCS8PassphraseEncrypted(
						PKIUtils.extractPrivateKeyFromP12(
								new PKCS12(new FileInputStream("testdata/asmca/ssms-test-asmca.p12")), "123456"),
						"123456");

		CVCertificate cvCert = new CVCertificate(
				new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.cvcrt"));

		KernelCvcertificate kernelCvcertificate = new KernelCvcertificate();
		kernelCvcertificate.setChr(cvCert.getCHRValue());
		kernelCvcertificate.setPrivateKey(DerCoder.encode(cvcaPrivateKey.toASN1Object()));
		kernelCvcertificate.setPrivateKeyType(CVKeyContainerTypes.PKCS8_ENCRYPTED.name());
		kernelCvcertificate.setProfile((short) CVCertificateProfiles.CV_CA.getValue());
		kernelCvcertificate.setCar("car");
		kernelCvcertificate.setCert(cvCert.getEncoded());
		kernelCvcertificate.setCed(new Date());
		kernelCvcertificate.setBlocked((byte) 0x00);
		return kernelCvcertificate;

	}

	private static final void assertThrows(@NotNull final String message, @NotNull final ErrorCodes expectedErrorCode,
			@NotNull final String expectedErrorMessage, ThrowingRunnable call) {
		try {
			call.run();
			fail(message + ": Should have failed with exception.");
		} catch (KernelManagementWSFault fault) {
			assertEquals(message, expectedErrorCode, fault.getErrorCode());
			assertEquals(message, expectedErrorMessage, fault.getMessage());
		}
	}

	private interface ThrowingRunnable {
		void run() throws KernelManagementWSFault;
	}
}