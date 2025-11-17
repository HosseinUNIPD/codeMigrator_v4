package com.kobil.ssms.kernel.realm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.FileInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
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
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.utils.ReflectionUtils;

import iaik.pkcs.pkcs12.PKCS12;
import io.opencensus.contrib.http.servlet.OcHttpServletFilter;

/**
 * @author Joachim Frank
 *
 */
public abstract class SsmsLoginFilterSoapIamEnabledAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingBuffer.class,  KernelAuditingAssignment.class, KernelCommunicationLogic.class,
				MembershipLogic.class, KernelSettingsProducer.class, IamSettingsProducer.class, LocalConfigProvider.class,
				CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
				LicenceService.class, ServerLogic.class, UpdateLoginDate.class, KernelAuditingLogic.class,
				KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class, KernelModuleControlMgt.class,
				SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, LocaleBean.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, KernelCVCertificateLogic.class,
				IamSettingsProducer.class, IamLogin.class, MasterTenant.class, TenantSessionContext.class,
				KernelTenantLogic.class, ReadonlyEntityManager.class, DefaultTenant.class, TenantContextMock.class,
				SsmsTasksManager.class, SsmsMonitorManager.class, KernelModuleMonitor.class, RequestsStatisticsManager.class,
				EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	EntityManager em;

	@Inject
	EntityManagerProducer emp;

	@Inject
	KernelConfigLogic kernelConfigLogic;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	UserSession userSession;

	@Inject
	X509CertificateLogic x509CertificateLogic;

	@Inject
	KernelMgtAuditingLogic kernelMgtAuditingLogic;

	@Inject
	KernelSettings kernelSettings;

	@Inject
	private IamConfigHolder iamConfigHolder;

	@Inject
	IamSettings iamSettings;

	@Inject
	TraceManager traceManager;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	TemporaryBlockedOperators temporaryBlockedOperators;

	@Inject
	private DefaultTenant defaultTenant;

	private static final int DEFAULT_BLOCK_DURATION = ReflectionUtils.getPrivateStaticField(TemporaryBlockedOperators.class, "DEFAULT_BLOCK_DURATION");

	private static boolean firstRun = true;

	private static final boolean IS_SOAP_REQUEST = true;

	private static final String WEB_NAME = "MyWebName";

	private static final int MGT_PORT = 12345;

	private static final String MY_IP = SsmsLoginFilterTestHelper.MY_IP;

	private static final String SUPER_ADMIN = "SuperAdmin";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";

	private static final String ADMIN_COMMON_NAME = "SSMS Super Admin";
	private static final String ADMIN_DN = "CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE";

	private static final String MY_CLIENT_ID = SsmsLoginFilterTestHelper.MY_CLIENT_ID;
	private static final String CLIENT_SECRET = SsmsLoginFilterTestHelper.CLIENT_SECRET;
	private static final String SCOPE_WITH_BLANK = SsmsLoginFilterTestHelper.SCOPE_WITH_BLANK;
	private static final String AUTHORIZATION_CODE_ENDPOINT = SsmsLoginFilterTestHelper.AUTHORIZATION_CODE_ENDPOINT;
	private static final String TOKEN_ENDPOINT = SsmsLoginFilterTestHelper.TOKEN_ENDPOINT;
	private static final String MY_CONTEXT_PATH = SsmsLoginFilterTestHelper.MY_CONTEXT_PATH;

	private static final String NOT_SET = KernelTestHelper.NOT_SET;

	private static String nameOfLastUsedOperator;

	private static final String ISSUER_DN = "CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE";
	private static final String CERT_SN = "00000000201202151458261980356627";

	private static X509Certificate x509Cert_IsNotInDb = null;
	private static X509Certificate x509_SuperAdminCert = null;

	private static CertificateFactory cf;
	private static UUID expectedTenantUUID;
	private static int expectedTimeout;
	
	private final static String TESTDATA_FOLDER = "testdata/certificatemanagement/";

	/**Necessary, because we need a special behaviour for Oracle.
	 */
	public abstract DatabaseTypes getDataBaseType();

	protected static void setupBeforeDatabaseInitialization() throws Exception {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@BeforeClass
	public static void setupClass() {
		firstRun = true;
	}

	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			cf = CertificateFactory.getInstance("X.509");
			x509Cert_IsNotInDb = (X509Certificate) cf
					.generateCertificate(new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.crt"));
			x509_SuperAdminCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_SuperAdminCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			expectedTenantUUID = masterTenant.getKsTenantId();
		}
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setEnableSSL_SessionVerification(true);
		kernelSettings.setAuditFilter("");
		kernelMgtAuditingLogic.listenKernelSettings(kernelSettings);

		iamSettings.setEnableIAM(true);
		iamSettings.setUseNonce(true);
		iamSettings.setIamUrl("notNeeded");
		iamSettings.setAuthorizationCodeEndpoint(AUTHORIZATION_CODE_ENDPOINT);
		iamSettings.setTokenEndpoint(TOKEN_ENDPOINT);
		iamSettings.setClientId(MY_CLIENT_ID);
		iamSettings.setClientSecret(CLIENT_SECRET);
		iamSettings.setScope(SCOPE_WITH_BLANK);

		expectedTimeout = kernelSettings.getSoapSessionInactivityTimeout() * 60;

		resetUserSession();
		SsmsLoginFilterTestHelper.removeCertExtension(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilterTestHelper.addKernelConfigToDb(WEB_NAME, MGT_PORT, em, kernelConfigLogic);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setLocalPort(123);
		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 200, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Wrong port: 123</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_SessionExpired_NoLoginData() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;
		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 200, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>SOAP-session is expired</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());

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

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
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
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);
	}

	/**Because LoginData are available, the login must succeed.
	 * @throws Exception
	 */
	@Test
	public void doFilter_SessionExpired_UsernamePasswordAsBasicAuth() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		String operatorName = SUPER_ADMIN;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200,
				expectedTimeout, SUPER_ADMIN, SUPER_ADMIN, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), SUPER_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthAllowedButNotProvided() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setContextPath(MY_CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Tenant cannot be null or empty. Original failure: Authentication credentials are not populated (SOAP)",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, null, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthNotAllowed() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("wrong data", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>", response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "NO_ERROR",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setContextPath(MY_CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN); //no certExtension was written, because there is no cert in database to which we could write the extension!! The delivered cert is not known to SSMS.
		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));

		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "CERTIFICATE_ERROR: Error retrieving certificate for CN=SSMS Root,O=O,C=DE; serialNumber=200911251406119684447817",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);

		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());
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
		String sslId = "MySslId"; // this value must be set as userSession.sslId

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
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
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_VerificationWithUserSession() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableSSL_SessionVerification(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		String sslId = "mySslId";

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		// do a first login
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		long lastUsed1 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP);

		// SSL-verification is disabled -> we get authenticated via UserSession.loggedIn
		// TODO how can we prove this ?
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		long lastUsed2 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);
		assertEquals("lastUsed must not be changed", lastUsed2, lastUsed1);
	}

	@Test
	public void doFilter_SslVerification_success_ssl_session() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableSSL_SessionVerification(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		String sslSession = "ssl_session";
		String sslId = "mySslId";

		MyHttpServletRequest requestWithCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		requestWithCert.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		requestWithCert.setAttribute("javax.servlet.request." + sslSession, sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
		requestWithCert.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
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
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);

		// from now on the request.ssl_session will be used for authentication
		chain.resetFilterWasCalled();
		MyHttpServletRequest requestWithoutCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, (MyHttpSession)requestWithCert.getSession(), MGT_PORT, MY_IP);
		requestWithoutCert.setAttribute("javax.servlet.request." + sslSession, sslId);
		ssmsLoginFilter.doFilter(requestWithoutCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithoutCert.getSession(), 200,
				expectedTimeout, ADMIN_DN, ADMIN_COMMON_NAME, sslId);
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

		MyHttpServletRequest requestWithCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		requestWithCert.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		requestWithCert.setAttribute("javax.servlet.request." + sslSessionId, sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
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
		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP);

		// from now on the request.ssl_session_id will be used for authentication
		chain.resetFilterWasCalled();
		MyHttpServletRequest requestWithoutCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, (MyHttpSession)requestWithCert.getSession(), MGT_PORT, MY_IP);
		requestWithoutCert.setAttribute("javax.servlet.request." + sslSessionId, sslId);
		ssmsLoginFilter.doFilter(requestWithoutCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithoutCert.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		long lastUsed2 = SsmsLoginFilterTestHelper.validateCertExtension(0, true, em, ISSUER_DN, CERT_SN);
		assertEquals("lastUsed must not be changed", lastUsed2, lastUsed1);
	}

	@Test
	public void doFilter_BasicAuth_NoBase64() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setHeader("Authorization", "Basic  x");
		request.setContextPath(MY_CONTEXT_PATH);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), "Tenant cannot be null or empty. Original failure: Failed to decode BASIC auth credentials (SOAP)",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, null, NOT_SET, null, MY_IP);

		assertEquals("wrong data", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>", response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());
	}

	@Test
	public void doFilter_BasicAuth_OperatornameIsEmpty() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		request.setContextPath(MY_CONTEXT_PATH);
		String operatorName = "";
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Empty operator name (SOAP)",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, (getDataBaseType() == DatabaseTypes.ORACLE ? null : ""), NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_OperatorUnknown() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		String operatorName_Wrong = "XXXXXXX";
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName_Wrong + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName_Wrong + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN); // note: certExtension is only updated, when cert could be found in database
		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Operator not found (SOAP)",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, operatorName_Wrong, operatorName_Wrong, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_PasswordEmpty() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		String operatorName = SUPER_ADMIN;
		String password = "";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("wrong data", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>", response.getBaos().toString());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Empty operator password (SOAP)",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_WrongPassword() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		String operatorName = SUPER_ADMIN;
		String password = "wrongPassword";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());
		assertEquals("wrong data",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>",
				response.getBaos().toString());
		SsmsLoginFilterTestHelper.validateCertExtension(1, false, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Incorrect password (SOAP)",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_success() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		String operatorName = SUPER_ADMIN;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200,
				expectedTimeout, SUPER_ADMIN, SUPER_ADMIN, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("Count of audits must be increased", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), SUPER_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_FilterchainThrowsException() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP);
		String operatorName = SUPER_ADMIN;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		chain.setDoThrowException(true);
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 401, response.getStatus());
		assertEquals("wrong PrincipalName", SUPER_ADMIN, userSession.getPrincipalName());
		assertEquals("wrong commonName", SUPER_ADMIN, userSession.getCommonName());
		assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
		assertNull("sslId must not be set in UserSession", userSession.getSslId());
		assertNull("redirectUrl not be set", response.getRedirectUrl());
		assertEquals("wrong ContentType", "text/xml;charset=utf-8", response.getContentType());
		assertEquals("wrong data", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><S:Fault xmlns:ns4=\"http://www.w3.org/2003/05/soap-envelope\"><faultcode>S:Server</faultcode><faultstring>Authorization failed</faultstring></S:Fault></S:Body></S:Envelope>", response.getBaos().toString());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), SUPER_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_SOAP.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void init_NoKernelConfigInDb() throws Exception {
		KernelConfig kernelConfig = em.find(KernelConfig.class, 1);
		if (kernelConfig != null) {
			em.getTransaction().begin();
			em.remove(kernelConfig);
			em.getTransaction().commit();
		}

		SsmsLoginFilter ssmsLoginFilter = SsmsLoginFilterTestHelper.setupSsmsLoginFilter_forInitFailed(kernelSettings,
				emp, kernelConfigLogic, localConfigProvider, masterTenant, tenantCtx, iamConfigHolder);

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);

		ssmsLoginFilter.init(filterConfig);

		int expectedManagementPort = 8443;
		SsmsLoginFilterTestHelper.validateManagementPort(ssmsLoginFilter, expectedManagementPort);
	}

	@Test
	public void init_success() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = SsmsLoginFilterTestHelper.setupSsmsLoginFilter_forInitSucess(kernelSettings,
				emp, kernelConfigLogic, localConfigProvider, masterTenant, tenantCtx, iamConfigHolder);

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);

		ssmsLoginFilter.init(filterConfig);

		SsmsLoginFilterTestHelper.validateManagementPort(ssmsLoginFilter, MGT_PORT);
		SsmsLoginFilterTestHelper.validateWebName(ssmsLoginFilter, WEB_NAME);
	}

	private SsmsLoginFilter setupSsmsLoginFilter() throws Exception {
		return SsmsLoginFilterTestHelper.setupSsmsLoginFilter(userSession, kernelSettings, emp, kernelConfigLogic,
				localConfigProvider, traceManager, masterTenant, tenantCtx, x509CertificateLogic, temporaryBlockedOperators, defaultTenant, iamConfigHolder);
	}

	private int getCountOfBlockedOperators() {
		return temporaryBlockedOperators.getCountOfBlockedOperators();
	}
}
