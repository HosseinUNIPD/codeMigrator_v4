package com.kobil.ssms.kernel.presentation.rest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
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
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.realm.MyFilterChain;
import com.kobil.ssms.kernel.realm.MyHttpServletRequest;
import com.kobil.ssms.kernel.realm.MyHttpServletResponse;
import com.kobil.ssms.kernel.realm.MyHttpSession;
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
@RunWith(Arquillian.class)
public abstract class RestLoginMgtFilterAbsSyncAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, ITTestAuditingLogic.class, KernelCommunicationLogic.class,
				MembershipLogic.class, KernelSettingsProducer.class, LocalConfigProvider.class,
				CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
				LicenceService.class, ServerLogic.class, UpdateLoginDate.class, KernelAuditingLogic.class,
				KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class, KernelModuleControlMgt.class,
				SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, LocaleBean.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsTasksManager.class, SsmsMonitorManager.class, RequestsStatisticsManager.class,
				SsmsMonitorManager.class, KernelModuleMonitor.class, EventRequestLogic.class, IamDataManager.class,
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
	private UserSession userSession;

	@Inject
	KernelSettings kernelSettings;

	@Inject
	TraceManager traceManager;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	KernelTenantLogic kernelTenantLogic;

	@Inject
	private RequestsStatisticsManager requestsStatisticsManager;

	/*
	 * @Inject KernelTenantRoleHelper kernelTenantRoleHelper;
	 */
	private static boolean firstRun = true;

	private static final String WEB_NAME = "MyWebName";

	private static final int MGT_PORT = 12345;

	private static final String MASTER_TENANT_ADMIN = "SuperAdmin";
	private static final String MASTER_TENANT_NAME = "MASTER";

	private static final String SUB_TENANT_ADMIN = "SUB_TENANT_ADMIN";
	private static final String SUB_TENANT_NAME = "SUBTENANT1";

	private static final String ANY_OPERATOR_PWD = "123456";
	
	private static UUID SUB_TENANT_UUID;

	private static X509Certificate x509Cert_IsNotInDb = null;
	private static X509Certificate x509_SuperAdminCert = null;
	private static X509Certificate x509_SubTenantAdminCert = null;

	private static KernelX509CertificatePK masterSuperAdminKernelX509CertificatePK;
	private static KernelX509CertificatePK subTenantSuperAdminKernelX509CertificatePK;
	private static CertificateFactory cf;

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
			
			SettingsProducer.setMgtRunning(true);

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			cf = CertificateFactory.getInstance("X.509");
			x509Cert_IsNotInDb = (X509Certificate) cf
					.generateCertificate(new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.crt"));

			// create kernelX509_SuperAdminCert in db
			masterSuperAdminKernelX509CertificatePK = createKernelX509CertificateFromFile("ssms-superadmin.crt",
					"ssms-superadmin.p12").getId();

			SUB_TENANT_UUID = addTenant(SUB_TENANT_NAME, false);
			tenantCtx.switchTenant(SUB_TENANT_UUID);
			subTenantSuperAdminKernelX509CertificatePK = createKernelX509SubTenantCertificateFromFile(
					"ssms-subadmin1.crt", "ssms-subadmin1.p12", SUB_TENANT_ADMIN, ANY_OPERATOR_PWD).getId();
			tenantCtx.switchToMasterTenant();
		}
		tenantCtx.switchToMasterTenant();
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setEnableSSL_SessionVerification(true);
		resetUserSession();

	}

	private void resetUserSession() {
		// reset parameters in userSession
		userSession.setLoggedIn(false);
		userSession.setPrincipalName(null);
		userSession.setOperator(null);
		userSession.setCommonName(null);
		userSession.setSslId(null);
		userSession.setRole(null);
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	@Test
	public void init_NoKernelConfigInDb() throws Exception {
		KernelConfig kernelConfig = em.find(KernelConfig.class, 1);
		if (kernelConfig != null) {
			em.getTransaction().begin();
			em.remove(kernelConfig);
			em.getTransaction().commit();
		}

		RestLoginMgtFilter restLoginMgtFilter = setupRestLoginMgtFilter_forInitFailed();

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);

		restLoginMgtFilter.init(filterConfig);

		int expectedManagementPort = 8443;
		validateManagementPort(restLoginMgtFilter, expectedManagementPort);
	}

	@Test
	public void init_success() throws Exception {
		RestLoginMgtFilter restLoginMgtFilter = setupRestLoginMgtFilter_forInitSucess();

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);

		restLoginMgtFilter.init(filterConfig);

		validateManagementPort(restLoginMgtFilter, MGT_PORT);
	}

	@Test
	public void doFilter_WrongPort() throws Exception {

		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setLocalPort(123);
		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();

		RestLoginMgtFilter restLoginMgtFilter = setupRestLoginMgtFilter();
		restLoginMgtFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Wrong port: 123\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}


	private void validateRequestFailed(MyFilterChain chain, MyHttpServletResponse response, HttpSession httpSession,
			int expectedStatusCode, int expectedTimeout, String redirectUrl) {
		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", expectedStatusCode, response.getStatus());
		assertNull("PricipalName must not be set in UserSession", userSession.getPrincipalName());
		assertNull("commonName must not be set in UserSession", userSession.getCommonName());
		assertNull("KernelRole must not be set in UserSession", userSession.getRole());
		assertNull("sslId must not be set in UserSession", userSession.getSslId());
		assertEquals("wrong MaxInactiveInterval", expectedTimeout, httpSession.getMaxInactiveInterval());
		if (redirectUrl == null) {
			assertNull("redirectUrl not be set", response.getRedirectUrl());
		} else {
			assertEquals("wrong redirectUrl", redirectUrl, response.getRedirectUrl());
		}
	}

	private void validateRequestSucceeded(MyFilterChain chain, MyHttpServletResponse response, HttpSession httpSession,
			int expectedStatusCode, int expectedTimeout, String expectedPrincipalName, String expectedCommonName,
			String sslId) {
		assertTrue("method FilterChain.dofilter() was not called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", expectedStatusCode, response.getStatus());
		assertEquals("wrong PricipalName", expectedPrincipalName, userSession.getPrincipalName());
		assertEquals("wrong commonName", expectedCommonName, userSession.getCommonName());
		assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
		assertEquals("wrong sslId", sslId, userSession.getSslId());
		assertEquals("wrong MaxInactiveInterval", expectedTimeout, httpSession.getMaxInactiveInterval());
	}

	private RestLoginMgtFilter setupRestLoginMgtFilter() throws Exception {
		RestLoginMgtFilter restLoginMgtFilter = new RestLoginMgtFilter();
		restLoginMgtFilter.emp = emp;
		restLoginMgtFilter.localConfigProvider = localConfigProvider;
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "tenantCtx", tenantCtx, true);
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "masterTenant", masterTenant, true);
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "traceManager", traceManager, true);
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "requestsStatisticsManager", requestsStatisticsManager, true);
		restLoginMgtFilter.configLogic = kernelConfigLogic;
		addKernelConfigToDb(WEB_NAME, MGT_PORT);
		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);
		restLoginMgtFilter.init(filterConfig);
		return restLoginMgtFilter;
	}

	private MyHttpServletRequest setupMyHttpServletRequest(String tenantId) {
		return setupMyHttpServletRequest(false, tenantId);
	}

	private MyHttpServletRequest setupMyHttpServletRequest(boolean setGermanLocale, String tenantId) {
		MyHttpServletRequest request = new MyHttpServletRequest();
		String url = "https://localhost:8080";

		request.setRequestURL(url);
		request.setContextPath(url);
		request.setQueryString("");
		request.setLocalPort(MGT_PORT);

		request.setRequestedSessionId(null);

		if (setGermanLocale == true) {
			request.setLocale("de");
		}

		String tenant = tenantId == null ? MASTER_TENANT_NAME : tenantId;

		request.setServletPath(ServletUtils.REST_SUBDIRECTORY + ServletUtils.REST_ABS_SYNC_SUBDIRECTORY);
		request.setRequestURI(url + ServletUtils.REST_SUBDIRECTORY + ServletUtils.REST_ABS_SYNC_SUBDIRECTORY
				+ "/users/" + tenant + "/abcde");

		MyHttpSession myHttpSession = new MyHttpSession();
		request.setSession(myHttpSession);

		return request;
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(final String certFilename,
			final String p12Filename) throws Exception {
		x509_SuperAdminCert = (X509Certificate) cf
				.generateCertificate(new FileInputStream(TESTDATA_FOLDER + certFilename));
		PKCS12 p12 = new PKCS12(new FileInputStream(TESTDATA_FOLDER + p12Filename));

		return KernelTestHelper.createKernelX509Certificate(x509_SuperAdminCert, p12, em, MASTER_TENANT_ADMIN,
				ANY_OPERATOR_PWD, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);
	}

	private KernelX509Certificate createKernelX509SubTenantCertificateFromFile(final String certFilename,
			final String p12Filename, String operatorName, String operatorPasswrd) throws Exception {
		x509_SubTenantAdminCert = (X509Certificate) cf
				.generateCertificate(new FileInputStream(TESTDATA_FOLDER + certFilename));
		PKCS12 p12 = new PKCS12(new FileInputStream(TESTDATA_FOLDER + p12Filename));

		return KernelTestHelper.createKernelX509Certificate(x509_SubTenantAdminCert, p12, em, operatorName,
				operatorPasswrd, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);
	}

	private MyHttpServletResponse setupMyHttpServletResponse(boolean withOutputStream) {
		MyHttpServletResponse response = new MyHttpServletResponse();
		if (withOutputStream == true) {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			PrintWriter pw = new PrintWriter(baos, true);
			response.setPrintWriter(pw);
			response.setBaos(baos);
		}
		return response;
	}

	private void addKernelConfigToDb(String webName, int mgtWebAppPort) throws Exception {
		String value = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" + "<connection>"
				+ "   <ciphers>TLS_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA256, TLS_RSA_WITH_AES_128_CBC_SHA</ciphers>"
				+ "   <enableSessionCookiePath>false</enableSessionCookiePath>"
				+ "   <externalServicesPort>80</externalServicesPort>"
				+ "   <externalServicesSecurePort>443</externalServicesSecurePort>" + "   <mgtWebAppName>" + webName
				+ "</mgtWebAppName>" + "   <mgtWebAppPort>" + mgtWebAppPort + "</mgtWebAppPort>"
				+ "   <sessionCookiePath>/</sessionCookiePath>" + "   <svcWebAppName>ssms-services</svcWebAppName>"
				+ "   <svcWebAppPort>8445</svcWebAppPort>" + "   <tomcatAJPPort>8009</tomcatAJPPort>"
				+ "   <tomcatEnableAJP>true</tomcatEnableAJP>" + "   <uriEncoding>UTF-8</uriEncoding>"
				+ "</connection>";

		em.getTransaction().begin();
		kernelConfigLogic.addOrUpdateKernelConfig(em, "MyNodeId", "kernel", "kernel.config.connection", value, false);
		em.getTransaction().commit();
	}

	private RestLoginMgtFilter setupRestLoginMgtFilter_forInitSucess() throws Exception {
		RestLoginMgtFilter restLoginMgtFilter = new RestLoginMgtFilter();
		restLoginMgtFilter.emp = emp;
		restLoginMgtFilter.localConfigProvider = localConfigProvider;
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "tenantCtx", tenantCtx, true);
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "masterTenant", masterTenant, true);
		restLoginMgtFilter.configLogic = kernelConfigLogic;

		addKernelConfigToDb(WEB_NAME, MGT_PORT);

		return restLoginMgtFilter;
	}

	private RestLoginMgtFilter setupRestLoginMgtFilter_forInitFailed() throws Exception {
		RestLoginMgtFilter restLoginMgtFilter = new RestLoginMgtFilter();
		restLoginMgtFilter.emp = emp;
		restLoginMgtFilter.localConfigProvider = localConfigProvider;
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "tenantCtx", tenantCtx, true);
		ReflectionUtils.setPrivateField(restLoginMgtFilter, "masterTenant", masterTenant, true);
		restLoginMgtFilter.configLogic = kernelConfigLogic;

		return restLoginMgtFilter;
	}

	private void validateManagementPort(RestLoginMgtFilter restLoginMgtFilter, int expectedManagementPort)
			throws Exception {
		Integer ssmsMgtWebAppPort = ReflectionUtils.getPrivateField(restLoginMgtFilter, "ssmsMgtWebAppPort");
		assertEquals("wrong ssmsMgtWebAppPort", expectedManagementPort, ssmsMgtWebAppPort.intValue());
	}

	private UUID addTenant(String tenantLoginId, boolean isDefaultTenant) throws KernelTenantException {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();

		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(true);
		kernelTenant.setFullName(SUB_TENANT_NAME);
		kernelTenant.setContactEmail("testEmail@test.my");
		kernelTenant.setContactPhone("123456789");
		kernelTenant.setDefaultTenant(isDefaultTenant);

		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName(MASTER_TENANT_ADMIN);
		operator.setOrganization("organization");
		operator.setCountryCode("TR");
		operator.setPassPhrase("123456");
		operator.setConfirmPassPhrase("123456");
		operator.setCaKeyStorePassphrase("123456");

		UUID uuid = kernelTenantLogic.addTenant(kernelTenantOperator);
		kernelTenant.setId(uuid);
		return uuid;
	}


}
