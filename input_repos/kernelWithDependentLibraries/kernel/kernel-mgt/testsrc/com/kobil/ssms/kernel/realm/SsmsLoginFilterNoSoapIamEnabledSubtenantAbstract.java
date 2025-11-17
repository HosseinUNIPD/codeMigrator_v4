package com.kobil.ssms.kernel.realm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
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
import org.junit.Ignore;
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
import com.kobil.ssms.kernel.logic.codec.Base64;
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
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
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
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantTestHelper;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.util.LoginOperator;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.HttpHandler_IAM;
import com.kobil.ssms.test.SimulatedHttpServer;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.ssms.utilities.UrlParamsNonceAndState;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;

import iaik.pkcs.pkcs12.PKCS12;

/**
 * @author Joachim Frank
 *
 */
@SuppressWarnings("restriction")
public abstract class SsmsLoginFilterNoSoapIamEnabledSubtenantAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingBuffer.class,
				KernelAuditingAssignment.class, KernelCommunicationLogic.class, MembershipLogic.class,
				KernelSettingsProducer.class, IamSettingsProducer.class, LocalConfigProvider.class,
				CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
				LicenceService.class, ServerLogic.class, UpdateLoginDate.class, KernelAuditingLogic.class,
				KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class, KernelModuleControlMgt.class,
				SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, LocaleBean.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, TenantContextMock.class,
				IamSettingsProducer.class, IamLogin.class, MasterTenant.class, KernelTenantLogic.class,
				DefaultTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				TenantSessionContext.class, SsmsTasksManager.class, SsmsMonitorManager.class, KernelModuleMonitor.class,
				RequestsStatisticsManager.class, EventRequestLogic.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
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
	private X509CertificateLogic x509CertificateLogic;

	@Inject
	private KernelMgtAuditingLogic kernelMgtAuditingLogic;

	@Inject
	private KernelSettings kernelSettings;

	@Inject
	private IamSettings iamSettings;

	@Inject
	private IamConfigHolder iamConfigHolder;

	@Inject
	private IamDataManager iamDataManager;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private MasterTenant masterTenant;

	@Inject
	private TemporaryBlockedOperators temporaryBlockedOperators;

	@Inject
	private DefaultTenant defaultTenant;

	@Inject
	private TraceManager traceManager;

	private static boolean firstRun = true;

	private static final boolean IS_SOAP_REQUEST = false;

	private static int expectedTimeout;

	private static final String WEB_NAME = "MyWebName";

	private static final String HTTPS_LOCALHOST_8080 = "https://localhost:8080";

	private static final int MGT_PORT = 8443; // if 12345 then the SsmsLoginFilter failed at check "localPort != managementPort", because the managementPort was initiated after a LogicLayerException with masterTenant

	private static final String MY_IP = SsmsLoginFilterTestHelper.MY_IP;

	private static final String SUPER_ADMIN = "SuperAdmin";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";

	private static final String ADMIN_COMMON_NAME = "SubTenantAdmin";
	private static final String ADMIN_DN = "CN=SubTenantAdmin,UID=uEXuEMm4ok,O=test,C=DE";

	private static final String STATE = SsmsLoginFilterTestHelper.STATE;
	private static final String NONCE = SsmsLoginFilterTestHelper.NONCE;

	private static final String ENCODED_EQUAL = SsmsLoginFilterTestHelper.ENCODED_EQUAL;
	private static final String ENCODED_QUEST = SsmsLoginFilterTestHelper.ENCODED_QUEST;
	private static final String ENCODED_SLASH = SsmsLoginFilterTestHelper.ENCODED_SLASH;
	private static final String ENCODED_COLON = SsmsLoginFilterTestHelper.ENCODED_COLON;

	private static final String MY_CLIENT_ID = SsmsLoginFilterTestHelper.MY_CLIENT_ID;
	private static final String CLIENT_SECRET = SsmsLoginFilterTestHelper.CLIENT_SECRET;
	private static final String SCOPE_WITH_BLANK = SsmsLoginFilterTestHelper.SCOPE_WITH_BLANK;
	private static final String PLUS_ENCODED_SCOPE = SsmsLoginFilterTestHelper.PLUS_ENCODED_SCOPE;
	private static final String URL_SSMS_GUI = SsmsLoginFilterTestHelper.URL_SSMS_GUI;
	private static final String CONTEXT_PATH = "/ssms-gui";
	private static String encodedUrlSsmsGui;

	private static final String URL_KERNEL_READINESS = SsmsLoginFilterTestHelper.URL_KERNEL_READINESS;
	private static final String URL_KERNEL_LIVENESS = SsmsLoginFilterTestHelper.URL_KERNEL_LIVENESS;
	private static final String URL_REST = SsmsLoginFilterTestHelper.URL_REST;
	private static final String AUTHORIZATION_CODE_ENDPOINT = SsmsLoginFilterTestHelper.AUTHORIZATION_CODE_ENDPOINT;
	private static final String TOKEN_ENDPOINT = SsmsLoginFilterTestHelper.TOKEN_ENDPOINT;
	private static String urlIAM;

	private static final String URL_FACES = SsmsLoginFilterTestHelper.URL_FACES;
	private static final String URL_LOGIN_JSP = SsmsLoginFilterTestHelper.URL_LOGIN_JSP;
	private static final String URL_TRINIDAD = SsmsLoginFilterTestHelper.URL_TRINIDAD;
	private static final String URL_STYLE = SsmsLoginFilterTestHelper.URL_STYLE;
	private static final String URL_PICTURES = SsmsLoginFilterTestHelper.URL_PICTURES;
	private static final String URL_NOAUTH = SsmsLoginFilterTestHelper.URL_NOAUTH;
	private static final String INDEX_JSP = SsmsLoginFilterTestHelper.INDEX_JSP;

	private static final String NOT_SET = KernelTestHelper.NOT_SET;

	private static String nameOfLastUsedOperator;

	private static final String ISSUER_DN = "CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE"; // of SubTenantCert
	private static final String CERT_SN = "00000000000000200417115447734091"; // of SubTenantCert;

	private static X509Certificate x509Cert_IsNotInDb = null;
	private static X509Certificate x509_subAdminCert = null;
	private static CertificateFactory cf;
	private static UUID expectedTenantUUID;
	private static UUID subTenantUUID;
	private static String subTenantLoginId;

	private final static String TESTDATA_FOLDER = "testdata/certificatemanagement/";

	private static HttpServer simulatedIamServer;
	private static final String CONTEXT_PATH_TOKEN_ENDPOINT = TOKEN_ENDPOINT;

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
			x509Cert_IsNotInDb = (X509Certificate) cf
					.generateCertificate(new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.crt"));
			X509Certificate x509 = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.crt"));
			KernelTestHelper.createKernelX509Certificate(x509,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			KernelTenant subTenant = KernelTenantTestHelper.createSubtenantInDb(em, TenantStatus.ACTIVE);
			subTenantUUID = subTenant.getId();
			subTenantLoginId = subTenant.getTenantId();
			tenantCtx.switchTenant(subTenantUUID);
			assertEquals("Was not switched to sub tenant", subTenantLoginId, tenantCtx.getTenantId());

			x509_subAdminCert = (X509Certificate) cf
				.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_subAdminCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			expectedTenantUUID = subTenantUUID;

			simulatedIamServer = SimulatedHttpServer.startHttpServer();
			urlIAM = "http://localhost:" + simulatedIamServer.getAddress().getPort();

			SsmsLoginFilterTestHelper.addKernelConfigToDb(WEB_NAME, MGT_PORT, em, kernelConfigLogic);

			encodedUrlSsmsGui = (URL_SSMS_GUI + "?" + "ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", "%3F").replace("=", "%3D");
		}
		tenantCtx.switchToMasterTenant();
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setEnableSSL_SessionVerification(true);
		kernelSettings.setAuditFilter("");
		kernelMgtAuditingLogic.listenKernelSettings(kernelSettings);

		iamSettings.setEnableIAM(true);
		iamSettings.setEnableOperatorLogin(false);
		iamSettings.setUseNonce(true);
		iamSettings.setIamUrl(urlIAM);
		iamSettings.setAuthorizationCodeEndpoint(AUTHORIZATION_CODE_ENDPOINT);
		iamSettings.setTokenEndpoint(TOKEN_ENDPOINT);
		iamSettings.setClientId(MY_CLIENT_ID);
		iamSettings.setClientSecret(CLIENT_SECRET);
		iamSettings.setScope(SCOPE_WITH_BLANK);
		iamConfigHolder.init(iamSettings);

		expectedTimeout = kernelSettings.getClientInactivityTimeout() + 60;

		tenantCtx.switchTenant(subTenantUUID);
		resetUserSession();
		SsmsLoginFilterTestHelper.removeCertExtension(em, ISSUER_DN, CERT_SN);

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
		temporaryBlockedOperators.unblockOperator(nameOfLastUsedOperator);
	}

	@Test
	public void doFilter_WrongPort() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setLocalPort(123);
		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong data", "", response.getBaos().toString());
		assertEquals("wrong ContentType", null, response.getContentType());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_SessionExpired_NoLoginData() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 0, "/null/noauth/expired.html");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong data", "", response.getBaos().toString());
		assertEquals("wrong ContentType", null, response.getContentType());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_SessionExpired_NoLoginData_Ajax() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = true;
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		MyHttpServletResponse response = new MyHttpServletResponse();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		if (isAjaxRequest) {
			response.setPrintWriter(new PrintWriter(baos, true));
		}
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 0, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response><redirect url=\"/null/noauth/expired.html\"></redirect></partial-response>", baos.toString());
		assertEquals("wrong ContentType", "text/xml", response.getContentType());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**Because LoginData are available, the login must succeed.
	 * @throws Exception
	 */
	@Test
	public void doFilter_SessionExpired_LoginClientAuth() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;
		String sslId = "MySslId";
		iamSettings.setEnableOperatorLogin(true); // this allows to firstly login with certificate
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_subAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);
	}

	/**LoginData are available, but the login fails, because Username+Pw (provided as parameter) is not supported here.
	 * Browser gets redirected to IAM.
	 * @throws Exception
	 */
	@Test
	public void doFilter_SessionExpired_UsernamePasswordAsParameter() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setParameter("operatorName", SUPER_ADMIN);
		request.setParameter("password", SUPER_ADMIN_PW);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**LoginData are available, but the login fails, because Username+Pw (provided as parameter) is not supported here.
	 * Browser gets redirected to IAM.
	 * @throws Exception
	 */
	@Test
	public void doFilter_SessionExpired_UsernamePasswordAsParameter_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setParameter("operatorName", SUPER_ADMIN);
		request.setParameter("password", SUPER_ADMIN_PW);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthAllowedButNotProvided() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthAllowedButNotProvided_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthNotAllowed() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthNotAllowed_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());

		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**IAM is not used, because authentication is done with certificate.
	 * @throws Exception
	 */
	@Test
	public void doFilter_ClientAuth_success() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		iamSettings.setEnableOperatorLogin(true);
		iamConfigHolder.init(iamSettings);
		String sslId = "MySslId"; // this value must be set as userSession.sslId

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_subAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUsernamePasswordLogin() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUsernamePasswordLogin_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUserNamePasswordLogin_GermanLocale() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		boolean setGermanLocale = true;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, setGermanLocale, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUserNamePasswordLogin_GermanLocale_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		boolean setGermanLocale = true;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, setGermanLocale, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**We will redirect the Ajax to IAM. Hope this works...
	 * @throws Exception
	 */
	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUserNamePasswordLogin_Ajax() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = true;
		boolean setGermanLocale = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, setGermanLocale, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**We will redirect the Ajax to IAM. Hope this works...
	 * @throws Exception
	 */
	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUserNamePasswordLogin_Ajax_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = true;
		boolean setGermanLocale = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, setGermanLocale, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_VerificationWithUserSession() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableSSL_SessionVerification(false);
		iamSettings.setEnableOperatorLogin(true);
		iamConfigHolder.init(iamSettings);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		String sslId = "mySslId";

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_subAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		// do a first login
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);

		// SSL-verification is disabled -> we get authenticated via UserSession.loggedIn
		// TODO how can we prove this ?
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
	}

	@Test
	public void doFilter_SslVerification_success_ssl_session() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		String sslSession = "ssl_session";
		String sslId = "mySslId";
		iamSettings.setEnableOperatorLogin(true); // this allows to firstly login with certificate
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest requestWithCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		requestWithCert.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		requestWithCert.setAttribute("javax.servlet.request." + sslSession, sslId);

		X509Certificate[] certChain = { x509_subAdminCert };
		requestWithCert.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		// do the login: authentication with certificate
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(requestWithCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithCert.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		long lastUsed1 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);

		// from now on the request.ssl_session will be used for authentication
		chain.resetFilterWasCalled();
		MyHttpServletRequest requestWithoutCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, (MyHttpSession)requestWithCert.getSession(), MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		requestWithoutCert.setAttribute("javax.servlet.request." + sslSession, sslId);
		ssmsLoginFilter.doFilter(requestWithoutCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithoutCert.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		long lastUsed2 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);
		assertEquals("lastUsed must not be changed", lastUsed2, lastUsed1);
	}

	@Test
	public void doFilter_SslVerification_success_ssl_session_id() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		String sslSessionId = "ssl_session_id";
		String sslId = "mySslId";
		iamSettings.setEnableOperatorLogin(true); // this allows to firstly login with certificate
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest requestWithCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		requestWithCert.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		requestWithCert.setAttribute("javax.servlet.request." + sslSessionId, sslId);

		X509Certificate[] certChain = { x509_subAdminCert };
		requestWithCert.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		// do the login: authentication with certificate
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(requestWithCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithCert.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		long lastUsed1 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);

		// from now on the request.ssl_session_id will be used for authentication
		chain.resetFilterWasCalled();
		MyHttpServletRequest requestWithoutCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, (MyHttpSession)requestWithCert.getSession(), MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		requestWithoutCert.setAttribute("javax.servlet.request." + sslSessionId, sslId);
		ssmsLoginFilter.doFilter(requestWithoutCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithoutCert.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		long lastUsed2 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);
		assertEquals("lastUsed must not be changed", lastUsed2, lastUsed1);
	}

	/**Call for pages, for which no authentication is required, succeed, even when no authentication data are delivered.
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_PICTURES); // no authentication is required for this path

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertTrue("method FilterChain.dofilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		request.setServletPath(URL_NOAUTH); // no authentication is required for this path
		ssmsLoginFilter.doFilter(request, response, chain);
		assertTrue("method FilterChain.dofilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		request.setServletPath(URL_STYLE); // no authentication is required for this path
		ssmsLoginFilter.doFilter(request, response, chain);
		assertTrue("method FilterChain.dofilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		request.setServletPath(URL_TRINIDAD); // no authentication is required for this path
		ssmsLoginFilter.doFilter(request, response, chain);
		assertTrue("method FilterChain.dofilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
	}

	@Test
	public void doFilter_excludeFromFilter_IndexJsp() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(INDEX_JSP); // no authentication is required for this path

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertTrue("method FilterChain.doFilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_readiness leads to servletPath=/rest and pathInfo=/kernel/_readiness.
	 * Authentication is required for this URL -> SSMS will redirect to IAM
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_readiness_NoPathInfo() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		// without this the URL is not excluded and SSMS redirects to IAM
		// request.setPathInfo(URL_KERNEL_READINESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_readiness leads to servletPath=/rest and pathInfo=/kernel/_readiness.
	 * Authentication is required for this URL -> SSMS will redirect to IAM
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_readiness_NoPathInfo_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		// without this the URL is not excluded and SSMS redirects to IAM
		// request.setPathInfo(URL_KERNEL_READINESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_readiness leads to servletPath=/rest and pathInfo=/kernel/_readiness.
	 * No authentication is required for this URL
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_readiness() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		request.setPathInfo(URL_KERNEL_READINESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertTrue("method FilterChain.doFilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_liveness leads to servletPath=/rest and pathInfo=/kernel/_liveness.
	 * Authentication is required for this URL -> SSMS will redirect to IAM
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_liveness_NoPathInfo() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		// without this the URL is not excluded and SSMS redirects to IAM
		// request.setPathInfo(URL_KERNEL_LIVENESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_liveness leads to servletPath=/rest and pathInfo=/kernel/_liveness.
	 * Authentication is required for this URL -> SSMS will redirect to IAM
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_liveness_NoPathInfo_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		// without this the URL is not excluded and SSMS redirects to IAM
		// request.setPathInfo(URL_KERNEL_LIVENESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_liveness leads to servletPath=/rest and pathInfo=/kernel/_liveness.
	 * No authentication is required for this URL
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_liveness() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		request.setPathInfo(URL_KERNEL_LIVENESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertTrue("method FilterChain.doFilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_excludeFromFilter_UrlFaces_UrlLogin() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_FACES); // no authentication is required for this path, when pathInfo startsWith URL_LOGIN or URL_PICTURES
		request.setPathInfo(URL_LOGIN_JSP);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertTrue("method FilterChain.doFilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_excludeFromFilter_UrlFaces_UrlPictures() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_FACES); // no authentication is required for this path, when pathInfo startsWith URL_LOGIN or URL_PICTURES
		request.setPathInfo(URL_PICTURES);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertTrue("method FilterChain.doFilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_excludeFromFilter_UrlStyle() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setServletPath(URL_STYLE); // no authentication is required for this path

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertTrue("method FilterChain.doFilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 200, response.getStatus());
		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_BasicAuth_NoBase64() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setHeader("Authorization", "Basic  x");

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my+Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_BasicAuth_NoBase64_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setHeader("Authorization", "Basic  x");

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		String expectedRedirectUrl = authorizationCodeEndpointAsCompleteUrl + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=my%20Scope" +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_IamLoginMustRedirectToIam() throws Exception {
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequestWithTenant(true, null, null, null, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId, CONTEXT_PATH);
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=https://localhost:8443/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId +
				"&client_id=" + MY_CLIENT_ID + "&scope=" + PLUS_ENCODED_SCOPE + urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
	}

	@Test
	public void doFilter_IamLoginMustRedirectToIam_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequestWithTenant(true, null, null, null, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId, CONTEXT_PATH);
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String expectedRedirectUrl = authorizationCodeEndpointAsCompleteUrl + "?response_type=code&response_mode=query&redirect_uri=https://localhost:8443/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId +
				"&client_id=" + MY_CLIENT_ID + "&scope=" + PLUS_ENCODED_SCOPE + urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
	}

	/**Note: nimbusds prohibits the query paramNames 'response' and 'state', when browser calls the SSMS without 'code' and 'error'
	 * @throws Exception
	 */
	@Test
	public void doFilter_RedirectByIamContainsNoCodeAndNoError() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params1 = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params1.get(STATE);
		String nonce1 = params1.get(NONCE);
		iamDataManager.removeFromNonceMap(state); // clearing the map makes the following process easier

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave neither a 'code' nor an 'error'.
		// Then browser must be redirected to IAM again with another nonce.
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequestWithTenant(true, null, null, null, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId, CONTEXT_PATH);
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=https://localhost:8443/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId +
				"&client_id=" + MY_CLIENT_ID + "&scope=" + PLUS_ENCODED_SCOPE + urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		String nonce2 = urlParamsNonceAndState.getNonceParam().replace("&nonce=", "");
		assertFalse("nonces must be different", nonce1.equals(nonce2));
	}

	/**Note: nimbusds prohibits the query paramNames 'response' and 'state', when browser calls the SSMS without 'code' and 'error'
	 * @throws Exception
	 */
	@Test
	public void doFilter_RedirectByIamContainsNoCodeAndNoError_AuthorizationCodeEndpointIsCompleteUrl() throws Exception {
		String authorizationCodeEndpointAsCompleteUrl = urlIAM + iamSettings.getAuthorizationCodeEndpoint();
		iamSettings.setAuthorizationCodeEndpoint(authorizationCodeEndpointAsCompleteUrl);
		iamConfigHolder.init(iamSettings);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		Map<String, String> params1 = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String state = params1.get(STATE);
		String nonce1 = params1.get(NONCE);
		iamDataManager.removeFromNonceMap(state); // clearing the map makes the following process easier

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave neither a 'code' nor an 'error'.
		// Then browser must be redirected to IAM again with another nonce.
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequestWithTenant(true, null, null, null, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId, CONTEXT_PATH);
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();

		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String expectedRedirectUrl = authorizationCodeEndpointAsCompleteUrl + "?response_type=code&response_mode=query&redirect_uri=https://localhost:8443/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId +
				"&client_id=" + MY_CLIENT_ID + "&scope=" + PLUS_ENCODED_SCOPE + urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		String nonce2 = urlParamsNonceAndState.getNonceParam().replace("&nonce=", "");
		assertFalse("nonces must be different", nonce1.equals(nonce2));
	}

	@Test
	public void doFilter_RedirectByIamContainsError() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM/browser gave an 'error'.
		// Then browser must receive a http-401.
		MyHttpServletRequest request = setupRequestWithError("anErrorCode");
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateResponseAndSsmsState(response, chain, userSession);
	}

	/**The audit is written to MASTER in this scenario !
	 * @throws Exception
	 */
	@Test
	public void doFilter_BasicAuth_TenantDoesNotExist() throws Exception {
		tenantCtx.switchToMasterTenant();
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		tenantCtx.switchTenant(subTenantUUID);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + "UnknownTenant";
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), "UnknownTenant").getAsString();

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		tenantCtx.switchToMasterTenant();
		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Tenant initialization failed: Tenant with tenantId[UnknownTenant] not found.",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, masterTenant.getKsTenantId());
		tenantCtx.switchTenant(subTenantUUID);
	}

	/**The IAM provided a JWT, but SSMS cannot validate it, because the required JwkSetUrl is malformed or empty.
	 * @throws Exception
	 */
	@Test
	public void doFilter_IamLogin_JwkSetUrlIsMalformed() throws Exception {
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();

		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String nonce = params.get(NONCE);
		String state = params.get(STATE);

		int sizeBefore = getCountOfBlockedOperators();

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave a 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM gives an OperatorName, to which a certificate exists in SSMS-db.
		// This operator has a valid certificate, so the login succeeds, but then MyFilterChain throws an exception.
		String operatorNameOfExistingCert = SUPER_ADMIN;
		String responseOfIam = IamLoginTest.createTokenData(3, nonce, urlIAM, MY_CLIENT_ID, operatorNameOfExistingCert, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		int auditsBefore = KernelTestHelper.getAuditCount(em);
		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("anActivationCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			ssmsLoginFilter.doFilter(request, response, chain);

			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
			assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
			assertEquals("wrong statusCode", 401, response.getStatus());
			assertNull("PrincipalName must not be set", userSession.getPrincipalName());
			assertNull("commonName must not be set", userSession.getCommonName());
			assertNull("KernelRole must not be set", userSession.getRole());
			assertNull("sslId must not be set in UserSession", userSession.getSslId());
			assertNull("redirectUrl must not be set", response.getRedirectUrl());
			assertNull("ContentType must not be set", response.getContentType());

			SsmsLoginFilterTestHelper.validateRequestToIam(httpHandler.getHeReceived(), iamSettings);
			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
			KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "IAM_ERROR",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
					KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, subTenantUUID);
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	/**Scenario of this test: The IAM provided a JWT and SSMS successfully validated it. Then calling doFilter on the FilterChain throws a exception.
	 * <br>But currently it is not possible to validate the token's signature. Therefore we skip this test.
	 * <br>Solution might be: Communicate with an IAM, which always runs.
	 * @throws Exception
	 */
	@Ignore
	@Test
	public void doFilter_FilterchainThrowsException() throws Exception {
		MyFilterChain chain = new MyFilterChain();
		chain.setDoThrowException(true);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();

		Map<String, String> params = processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, null);
		String nonce = params.get(NONCE);
		String state = params.get(STATE);

		int sizeBefore = getCountOfBlockedOperators();

		// The browser would now follow the redirection and communicate to IAM. IAM would then redirect the browser to SSMS.

		// We simulate, that IAM gave a 'code'.
		// Then SSMS must communicate to IAM. We simulate that IAM gives an OperatorName, to which a certificate exists in SSMS-db.
		// This operator has a valid certificate, so the login succeeds, but then MyFilterChain throws an exception.
		String operatorNameOfExistingCert = SUPER_ADMIN;
		String responseOfIam = IamLoginTest.createTokenData(3, nonce, urlIAM, MY_CLIENT_ID, operatorNameOfExistingCert, tenantCtx.getTenantId(), null, false, null);
		HttpHandler_IAM httpHandler = SsmsLoginFilterTestHelper.prepareHttpHandler_IAM(responseOfIam);
		HttpContext context_TokenEndpoint = simulatedIamServer.createContext(CONTEXT_PATH_TOKEN_ENDPOINT, httpHandler);

		int auditsBefore = KernelTestHelper.getAuditCount(em);
		try {
			MyHttpServletRequest request = setupRequestWithActivationCode("anActivationCode", state);
			MyHttpServletResponse response = new MyHttpServletResponse();
			ssmsLoginFilter.doFilter(request, response, chain);

			assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
			assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
			assertEquals("wrong statusCode", 401, response.getStatus());
			assertEquals("wrong PrincipalName", SUPER_ADMIN, userSession.getPrincipalName());
			assertEquals("wrong commonName", SUPER_ADMIN, userSession.getCommonName());
			assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
			assertNull("sslId must not be set in UserSession", userSession.getSslId());
			assertNull("redirectUrl must not be set", response.getRedirectUrl());
			assertEquals("wrong ContentType", null, response.getContentType());

			SsmsLoginFilterTestHelper.validateRequestToIam(httpHandler.getHeReceived(), iamSettings);
			assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		} finally {
			simulatedIamServer.removeContext(context_TokenEndpoint);
		}
	}

	/**
	 * This test is more or less theoretically: we assume that user credentials
	 * are delivered in the format, which is required for a call to
	 * userSession.verifyGuiLogin (call is launched by GUI-login page).
	 * <br>Even with correct operatorName and password, the call must fail, because no
	 * validation of the delivered credentials will be done by
	 * userSession.verifyManagementLogin.
	 * Browser will be redirected to ssms-gui/faces/helpdesk/index.jsp with parameters for the IAM <br>
	 * But anyway: with enabled IAM-authentication the browser should never end
	 * up in GUI-login screen (which is the only point from where the tested
	 * scenario can be launched)
	 * 
	 * @throws Exception
	 */
	@Test
	public void doFilter_UsernamePassword_CorrectCredentialsAsParameters() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, subTenantLoginId, CONTEXT_PATH);
		request.setParameter("operatorName", SUPER_ADMIN);
		request.setParameter("password", SUPER_ADMIN_PW);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, SUPER_ADMIN_PW.getBytes(StandardCharsets.UTF_8), null).getAsString();

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		String s = (HTTPS_LOCALHOST_8080 + "/ssms-gui/oidcRedirect?ks_tenantId=" + subTenantLoginId).replace(":", ENCODED_COLON).replace("/", ENCODED_SLASH).replace("?", ENCODED_QUEST).replace("=", ENCODED_EQUAL);
		UrlParamsNonceAndState urlParamsNonceAndState = new UrlParamsNonceAndState(iamDataManager);
		String expectedRedirectUrl = urlIAM + AUTHORIZATION_CODE_ENDPOINT + "?response_type=code&response_mode=query&redirect_uri=" + s + "&client_id=myClientId&scope=" + PLUS_ENCODED_SCOPE +
				urlParamsNonceAndState.getNonceParam() + urlParamsNonceAndState.getStateParam();
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 302, response.getStatus());
		String redirectUrl = response.getRedirectUrl();
		SsmsLoginFilterTestHelper.validateUrls(expectedRedirectUrl, redirectUrl);

		assertNull("PrincipalName must be null", userSession.getPrincipalName());
		assertNull("commonName must be null", userSession.getCommonName());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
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
		return SsmsLoginFilterTestHelper.setupMyHttpServletRequestWithTenant(true, null, activationCode, state, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId);
	}

	private MyHttpServletRequest setupRequestWithError(String errorCode) {
		return SsmsLoginFilterTestHelper.setupMyHttpServletRequest(true, errorCode, null, null, MGT_PORT, MY_IP, URL_SSMS_GUI);
	}

	private Map<String, String> processLoginUntilSsmsRedirectsToIam(SsmsLoginFilter ssmsLoginFilter, String specialUrlIam) throws Exception {
		return SsmsLoginFilterTestHelper.processLoginUntilSsmsRedirectsToIam(ssmsLoginFilter, specialUrlIam, userSession, urlIAM,
				AUTHORIZATION_CODE_ENDPOINT, encodedUrlSsmsGui, MY_CLIENT_ID, PLUS_ENCODED_SCOPE, MGT_PORT, MY_IP, URL_SSMS_GUI, subTenantLoginId, iamDataManager, CONTEXT_PATH);
	}
}