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
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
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
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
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
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;
import com.kobil.utils.ReflectionUtils;

import iaik.pkcs.pkcs12.PKCS12;

/**
 * @author Joachim Frank
 *
 */
public abstract class SsmsLoginFilterNoSoapSubtenantAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelMgtAuditingLogic.class, KernelAuditingBuffer.class,  KernelAuditingAssignment.class,
				KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
				LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class,
				PathProvider.class, LicenceService.class, ServerLogic.class, UpdateLoginDate.class,
				KernelAuditingLogic.class, KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class,
				KernelModuleControlMgt.class, SsmsSyncServiceBuffer.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, LocaleBean.class,
				MyTraceManager.class, SpanInformationLogicKernel.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsTasksManager.class, SsmsMonitorManager.class, KernelModuleMonitor.class,
				RequestsStatisticsManager.class, EventRequestLogic.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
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

	private static final boolean IS_SOAP_REQUEST = false;

	private static final String WEB_NAME = "MyWebName";

	private static final int MGT_PORT = 8443;  // if 12345 then the SsmsLoginFilter failed at check "localPort != managementPort", because the managementPort was initiated after a LogicLayerException with masterTenant

	private static final String MY_IP = SsmsLoginFilterTestHelper.MY_IP;

	private static final String SUPER_ADMIN = "SuperAdmin";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";
	private static final String MASTER_TENANT_NAME = "MASTER";
	private static String tenantName;

	private static String inactiveTenantName;

	private static final String ADMIN_COMMON_NAME = "SubTenantAdmin";
	private static final String ADMIN_DN = "CN=SubTenantAdmin,UID=uEXuEMm4ok,O=test,C=DE";

	private static final String URL_KERNEL_READINESS = SsmsLoginFilterTestHelper.URL_KERNEL_READINESS;
	private static final String URL_KERNEL_LIVENESS = SsmsLoginFilterTestHelper.URL_KERNEL_LIVENESS;
	private static final String URL_REST = SsmsLoginFilterTestHelper.URL_REST;
	private static final String URL_FACES = SsmsLoginFilterTestHelper.URL_FACES;
	private static final String URL_LOGIN_JSP = SsmsLoginFilterTestHelper.URL_LOGIN_JSP;
	private static final String URL_TRINIDAD = SsmsLoginFilterTestHelper.URL_TRINIDAD;
	private static final String URL_STYLE = SsmsLoginFilterTestHelper.URL_STYLE;
	private static final String URL_PICTURES = SsmsLoginFilterTestHelper.URL_PICTURES;
	private static final String URL_NOAUTH = SsmsLoginFilterTestHelper.URL_NOAUTH;
	private static final String INDEX_JSP = SsmsLoginFilterTestHelper.INDEX_JSP;
