package com.kobil.ssms.kernel.realm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.FileInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingBuffer;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogic;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.IamLoginTest;
import com.kobil.ssms.kernel.logic.iam.MyTokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettings;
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
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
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
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantTestHelper;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.HttpHandler_IAM;
import com.kobil.ssms.test.SimulatedHttpServer;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;

import iaik.pkcs.pkcs12.PKCS12;

/**
 * @author Joachim Frank
 *
 */
@SuppressWarnings("restriction")
public abstract class SsmsLoginFilterNoSoapIamEnabledPart2SubtenantIsDefaultAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingBuffer.class,  KernelAuditingAssignment.class,
				KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
				IamSettingsProducer.class, LocalConfigProvider.class, CommunicationManager.class,
				KernelRemoteLogic.class, ModuleManager.class, PathProvider.class, LicenceService.class,
				ServerLogic.class, UpdateLoginDate.class, KernelAuditingLogic.class, KernelGroupLogic.class,
				RenameUserLogic.class, MonitorLogic.class, KernelModuleControlMgt.class, SsmsSyncServiceBuffer.class,
				SsmsSyncServiceProvider.class, CalculateConfigValue.class, SyncServicesMonitor.class,
				DbTextResources.class, KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, LocaleBean.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, TenantContextMock.class,
				IamSettingsProducer.class, IamLogin.class, MasterTenant.class, KernelTenantLogic.class,
				DefaultTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				TenantSessionContext.class, SsmsTasksManager.class, SsmsMonitorManager.class, KernelModuleMonitor.class,
				RequestsStatisticsManager.class, EventRequestLogic.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, MyTokenVerifier.class };
	}

	@Inject
	private EntityManager em;

	@Inject
	private EntityManagerProducer emp;

	@Inject
	private KernelConfigLogic kernelConfigLogic;

	@Inject
	private LocalConfigProvider localConfigProvider;

	@Inject
	private UserSession userSession;

	@Inject
	private KernelMgtAuditingLogic kernelMgtAuditingLogic;

	@Inject
	private KernelSettings kernelSettings;

	@Inject
	private IamSettings iamSettings;

	@Inject
	private IamConfigHolder iamConfigHolder;

	@Inject
	private MyTokenVerifier myTokenVerifier;

	@Inject
	private IamDataManager iamDataManager;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private MasterTenant masterTenant;

	@Inject
	private X509CertificateLogic x509CertificateLogic;

	@Inject
	KernelTenantLogic kernelTenantLogic;

	@Inject
	private TemporaryBlockedOperators temporaryBlockedOperators;

	@Inject
	private DefaultTenant defaultTenant;

	@Inject
	private TraceManager traceManager;

	private static boolean firstRun = true;

	private static final String WEB_NAME = "MyWebName";

	private static final int MGT_PORT = 8443; // if 12345 then the SsmsLoginFilter failed at check "localPort != managementPort", because the managementPort was initiated after a LogicLayerException with masterTenant

	private static final String MY_IP = SsmsLoginFilterTestHelper.MY_IP;

	private static final String SUPER_ADMIN = "SuperAdmin";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";

	private static final String STATE = SsmsLoginFilterTestHelper.STATE;
	private static final String NONCE = SsmsLoginFilterTestHelper.NONCE;
	private static final String ENCODED_SLASH = SsmsLoginFilterTestHelper.ENCODED_SLASH;
	private static final String ENCODED_COLON = SsmsLoginFilterTestHelper.ENCODED_COLON;

	private static final String MY_CLIENT_ID = SsmsLoginFilterTestHelper.MY_CLIENT_ID;
	private static final String CLIENT_SECRET = SsmsLoginFilterTestHelper.CLIENT_SECRET;
	private static final String SCOPE_WITH_BLANK = SsmsLoginFilterTestHelper.SCOPE_WITH_BLANK;
	private static final String PLUS_ENCODED_SCOPE = SsmsLoginFilterTestHelper.PLUS_ENCODED_SCOPE;
	private static final String URL_SSMS_GUI = SsmsLoginFilterTestHelper.URL_SSMS_GUI;
	private static String encodedUrlSsmsGui;
	private static final String CONTEXT_PATH = "/ssms-gui";
	private static final String AUTHORIZATION_CODE_ENDPOINT = SsmsLoginFilterTestHelper.AUTHORIZATION_CODE_ENDPOINT;
	private static final String TOKEN_ENDPOINT = SsmsLoginFilterTestHelper.TOKEN_ENDPOINT;
	private static String urlIAM;
	private static final String URL_JWK_SET_URL = "http://localhost/myJwkSetUrl";

	private static final String NOT_SET = KernelTestHelper.NOT_SET;

	private static CertificateFactory cf;
	private static UUID expectedTenantUUID;
	private static UUID subTenantUUID;
	private static String subTenantLoginId;

	private final static String TESTDATA_FOLDER = "testdata/certificatemanagement/";

	private static HttpServer simulatedIamServer;
	private static final String CONTEXT_PATH_TOKEN_ENDPOINT = TOKEN_ENDPOINT;

	private static final String OPERATOR_NAME = "myOperator";

	protected static void setupBeforeDatabaseInitialization() throws Exception {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@BeforeClass
	public static void setupClass() {
		firstRun = true;
	}

	@AfterClass
	public static void cleanup() {
		simulatedIamServer.stop(0);
	}

	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			cf = CertificateFactory.getInstance("X.509");
			X509Certificate x509_SuperAdminCert = (X509Certificate) cf
				.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_SuperAdminCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			KernelTenant subTenant = KernelTenantTestHelper.createSubtenantInDb(em);
			subTenantUUID = subTenant.getId();
			subTenantLoginId = subTenant.getTenantId();
			tenantCtx.switchTenant(subTenantUUID);
			assertEquals("Was not switched to sub tenant", subTenantLoginId, tenantCtx.getTenantId());

			X509Certificate x509_subAdminCert = (X509Certificate) cf
				.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_subAdminCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			expectedTenantUUID = subTenantUUID;

			KernelTenantTestHelper.setDefaultTenant(kernelTenantLogic, em, masterTenant.getKsTenantId(), false);
			KernelTenantTestHelper.setDefaultTenant(kernelTenantLogic, em, subTenantUUID, true);

			simulatedIamServer = SimulatedHttpServer.startHttpServer();
			urlIAM = "http://localhost:" + simulatedIamServer.getAddress().getPort();

			SsmsLoginFilterTestHelper.addKernelConfigToDb(WEB_NAME, MGT_PORT, em, kernelConfigLogic);

			// The subTenant is default, so we do not need to explicitly set the tenant
			encodedUrlSsmsGui = (URL_SSMS_GUI).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", "%3F").replace("=", "%3D");
		}
		tenantCtx.switchToMasterTenant();
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setEnableSSL_SessionVerification(true);
		kernelSettings.setAuditFilter("");
		kernelMgtAuditingLogic.listenKernelSettings(kernelSettings);

		tenantCtx.switchTenant(subTenantUUID);
		iamSettings.setEnableIAM(true);
		iamSettings.setUseNonce(true);
		iamSettings.setIamUrl(urlIAM);
		iamSettings.setAuthorizationCodeEndpoint(AUTHORIZATION_CODE_ENDPOINT);
		iamSettings.setTokenEndpoint(TOKEN_ENDPOINT);
		iamSettings.setJwkSetUrl(URL_JWK_SET_URL);
		iamSettings.setClientId(MY_CLIENT_ID);
		iamSettings.setClientSecret(CLIENT_SECRET);
		iamSettings.setScope(SCOPE_WITH_BLANK);
		iamConfigHolder.init(iamSettings);

		resetUserSession();

		iamDataManager.entries().clear(); // it's easier to start with a fresh map
	}

	private void resetUserSession() {
		userSession.setLoggedIn(false);
		userSession.setPrincipalName(null);
		userSession.setOperator(null);
		userSession.setCommonName(null);
		userSession.setSslId(null);
		userSession.setRole(null);
		userSession.setIpAddress(null);
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	@Test
	public void doFilter_TargetServerDoesNotExist() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		String urlWhichIsNoIam = "http://this.iamserver.does.not.exist.com";
		iamSettings.setIamUrl(urlWhichIsNoIam);
		iamConfigHolder.init(iamSettings);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, urlWhichIsNoIam);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM/browser gave an 'code'.
		// Then SSMS must communicate to IAM, but this server does not exist.
		MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_SEND_HTTP_REQUEST",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	/**SSMS receives "<h1>404 Not Found</h1>No context found for request".
	 * This is no correct JWT-token!
	 * @throws Exception
	 */
	@Test
	public void doFilter_TargetServerDoesNotHaveTokenEndpoint() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM/browser gave an 'code'.
		// Then SSMS must communicate to IAM, but this server does not have the required endpoint.
		MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_ERROR",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_IamDoesNotRespondWithinTimeout() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		int backup = iamSettings.getConnectTimeout();
		iamSettings.setSocketTimeout(100); // adjust the timeout value, so we need not wait too long
		iamConfigHolder.init(iamSettings);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM/browser gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM does not respond within timeout.
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(null);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);
		httpHandler.setResponseIsOnHold(true);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			// This call is blocking until we run into timeout.
			ssmsLoginFilter.doFilter(request, response, chain);
			// We check, whether SSMS gave us the correct response.
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_SEND_HTTP_REQUEST",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			httpHandler.setResponseIsOnHold(false);
			// wait some time, so the simulated IAM can send his response
			Thread.sleep(200);
			simulatedIamServer.removeContext(context_TokenEndpoint);
			
			iamSettings.setSocketTimeout(backup);
			iamConfigHolder.init(iamSettings);
		}
	}

	@Test
	public void doFilter_IamResponseIsNoJson() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with a non-JSON-format.
		String responseOfIam = "This is no JSON.";
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_PARSE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseGivesError() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with an error.
		String responseOfIam = "{\"error\":\"myError\",\"error_description\":\"myerrorDescription\"}";
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		httpHandler.setStatusCode(400);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_ERROR",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseDoesNotContainIdToken() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds without "id_token".
		String responseOfIam = "{\"access_token\":\"abc\"}";
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_PARSE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenDoesNotHave3Parts() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = "{\"access_token\":\"abc\", \"id_token\":\"2DotsAreMissing\"}";
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_PARSE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenPayloadIsNotBase64() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = "{\"access_token\":\"abc\", \"id_token\":\"MiddlePart.IsNot.Base64\"}";
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_PARSE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenPayloadIsNotJson() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

    	java.util.Base64.Encoder encoder = java.util.Base64.getUrlEncoder();
    	String middlePart = new String(encoder.encode("middlePart".getBytes()));

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = "{\"access_token\":\"abc\", \"id_token\":\"FirstPart." + middlePart + ".ThirdPart\"}";
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_TOKEN_RESPONSE_PARSE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

