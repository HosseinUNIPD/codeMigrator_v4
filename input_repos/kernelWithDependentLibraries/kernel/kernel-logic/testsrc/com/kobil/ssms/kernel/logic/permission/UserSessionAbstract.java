package com.kobil.ssms.kernel.logic.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.FileInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.enterprise.inject.New;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.servlet.http.HttpSession;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LoginException;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantTestHelper;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.LoginOperator;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.utils.ReflectionUtils;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class UserSessionAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
				TransactionMethodStackProducer.class, RoleCertificateManager.class, RolePermissionAssignment.class,
				RolePermissionLogic.class, PermissionEscape.class, UserManager.class, X509CertificateLogic.class,
				DatabaseEncryption.class, KernelRoleLogic.class, InformationManager.class, UserRoleMgtLogic.class,
				KernelAuditingLogic.class, LocaleBean.class, SsmsAudit.class, ITTestAuditingLogic.class,
				UpdateLoginDate.class, TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, TestTraceManager.class, 
				SpanInformationLogicKernel.class, KernelCVCertificateLogic.class, KernelTenantLogic.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				SsmsMonitorManager.class, EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	EntityManager em;

	@Inject
	KernelSettings kernelSettings;

	@Inject
	@New
	UserSession userSession;

	@Inject
	TenantContext tenantCtx;

	@Inject
	TemporaryBlockedOperators temporaryBlockedOperators;

	private static final int DEFAULT_BLOCK_DURATION = ReflectionUtils.getPrivateStaticField(TemporaryBlockedOperators.class, "DEFAULT_BLOCK_DURATION");
	
	private static boolean firstTest = true;

	public static final String OFFICER1 = "Officer1";

	public static final String SUPER_ADMIN = "SuperAdmin";

	public static final String SUPER_ADMIN_PW = "SuperAdminPw";

	public static final String EMPTY_ADMIN = "emptyAdmin";

	public static final String EMPTY_ADMIN_PW = "emptyAdminPw";

	public static final String URL_FACES = "/faces";

	public static final String MY_IP = "1.2.3.4";

	private static CertificateFactory cf;
	private static UUID expectedTenantUUID;
	private static X509Certificate x509_SuperAdminCert =  null;
	
	public final static String TESTDATA_FOLDER = "testdata/certificatemanagement/";

	public static final String SERIAL_NO_1 = "00000000201202151458261980356627";

	public static final String SUBJECT_DN = "CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE";
	public static final String ISSUER_DN = "CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE";

	@Inject
	ITTestAuditingLogic iTTestAuditingLogic;

	@Inject
	UpdateLoginDate updateLoginDate;
	
	@Inject
	RoleCertificateManager roleCertificateManager;

	@Inject
	MasterTenant masterTenant;

	@Inject
	TenantContext tenantContext;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@BeforeClass
    public static void setupClass() {
        firstTest = true;
    }
	
	@Before
	public void setUp() throws Exception {

		if (firstTest == true) {
			firstTest = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			cf = CertificateFactory.getInstance("X.509");

			x509_SuperAdminCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_SuperAdminCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);
			// create role, which has no permission, in db
			KernelRole testRole = UserSessionAbstract.createKernelRoleInDb(kernelRoleLogic, em, tenantContext, "emptyRole", true, false, false);
			KernelX509Certificate emptyRoleCert = UserSessionAbstract.createKernelX509CertificateWithEmptyRole(SERIAL_NO_1, EMPTY_ADMIN,
					EMPTY_ADMIN_PW.getBytes(), "email1", CertificateProfiles.X509_SSL_CLIENT, testRole);
			em.getTransaction().begin();
			em.persist(emptyRoleCert);
			em.getTransaction().commit();

			// create another operator cert in db
			X509Certificate x509_OfficerCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream("testdata/x509CertificateLogicCertificates/dsm-KeyRecoveryOfficer1.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_OfficerCert,
					new PKCS12(new FileInputStream("testdata/x509CertificateLogicCertificates/dsm-KeyRecoveryOfficer1.p12")), em, OFFICER1,
					"Officer1_pw", CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			KernelTenantTestHelper.createSubtenantInDb(em); // The subtenant will not be used during this test. It exists only to ensure all processes are done with masterTenant.

			expectedTenantUUID = tenantCtx.getKsTenantId(); // this is the masterTenant
		}
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void verifyGuiLogin_ExceptionThrownBy_verifyAndSetCredentials() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator(SUPER_ADMIN, SUPER_ADMIN_PW.getBytes(), "MASTER");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);
		int sizeBefore = KernelTestHelper.getCountOfBlockedOperators(temporaryBlockedOperators);

		UserSession userSession = setupUserSession();
		userSession.roleCertificateManager = null; // results in a NullPointerException, which leads to the planned exception
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertFalse("wrong return value", loginVerified);
		validateRequestFailed(userSession);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, KernelTestHelper.getCountOfBlockedOperators(temporaryBlockedOperators));

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, "SuperAdmin", "SuperAdmin", null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_ExceptionThrownBy_operator_empty() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator("", SUPER_ADMIN_PW.getBytes(), "MASTER");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);
		int sizeBefore = KernelTestHelper.getCountOfBlockedOperators(temporaryBlockedOperators);

		UserSession userSession = setupUserSession();
		userSession.roleCertificateManager = null; // results in a NullPointerException
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertFalse("wrong return value", loginVerified);
		validateRequestFailed(userSession);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, KernelTestHelper.getCountOfBlockedOperators(temporaryBlockedOperators));

		assertEquals("wrong count of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, "<not set>", "<not set>", null,  MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_TenantDoesNotExist() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator(SUPER_ADMIN, SUPER_ADMIN_PW.getBytes(), "NotExistingTenant");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		UserSession userSession = setupUserSession();
		int sizeBefore = KernelTestHelper.getCountOfBlockedOperators(temporaryBlockedOperators);
		try {
			userSession.verifyGuiLogin(loginOperator, request);
			fail("exception expected");
		} catch (KernelTenantException e) {
			assertEquals("wrong message", "Tenant with tenantId[NotExistingTenant] not found.", e.getMessage());
		}
		validateRequestFailed(userSession);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, KernelTestHelper.getCountOfBlockedOperators(temporaryBlockedOperators));

		assertEquals("wrong count of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password failed: Tenant with tenantId[NotExistingTenant] not found.",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_CertNotInDb() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator("XXXX", SUPER_ADMIN_PW.getBytes(), "MASTER");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		UserSession userSession = setupUserSession();
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertFalse("wrong return value", loginVerified);
		validateRequestFailed(userSession);

		String name = loginOperator.getAsString();
		KernelTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(name), name, DEFAULT_BLOCK_DURATION);

		assertEquals("wrong count of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password: Operator not found",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, "XXXX", "XXXX", null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_UnknownOperator() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator("unknown", SUPER_ADMIN_PW.getBytes(), "MASTER");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		UserSession userSession = setupUserSession();
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertFalse("wrong return value", loginVerified);
		validateRequestFailed(userSession);

		String name = loginOperator.getAsString();
		KernelTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(name), name, DEFAULT_BLOCK_DURATION);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password: Operator not found",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, "unknown", "unknown", null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_PasswordEmpty() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator(OFFICER1, "".getBytes(), "MASTER");
		String name = loginOperator.getAsString();
		Integer actualBlockDuration = KernelTestHelper.getBlockDurationFor(name, temporaryBlockedOperators);

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		UserSession userSession = setupUserSession();
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertFalse("wrong return value", loginVerified);
		validateRequestFailed(userSession);

		// Note: Methods verifyGuiLogin_PasswordEmpty and verifyGuiLogin_PasswordWrong use the same operator. The blockDuration depends on which method is run first.
		KernelTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(name), name, (actualBlockDuration != null ? actualBlockDuration.intValue() * 2 : DEFAULT_BLOCK_DURATION));

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password: Operator Credentials missing or invalid",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, "Officer1", "Officer1", null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_PasswordWrong() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator(OFFICER1, "wrong".getBytes(), "MASTER");
		String name = loginOperator.getAsString();
		Integer actualBlockDuration = KernelTestHelper.getBlockDurationFor(name, temporaryBlockedOperators);

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		UserSession userSession = setupUserSession();
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertFalse("wrong return value", loginVerified);
		validateRequestFailed(userSession);

		// Note: Methods verifyGuiLogin_PasswordEmpty and verifyGuiLogin_PasswordWrong use the same operator. The blockDuration depends on which method is run first.
		KernelTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(name), name, (actualBlockDuration != null ? actualBlockDuration.intValue() * 2 : DEFAULT_BLOCK_DURATION));

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password: Incorrect password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, "Officer1", "Officer1", null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_MissingPermission() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator(EMPTY_ADMIN, EMPTY_ADMIN_PW.getBytes(), "MASTER"); // EMPTY_ADMIN has no roles

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		UserSession userSession = setupUserSession();
		try {
			userSession.verifyGuiLogin(loginOperator, request);
			fail("exception expected");
		} catch (LoginException e) {
			assertEquals("wrong message", "Missing permission for SSMS_VIEW", e.getMessage());
		}
		validateRequestFailed(userSession);

		String name = loginOperator.getAsString();
		KernelTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(name), name, DEFAULT_BLOCK_DURATION);
		// User certificate for emptyAdmin is missing permission
		assertEquals("wrong count of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password failed: Missing permission for SSMS_VIEW",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, EMPTY_ADMIN, EMPTY_ADMIN, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_success() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		LoginOperator loginOperator = new LoginOperator(SUPER_ADMIN, SUPER_ADMIN_PW.getBytes(), "MASTER");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertTrue("wrong return value", loginVerified);
		validateRequestSucceeded(userSession, request.getSession(), 960, "SuperAdmin", "SuperAdmin", sslId);
		String name = loginOperator.getAsString();
		assertNull("BlockData must not exist", temporaryBlockedOperators.getBlockDataForOperator(name));

		assertEquals("wrong count of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "GUI login with username/password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, "SuperAdmin", "SuperAdmin", 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void verifyGuiLogin_success_AuditFilteredOut() throws Exception {
		LoginOperator loginOperator = new LoginOperator(SUPER_ADMIN, SUPER_ADMIN_PW.getBytes(), "MASTER");

		String sslId = "MySslId";
		MyHttpServletRequest request = setupMyHttpServletRequest(sslId);

		Set<Integer> auditFilter = new HashSet<>();
		auditFilter.add(KernelAuditingAction.SSMSLOGIN.getKey());
		UserSession userSession = setupUserSessionWithAuditFilter(auditFilter);

		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean loginVerified = userSession.verifyGuiLogin(loginOperator, request);

		assertTrue("wrong return value", loginVerified);
		validateRequestSucceeded(userSession, request.getSession(), 960, "SuperAdmin", "SuperAdmin", sslId);
		String name = loginOperator.getAsString();
		assertNull("BlockData must not exist", temporaryBlockedOperators.getBlockDataForOperator(name));

		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	private UserSession setupUserSession() {
		userSession.roleCertificateManager = roleCertificateManager;
		iTTestAuditingLogic.setAuditFilter(null);
		userSession.ssmsAudit = iTTestAuditingLogic;
		userSession.kernelSettings = kernelSettings;
		userSession.updateLoginDate = updateLoginDate;
		userSession.tenantCtx = tenantContext;
		userSession.masterTenant = masterTenant;
		return userSession;
	}

	private UserSession setupUserSessionWithAuditFilter(Set<Integer> auditFilter) {
		UserSession userSession = new UserSession();
		userSession.roleCertificateManager = roleCertificateManager;
		iTTestAuditingLogic.setAuditFilter(auditFilter);
		userSession.ssmsAudit = iTTestAuditingLogic;
		userSession.kernelSettings = kernelSettings;
		userSession.updateLoginDate = updateLoginDate;
		userSession.tenantCtx = tenantContext;
		userSession.temporaryBlockedOperators = temporaryBlockedOperators;
		return userSession;
	}

	public static void validateRequestFailed(UserSession userSession) {
		assertNull("PricipalName must not be set in UserSession", userSession.getPrincipalName());
		assertTrue("commonName must not be set in UserSession", userSession.getCommonName() == null || userSession.getCommonName().isEmpty() == true);
		assertNull("KernelRole must not be set in UserSession", userSession.getRole());
		assertNull("sslId must not be set in UserSession", userSession.getSslId());
	}

	public static void validateRequestSucceeded(UserSession userSession, HttpSession httpSession,
			int expectedTimeout, String expectedPrincipalName, String expectedCommonName, String sslId) {
		assertEquals("wrong PricipalName", expectedPrincipalName, userSession.getPrincipalName());
		assertEquals("wrong commonName", expectedCommonName, userSession.getCommonName());
		assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
		assertEquals("wrong sslId", sslId, userSession.getSslId());
		assertEquals("wrong MaxInactiveInterval", expectedTimeout, httpSession.getMaxInactiveInterval());
	}

	public static KernelX509Certificate createKernelX509CertificateWithEmptyRole(String serialNo, String operatorName,
			byte[] passPhrase, String email, CertificateProfiles certificateProfiles, KernelRole role)
			throws DatabaseEncryption.DatabaseDecryptionException {
		Date currentDate = new Date();

		KernelX509Certificate kernelX509Certificate = new KernelX509Certificate();
		kernelX509Certificate.setId(new KernelX509CertificatePK(ISSUER_DN, serialNo));
		kernelX509Certificate.setSubjectDN(SUBJECT_DN);
		kernelX509Certificate.setNotBefore(currentDate);
		kernelX509Certificate.setNotAfter(currentDate);
		kernelX509Certificate.setProfile(certificateProfiles.name());
		kernelX509Certificate.setState("PRODUCED");
		kernelX509Certificate.setBlocked(false);
		kernelX509Certificate.setCert(new byte[]{45});
		kernelX509Certificate.setPrivateKey(new byte[]{});
		kernelX509Certificate.setPrivateKeyType("PKCS12");
		kernelX509Certificate.setName(operatorName);
		kernelX509Certificate.setEmail(email);
		kernelX509Certificate.setPassword(DatabaseEncryption.encryptDbData(passPhrase));
		kernelX509Certificate.setRole(role);
		kernelX509Certificate.setRoleId(role.getId());

		return kernelX509Certificate;
	}

	public static KernelRole createKernelRoleInDb(final KernelRoleLogic kernelRoleLogic, final EntityManager em, final TenantContext tenantContext,
			final String roleName, final boolean isActive, final boolean isSystemRole, final boolean isAccessToAllUsers) throws Exception {
		KernelRole role = new KernelRole();
		role.setActive(isActive);
		role.setRole(roleName);
		role.setSystemRole(isSystemRole);
		role.setAccessToAllUsers(isAccessToAllUsers);
		kernelRoleLogic.addRole(role.getRole(), role.isActive(), role.isSystemRole(), role.isAccessToAllUsers());

		KernelRole kernelRole = kernelRoleLogic.getKernelRolesByName(roleName).get(0);
		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD,
				roleName,
				String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s", roleName, isAccessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
				KernelModuleControl.ID);

		return kernelRole;
	}

	public static MyHttpServletRequest setupMyHttpServletRequest(String sslId) {
		MyHttpServletRequest request = new MyHttpServletRequest();
		request.setServletPath(URL_FACES);
		request.setAttribute("javax.servlet.request.ssl_session_id", sslId);
		request.setRemoteAddress(MY_IP);

		MyHttpSession myHttpSession = new MyHttpSession();
		request.setSession(myHttpSession);
		return request;
	}
}