//	private static final String MY_CONTEXT_PATH = SsmsLoginFilterTestHelper.MY_CONTEXT_PATH;
	private static final String CONTEXT_PATH = "/ssms-gui";

	private static final String NOT_SET = KernelTestHelper.NOT_SET;

	private static String nameOfLastUsedOperator;

	private static final String ISSUER_DN = "CN=SSMS TEST INSTALLATION,UID=OGcR0Q8mNN,O=KOBIL SYSTEMS,C=DE"; // of SubTenantCert
	private static final String CERT_SN = "00000000000000200417115447734091"; // of SubTenantCert;

	private static X509Certificate x509Cert_IsNotInDb = null;
	private static X509Certificate x509_SuperAdminCert = null;
	private static KernelX509CertificatePK subTenantSuperAdminCertPK;
	private static CertificateFactory cf;
	private static UUID expectedTenantUUID;
	private static UUID subTenantUUID;
	private static int expectedTimeout;
	
	private final static String TESTDATA_FOLDER = "testdata/certificatemanagement/";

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
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "test-ssms-root-ca.crt"));
			X509Certificate x509 = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.crt"));
			KernelTestHelper.createKernelX509Certificate(x509,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.p12")), em, SUPER_ADMIN,
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			KernelTenant subTenantInactive = KernelTenantTestHelper.createSubtenantInDb(em, TenantStatus.INACTIVE);
			inactiveTenantName = subTenantInactive.getTenantId();

			KernelTenant subTenant = KernelTenantTestHelper.createSubtenantInDb(em, TenantStatus.ACTIVE);
			subTenantUUID = subTenant.getId();
			tenantName = subTenant.getTenantId();
			tenantCtx.switchTenant(subTenantUUID);
			assertEquals("Was not switched to sub tenant", tenantName, tenantCtx.getTenantId());
			x509_SuperAdminCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.crt"));
			subTenantSuperAdminCertPK = KernelTestHelper
					.createKernelX509Certificate(x509_SuperAdminCert,
							new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.p12")), em, SUPER_ADMIN,
							SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true)
					.getId();

			expectedTenantUUID = subTenantUUID;

			SsmsLoginFilterTestHelper.addKernelConfigToDb(WEB_NAME, MGT_PORT, em, kernelConfigLogic);
		}
		tenantCtx.switchToMasterTenant();
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setEnableSSL_SessionVerification(true);
		kernelSettings.setAuditFilter("");
		kernelMgtAuditingLogic.listenKernelSettings(kernelSettings);
		expectedTimeout = kernelSettings.getClientInactivityTimeout() + 60;

		tenantCtx.switchTenant(subTenantUUID);
		resetUserSession();
		SsmsLoginFilterTestHelper.removeCertExtension(em, ISSUER_DN, CERT_SN);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		MyHttpServletResponse response = new MyHttpServletResponse();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		if (isAjaxRequest == true) {
			PrintWriter pw = new PrintWriter(baos, true);
			response.setPrintWriter(pw);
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

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
		SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);
	}

	/**LoginData are available, but the login fails, because Username+Pw (provided as paramater) is not supported here.
	 * @throws Exception
	 */
	@Test
	public void doFilter_SessionExpired_UsernamePasswordAsParameter() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;

		// We use a contextPath of length 2, because the requestUri is "ssms" and this must be longer than the contextPath.
		// Otherwise an ArrayOutOfBoundsException is thrown in ServletUtils.isAbsSyncRequest(HttpServletRequest).
		String shortContextPath = "cp";

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setContextPath(shortContextPath);
		request.setParameter("operatorName", SUPER_ADMIN +'@' + tenantName);
		request.setParameter("password", SUPER_ADMIN_PW);
		
		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, "cp/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Authentication credentials are not populated",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	/**LoginData are available, but the login fails, because Username+Pw (provided as BasicAuth) is not supported here.
	 * @throws Exception
	 */
	@Test
	public void doFilter_SessionExpired_UsernamePasswordAsBasicAuth() throws Exception {
		int[] auditsCountsBefore = KernelTestHelper.getAuditCountsForMaster(em);
		boolean isSessionControlRequired = true;
		boolean isSessionInvalid = true;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN +'@' + tenantName;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 0, "/null/noauth/expired.html");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		KernelTestHelper.noAuditsMustBeWrittenToMaster(auditsCountsBefore, em);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_BasicAuthAllowedButNotProvided() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Authentication credentials are not populated",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty_CredentialsNotAllowed() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);
		request.setParameter("operatorName", SUPER_ADMIN);
		request.setParameter("password", SUPER_ADMIN_PW);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/noauth/authError.html");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), NOT_SET,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN); //no certExtension was written, because there is no cert in database to which we could write the extension!! The delivered cert is not known to SSMS.

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Error retrieving certificate for CN=SSMS Root,O=O,C=DE; serialNumber=200911251406119684447817",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_success() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		String sslId = "MySslId"; // this value must be set as userSession.sslId

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
		SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUsernamePasswordLogin() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/noauth/authError.html");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Error retrieving certificate for CN=SSMS Root,O=O,C=DE; serialNumber=200911251406119684447817",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUserNamePasswordLogin_GermanLocale() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;
		boolean setGermanLocale = true;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, setGermanLocale, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/noauth/authError_de.html");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Error retrieving certificate for CN=SSMS Root,O=O,C=DE; serialNumber=200911251406119684447817",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb_DisabledUserNamePasswordLogin_Ajax() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		kernelSettings.setEnableOperatorCredentialAuthentication(false);

		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = true;
		boolean setGermanLocale = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, setGermanLocale, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 0, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong ContentType", "text/xml", response.getContentType());
		assertEquals("wrong data", "<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response><redirect url=\"/ssms-gui/noauth/authError.html\"></redirect></partial-response>", response.getBaos().toString());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Error retrieving certificate for CN=SSMS Root,O=O,C=DE; serialNumber=200911251406119684447817",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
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

		MyHttpServletRequest requestWithCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		requestWithCert.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		requestWithCert.setAttribute("javax.servlet.request." + sslSession, sslId);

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
		long lastUsed1 = SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);

		// from now on the request.ssl_session will be used for authentication
		chain.resetFilterWasCalled();
		MyHttpServletRequest requestWithoutCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, (MyHttpSession)requestWithCert.getSession(), MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		requestWithoutCert.setAttribute("javax.servlet.request." + sslSession, sslId);
		ssmsLoginFilter.doFilter(requestWithoutCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithoutCert.getSession(), 200,
				expectedTimeout, ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		long lastUsed2 = SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
		long lastUsed1 = SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), ADMIN_DN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, ADMIN_COMMON_NAME, ADMIN_COMMON_NAME, 1, MY_IP, true, expectedTenantUUID);

		// from now on the request.ssl_session_id will be used for authentication
		chain.resetFilterWasCalled();
		MyHttpServletRequest requestWithoutCert = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, (MyHttpSession)requestWithCert.getSession(), MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		requestWithoutCert.setAttribute("javax.servlet.request." + sslSessionId, sslId);
		ssmsLoginFilter.doFilter(requestWithoutCert, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, requestWithoutCert.getSession(), 200, expectedTimeout,
				ADMIN_DN, ADMIN_COMMON_NAME, sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong number of audits (2)", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		long lastUsed2 = SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setServletPath(INDEX_JSP); // no authentication is required for this path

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

	/**The URL https://frank-tp:8443/ssms-gui/rest/kernel/_readiness leads to servletPath=/rest and pathInfo=/kernel/_readiness.
	 * Authentication is required for this URL -> SSMS will redirect to login.jsp
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_readiness_NoPathInfo() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		// without this the URL is not excluded and SSMS redirects to MY_CONTEXT_PATH/faces/login/login.jsp
		// request.setPathInfo(URL_KERNEL_READINESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		
		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Authentication credentials are not populated",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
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
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
	 * Authentication is required for this URL -> SSMS will redirect to login.jsp
	 * @throws Exception
	 */
	@Test
	public void doFilter_excludeFromFilter_liveness_NoPathInfo() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST,
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setServletPath(URL_REST);
		// without this the URL is not excluded and SSMS redirects to MY_CONTEXT_PATH/faces/login/login.jsp
		// request.setPathInfo(URL_KERNEL_LIVENESS);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		
		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Authentication credentials are not populated",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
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
				isSessionControlRequired, isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setServletPath(URL_STYLE); // no authentication is required for this path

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
	public void doFilter_BasicAuth_NoBase64() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setHeader("Authorization", "Basic  x");

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Failed to decode BASIC auth credentials",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);

		assertEquals("wrong data", "", response.getBaos().toString());
		assertEquals("wrong ContentType", null, response.getContentType());
	}

	@Test
	public void doFilter_BasicAuth_NotProvided() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em),
				"Basic Authorization Error: Authentication credentials are not populated", KernelAuditingSubject.SSMSOPERATOR.getKey(),
				KernelAuditingAction.SSMSLOGIN_FAILED.getKey(), KernelModuleControl.ID, NOT_SET, NOT_SET, null,
				MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_OperatornameIsEmpty() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = "" + '@' + tenantName;
		String password = "Does Not Matter";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator("", password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);
		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Empty operator name",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_OperatorDoesNotExist() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName_Wrong = "Fake";
		String operatorName = operatorName_Wrong + '@' + tenantName;
		String password = "Does Not Matter";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(operatorName_Wrong, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN); // note: certExtension is only updated, when cert could be found in database

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Operator not found",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, operatorName_Wrong, operatorName_Wrong, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_PasswordEmpty() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + tenantName;
		String password = "";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Empty operator password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_WrongPassword() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + tenantName;
		String password = "wrongPassword";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		SsmsLoginFilterTestHelper.validateCertExtension(1, false, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Incorrect password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_WrongPassword_DoubledDuration() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + tenantName;
		String password = "wrongPassword";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		SsmsLoginFilterTestHelper.certExtensionMustNotExist(em, ISSUER_DN, CERT_SN);

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		SsmsLoginFilterTestHelper.validateCertExtension(1, false, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Incorrect password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);

		// wait until the blocking period is passed
		Thread.sleep(DEFAULT_BLOCK_DURATION * 1000);

		// Next blocking period should be 4 seconds (doubled)
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION * 2);
		SsmsLoginFilterTestHelper.validateCertExtension(2, false, em, ISSUER_DN, CERT_SN);
		assertEquals("wrong number of audits", auditsBefore + 2, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Incorrect password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);

		// Providing correct credentials within the blocking period must be denied by SSMS with http-401
		password = SUPER_ADMIN_PW;
		b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION * 2);
		SsmsLoginFilterTestHelper.validateCertExtension(2, false, em, ISSUER_DN, CERT_SN);
		assertEquals("wrong number of audits", auditsBefore + 2, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Incorrect password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);

		// wait until the blocking period is passed
		Thread.sleep(DEFAULT_BLOCK_DURATION * 2 * 1000);

		// Providing correct credentials should result in a successful login
		int sizeBefore = getCountOfBlockedOperators();
		ssmsLoginFilter.doFilter(request, response, chain);
		SsmsLoginFilterTestHelper.validateRequestSucceeded(chain, userSession, response, request.getSession(), 200,
				expectedTimeout, SUPER_ADMIN, SUPER_ADMIN, null);
		assertEquals("Count of blocked operators must be decreased by 1", sizeBefore - 1, getCountOfBlockedOperators());
		SsmsLoginFilterTestHelper.validateCertExtension(0, em, ISSUER_DN, CERT_SN);

		assertEquals("wrong number of audits", auditsBefore + 3, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), SUPER_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_success() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + tenantName;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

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
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, 1, MY_IP, true, expectedTenantUUID);
	}

	@Test
	public void doFilter_BasicAuth_OperatorsCertIsBlocked() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		KernelTestHelper.setBlockedValueForSuperAdminCertificate(em, true, subTenantSuperAdminCertPK);

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + tenantName;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "User certificate is blocked.",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, null, MY_IP, true, expectedTenantUUID);

		KernelTestHelper.setBlockedValueForSuperAdminCertificate(em, false, subTenantSuperAdminCertPK);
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
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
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

		// TODO for some unknown reason the tenantCtx is now MASTER
		assertEquals("wrong tenant after", MASTER_TENANT_NAME, tenantCtx.getTenantId());
		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Tenant initialization failed: Tenant with tenantId[UnknownTenant] not found.",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, masterTenant.getKsTenantId());
		tenantCtx.switchTenant(subTenantUUID);
	}

	/**The audit is written to MASTER in this scenario !
	 * @throws Exception
	 */
	@Test
	public void doFilter_BasicAuth_TenantIsInactive() throws Exception {
		tenantCtx.switchToMasterTenant();
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		tenantCtx.switchTenant(subTenantUUID);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + inactiveTenantName;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), inactiveTenantName).getAsString();

		MyHttpServletResponse response = SsmsLoginFilterTestHelper.setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 401, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		// TODO for some unknown reason the tenantCtx is now MASTER
		assertEquals("wrong tenant after", MASTER_TENANT_NAME, tenantCtx.getTenantId());
		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Tenant initialization failed: Tenant[" + inactiveTenantName + "] is Passive.",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, masterTenant.getKsTenantId());
		tenantCtx.switchTenant(subTenantUUID);
	}

	@Test
	public void doFilter_FilterchainThrowsException() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		String operatorName = SUPER_ADMIN + '@' + tenantName;
		String password = SUPER_ADMIN_PW;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, password.getBytes(StandardCharsets.UTF_8), tenantName).getAsString();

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
		assertEquals("wrong ContentType", null, response.getContentType());
		assertEquals("wrong data", "", response.getBaos().toString());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), SUPER_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, SUPER_ADMIN, SUPER_ADMIN, 1, MY_IP, true, expectedTenantUUID);
	}

	/**
	 * This test is more or less theoretically: we assume that user credentials
	 * are delivered in the format, which is required for a call to
	 * userSession.verifyGuiLogin (call is launched by GUI-login page).
	 * <br>Even with correct operatorName and password, the call must fail, because no
	 * validation of the delivered credentials will be done by
	 * userSession.verifyManagementLogin.
	 * Browser will be redirected to login page.
	 * 
	 * @throws Exception
	 */
	@Test
	public void doFilter_UsernamePassword_CorrectCredentialsAsParameters() throws Exception {
		int auditsBefore = KernelTestHelper.getAuditCount(em);
		boolean isSessionControlRequired = false;
		boolean isSessionInvalid = false;
		boolean isAjaxRequest = false;

		MyHttpServletRequest request = SsmsLoginFilterTestHelper.setupMyHttpServletRequest(IS_SOAP_REQUEST, isSessionControlRequired,
				isSessionInvalid, isAjaxRequest, false, null, MGT_PORT, MY_IP, tenantName, CONTEXT_PATH);
		request.setParameter("operatorName", SUPER_ADMIN);
		request.setParameter("password", SUPER_ADMIN_PW);
		nameOfLastUsedOperator = new LoginOperator(SUPER_ADMIN, SUPER_ADMIN_PW.getBytes(StandardCharsets.UTF_8), null).getAsString();

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupSsmsLoginFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		SsmsLoginFilterTestHelper.validateRequestFailed(chain, userSession, response, request.getSession(), 302, 5, CONTEXT_PATH + "/faces/login/login.jsp");
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong number of audits", auditsBefore + 1, KernelTestHelper.getAuditCount(em));
		KernelTestHelper.validateAuditWithTenant(KernelTestHelper.getLastAuditing(em), "Basic Authorization Error: Authentication credentials are not populated",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, NOT_SET, NOT_SET, null, MY_IP, true, expectedTenantUUID);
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
}