// SSMS doesn't support AccessToken
//	@Test
//	public void doFilter_IamResponseAccessTokenVerificationFails() throws Exception {
//		int auditsBefore = KernelTestHelper.getAuditCount(em);
//		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
//		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
//		String state = params.get(STATE);
//
//		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.
//
//		// We simulate, that IAM gave an 'code'.
//		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
//		String responseOfIam = IamLoginTest.createTokenData(null, "nonce", "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
//		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
//		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);
//
//		try {
//			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
//			MyHttpServletResponse response = new MyHttpServletResponse();
//			MyFilterChain chain = new MyFilterChain();
//			int sizeBefore = getCountOfBlockedOperators();
//			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(true);
//			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);
//
//			ssmsLoginFilter.doFilter(request, response, chain);
//			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
//			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
//
//			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
//			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_VERIFY_ACCESS_TOKEN",
//					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
//					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
//		} finally {
//			simulatedIamServer.removeContext(context_TokenEndpoint);
//		}
//	}

	@Test
	public void doFilter_IamResponseIdentityTokenIsMissing() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		boolean doNotCreateIdToken = true;
		String responseOfIam = IamLoginTest.createTokenData(null, "nonce", "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, doNotCreateIdToken, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_MISSING_ID_TOKEN",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	/**Simulate that issuer (iss), audience (aud), expiration time (exp) or signature do not match.
	 * @throws Exception
	 */
	@Test
	public void doFilter_IamResponseIdentityTokenCannotBeValidated() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = IamLoginTest.createTokenData(null, "nonce", "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(true); // Simulate that issuer (iss), audience (aud) or signature does not match.

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_VERIFY_IDENTITY_TOKEN",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	// TODO This test should detect an expired token, but myTokenVerifier (mocked myTokenVerifier) does not validate the exp.
//	@Test
//	public void doFilter_IamResponseIdentityTokenExpired() throws Exception {
//		int auditsBefore = KernelTestHelper.getAuditCount(em);
//		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
//		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
//		String state = params.get(STATE);
//		String nonce = params.get(NONCE);
//
//		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.
//
//		// We simulate, that IAM gave an 'code'.
//		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
//		int minutesExpired = 100;
//		String responseOfIam = IamLoginTest.createTokenData(minutesExpired, nonce, "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
//		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
//		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);
//
//		try {
//			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
//			MyHttpServletResponse response = new MyHttpServletResponse();
//			MyFilterChain chain = new MyFilterChain();
//			int sizeBefore = getCountOfBlockedOperators();
//			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
//			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);
//
//			ssmsLoginFilter.doFilter(request, response, chain);
//			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
//			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
//
//			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
//			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_VERIFY_IDENTITY_TOKEN",
//					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
//					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
//		} finally {
//			simulatedIamServer.removeContext(context_TokenEndpoint);
//		}
//	}

	@Test
	public void doFilter_IamResponseIdentityMissingNonce() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String missingNonce = null;
		String responseOfIam = IamLoginTest.createTokenData(5, missingNonce, "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_MISSING_NONCE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_NAME, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdentityContainsInvalidNonce() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String nonceInvalid = "nonceInvalid";
		String responseOfIam = IamLoginTest.createTokenData(5, nonceInvalid, "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_INVALID_NONCE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_NAME, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdentityTokenContainsNoOperator() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String missingOperator = null;
		String responseOfIam = IamLoginTest.createTokenData(3, "nonce", "iamUrl", "clientId", missingOperator, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_MISSING_OPERATOR",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdentityTokenContainsNoTenant() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String missingTenantId = null;
		String responseOfIam = IamLoginTest.createTokenData(3, "nonce", "iamUrl", "clientId", OPERATOR_NAME, missingTenantId, null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_MISSING_TENANT",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_NAME, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdentityTokenContainsInvalidTenant() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String invalidTenant = "invalidTenant";
		String responseOfIam = IamLoginTest.createTokenData(3, "nonce", "iamUrl", "clientId", OPERATOR_NAME, invalidTenant, null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();
			myTokenVerifier.setThrowExceptionDuringParsingAccessToken(false);
			myTokenVerifier.setThrowExceptionDuringParsingIdentityToken(false);

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_INVALID_TENANT",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_NAME, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenPayloadMissingNonce() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = IamLoginTest.createTokenData(3, null, "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_MISSING_NONCE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_NAME, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenPayloadNonceDoesNotMatch() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = IamLoginTest.createTokenData(3, "nonceDoesNotMatch", "iamUrl", "clientId", OPERATOR_NAME, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_INVALID_NONCE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, OPERATOR_NAME, OPERATOR_NAME, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenPayloadMissingOperator() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);
		String nonce = params.get(NONCE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave an 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM responds with incorrect "id_token".
		String responseOfIam = IamLoginTest.createTokenData(3, nonce, urlIAM, MY_CLIENT_ID, null, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_MISSING_OPERATOR",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamResponseIdTokenPayloadOperatorCertificateNotFound() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params.get(STATE);
		String nonce = params.get(NONCE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave a 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM gives an OperatorName, to which a certificate does NOT exist in SSMS-db.
		String responseOfIam = IamLoginTest.createTokenData(3, nonce, urlIAM, MY_CLIENT_ID, "OperatorNotInDb", tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em),  "IAM_INVALID_OPERATOR: OperatorNotInDb",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, "<not set>", "<not set>", null, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	@Test
	public void doFilter_IamLogin_success() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String nonce = params.get(NONCE);
		String state = params.get(STATE);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave a 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM gives an OperatorName, to which a certificate exists in SSMS-db.
		// This operator has a valid certificate, so the login succeeds.
		String operatorNameOfExistingCert = "SuperAdmin";
		String responseOfIam = IamLoginTest.createTokenData(3, nonce, urlIAM, MY_CLIENT_ID, operatorNameOfExistingCert, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("aCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			MyFilterChain chain = new MyFilterChain();
			int sizeBefore = getCountOfBlockedOperators();

			ssmsLoginFilter.doFilter(request, response, chain);
			// After a successful IAM-login SSMS redispatches to produce an answer. So the filter will not be called.
			assertFalse("method FilterChain.dofilter() must NOT be called", chain.doFilterWasCalled());
			// Then a NPE occurs, because the RequestDispatcher is null.
			// Therefore the following checks have to be commented out
			// assertEquals("wrong statusCode", 200, response.getStatus());
			// assertNull("redirectUrl must be null", response.getRedirectUrl());
			assertEquals("wrong PrincipalName", operatorNameOfExistingCert, userSession.getPrincipalName());
			assertEquals("wrong commonName", operatorNameOfExistingCert, userSession.getCommonName());
			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

			SsmsLoginFilterTestHelper.validateRequestToIam(httpHandler.getHeReceived(), iamSettings);
			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), operatorNameOfExistingCert,
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
					KernelModuleControl.ID, operatorNameOfExistingCert, operatorNameOfExistingCert, 1, MY_IP, true, expectedTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	private SsmsLoginFilter setupSsmsLoginFilter() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = SsmsLoginFilterTestHelper.setupSsmsLoginFilter(userSession, kernelSettings, emp, kernelConfigLogic,
				localConfigProvider, traceManager, masterTenant, tenantCtx, x509CertificateLogic, temporaryBlockedOperators, defaultTenant, iamConfigHolder);

		// init fails with an exception and the tenantCtx is switched to master, therefore we must switch the tenant again
		tenantCtx.switchTenant(subTenantUUID);

		return ssmsLoginFilter;
	}

	private int getCountOfBlockedOperators() {
		return temporaryBlockedOperators.getCountOfBlockedOperators();
	}

	private MyHttpServletRequest setupRequestWithActivationCode(String activationCode, String state) {
		// The subTenant is default, so we do not need to explicitly set the tenant
		return SsmsLoginFilterTestHelper.setupMyHttpServletRequestWithTenant(true, null, activationCode, state, MGT_PORT, MY_IP, URL_SSMS_GUI, null);
	}

	private Map<String, String> processLoginUntilSsmsRedirectsToIam(SsmsLoginFilter ssmsLoginFilter, String specialUrlIam) throws Exception {
		// The subTenant is default, so we do not need to explicitly set the tenant
		return SsmsLoginFilterTestHelper.processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, specialUrlIam, userSession, urlIAM,
				AUTHORIZATION_CODE_ENDPOINT, encodedUrlSsmsGui, MY_CLIENT_ID, PLUS_ENCODED_SCOPE, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId, iamDataManager, CONTEXT_PATH);
	}
}