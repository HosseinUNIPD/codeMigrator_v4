package com.kobil.ssms.kernel.logic.rest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.servlet.http.HttpServletResponse;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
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
import com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic;
import com.kobil.ssms.kernel.logic.property.GroupPropertyLogic;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.MockFilterChain;
import com.kobil.ssms.kernel.presentation.b2b.MockHttpRequest;
import com.kobil.ssms.kernel.presentation.b2b.MockHttpResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.MyLogEntry;
import com.kobil.ssms.test.MyLogger;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;


@RunWith(Arquillian.class)
public abstract class RestLoginFilterAbstract {
	private static final String USER_NAME_REST = "userNameREST";
	private static final String PASSWORD_REST = "passwordREST";

	MyLogger myLogger = new MyLogger("mylogger");

	MyOcHttpServletFilter myOcHttpServletFilter = new MyOcHttpServletFilter();

	@Inject
	EntityManager em;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	MyRestSession myRestSession;
	
	@Inject
	TenantContext tenantCtx;
	
	@Inject
	TraceManager traceManager;
	
	@Inject
	RequestsStatisticsManager requestsStatisticsManager;

	private static MyHttpSession httpSession = new MyHttpSession();

	private static boolean firstTest = true;

	private static final String requestUri = "myRequestUri";
	private static final String remoteAddr = "remoteAddr";
	private static final String remoteHost = "remoteHost";

	private static final String RESTLOGIN_DEVICE_ID = "deviceId";
	private static final String RESTLOGIN_USER_LOGIN_ID = "userLoginId";

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelConfigLogic.class, KernelNodeLogic.class,
				EntityTransactionInterceptor.class, KernelSettingsProducer.class, UserSession.class, ServerLogic.class,
				CommunicationManager.class, KernelCommunicationLogic.class, MembershipLogic.class,
				KernelRemoteLogic.class, LicenceService.class, ModuleManager.class, PathProvider.class,
				LocalConfigProvider.class, TransactionMethodStackProducer.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, KernelSettings.class, UserPropertyLogic.class,
				KernelGroupLogic.class, GroupPropertyLogic.class, TransactionLogic.class, RolePermissionLogic.class,
				KernelRoleLogic.class, LicenceLogic.class, InformationManager.class, KernelAuditingLogic.class,
				UserRoleMgtLogic.class, UserManager.class, SsmsAudit.class, KernelJunitTestAuditingLogic.class,
				UpdateLoginDate.class, KernelSvcPropertyLogic.class, KernelUserGroupLogic.class,
				IamSettingsProducer.class, IamLogin.class, MyRestSession.class, KernelCVCertificateLogic.class,
				LocaleBean.class, TenantContextMock.class, DefaultTenant.class, EventRequestLogic.class,
				MasterTenant.class, KernelTenantLogic.class, ReadonlyEntityManager.class, SsmsMonitorManager.class,
				TenantSessionContext.class, TestTraceManager.class, RequestsStatisticsManager.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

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
	public void prepareDatabase() throws Exception {
		if (firstTest == true) {
			try {
				DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
			} catch (DatabaseDecryptionException e1) {
				throw new RuntimeException(("Couldn't get the database encryption key"));
			}

			firstTest = false;
			SettingsProducer.setSvcRunning(true);
			
			//TODO: WE NEED TO EXTEND THIS IT_TESTS ENABLIND REST JMX STATISTICS and VERIFYING JMX VALUES in SCENARIOS
			requestsStatisticsManager.setEnabledREST(false);
		}

		kernelSettings.setUsernameForRESTServices(USER_NAME_REST);
		kernelSettings.setPasswordForRESTServices(PASSWORD_REST);

		myRestSession.setIsAuthenticated(false);
	}
	
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void portNotAllowed() throws Exception {
		int notAllowedPort = 123;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, notAllowedPort, requestUri, remoteHost, httpSession, "servlerPath");
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		RestLoginFilter restLoginFilter = setupRestLoginFilter();

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastLogEntry(), "Rest not supported on this port: localPort=123 is not externalSecurePort (443) and not ssmsServicesPort (8445) and it is no AJP-request. remote host=remoteHost; SERVER_ADDR=<not set>; url=myRequestUri",
				MyLogEntry.WARN);
	}

	@Test
	public void pathIsNull() throws Exception {
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, null);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		RestLoginFilter restLoginFilter = setupRestLoginFilter();

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastLogEntry(), "path is not set for [Request from remoteAddr to port 443]", MyLogEntry.WARN);
	}

	@Test
	public void pathIsEmpty() throws Exception {
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, "");
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		RestLoginFilter restLoginFilter = setupRestLoginFilter();

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastLogEntry(), "path is not set for [Request from remoteAddr to port 443]", MyLogEntry.WARN);
	}

	@Test
	public void pathStartsNotWithSlash() throws Exception {
		String wrongServletPath = "moduleId";
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, wrongServletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		RestLoginFilter restLoginFilter = setupRestLoginFilter();

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_SERVICE_UNAVAILABLE, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastLogEntry(), "invalid REST URL: moduleId", MyLogEntry.INFO);
	}

	@Test
	public void pathWithoutMethodName() throws Exception {
		String wrongServletPath = "/moduleId";
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, wrongServletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		RestLoginFilter restLoginFilter = setupRestLoginFilter();

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_SERVICE_UNAVAILABLE, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastLogEntry(), "invalid REST URL: /moduleId", MyLogEntry.INFO);
	}

	@Test
	public void moduleControlIsNull() throws Exception {
		String servletPath = "/moduleId/methodName";
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleManager myModuleManager = new MyModuleManager(null);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_SERVICE_UNAVAILABLE, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastButOneLogEntry(), "Resolved module name 'moduleId' and method name 'methodName' for path '/moduleId/methodName'.", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Module 'moduleId' is not started, rejecting REST call on host 'remoteHost' with port '443'", MyLogEntry.WARN);
	}

	@Test
	public void moduleControlIsNotStarted() throws Exception {
		String moduleId = "moduleId";
		String servletPath = "/" + moduleId + "/methodName";
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, false, null);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_SERVICE_UNAVAILABLE, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("forwarded", false, filterChain.isRedirected());
		validateLogEntry(getLastButOneLogEntry(), "Resolved module name 'moduleId' and method name 'methodName' for path '/moduleId/methodName'.", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Module 'moduleId' is not started, rejecting REST call on host 'remoteHost' with port '443'", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_NoAuthenticationRequired() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, null);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("forwarded", true, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Method _methodName passed without authentication", MyLogEntry.DEBUG);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_NoHeader() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Required http header 'Authorization' is not delivered.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_HeaderTooShort() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "short");
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Data of http header 'Authorization' are too short.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_HeaderWrongType() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "NotBasic");
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Data of http header 'Authorization' are not valid: NotBas", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_CredsTooShort() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = "a:";
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Authentication credentials are too short.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_CredsWithoutColon() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = "abc";
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Authentication separator not found.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_UsernameForRESTIsNotConfigured() throws Exception {
		kernelSettings.setUsernameForRESTServices(null);
		
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = "username:password";
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Username and/or password for REST interface are not configured in SSMS--Administration--AdvancedSettings.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_PasswordForRESTIsNotConfigured() throws Exception {
		kernelSettings.setPasswordForRESTServices(null);
		
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = "username:password";
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Error occurred: Username and/or password for REST interface are not configured in SSMS--Administration--AdvancedSettings.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_UsernameDoesNotMatch() throws Exception {
		String wrongUserName = "wrongUserName";
		
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = wrongUserName + ":" + PASSWORD_REST;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "Username and/or password do not match. username=wrongUserName", MyLogEntry.INFO);
		validateLogEntry(getLastLogEntry(), "Error occurred: Invalid username/password.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_PasswordDoesNotMatch() throws Exception {
		String wrongPassword = "wrongPassword";

		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = USER_NAME_REST + ":" + wrongPassword;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "Username and/or password do not match. username=userNameREST", MyLogEntry.INFO);
		validateLogEntry(getLastLogEntry(), "Error occurred: Invalid username/password.", MyLogEntry.WARN);
	}

	@Test
	public void unauthorizedMethod_AuthenticationRequired_success() throws Exception {
		String moduleId = "moduleId";
		String methodNameForUnauthorized = "_methodName";
		String servletPath = "/" + moduleId + "/" + methodNameForUnauthorized;
		String credentials = USER_NAME_REST + ":" + PASSWORD_REST;
		String encodedAuthString = createEncodedAuthString(credentials);
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.addHeader("Authorization", "Basic " + encodedAuthString);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodNameForUnauthorized);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("forwarded", true, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "basicAuthMethods=[_methodName]", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Method _methodName passed with authentication", MyLogEntry.DEBUG);
	}

	@Test
	public void authorizedMethod_Authenticated_Hello() throws Exception {
		myRestSession.setIsAuthenticated(true);
		String moduleId = "moduleId";
		String methodName = "hello";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "SslId(2)=null", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "REST-API: method 'hello' is called.", MyLogEntry.INFO);
	}

	@Test
	public void authorizedMethod_Authenticated_Logout() throws Exception {
		myRestSession.setIsAuthenticated(true);
		String moduleId = "moduleId";
		String methodName = "logout";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		assertEquals("method restLogout was not called", true, myModuleControl.isRestLogoutWasCalled());
		assertNull("SslId must be null", myRestSession.getSslId());
		validateLogEntry(getLastButOneLogEntry(), "SslId(2)=null", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "restLogout called", MyLogEntry.DEBUG);
	}

	@Test
	public void authorizedMethod_Authenticated_OtherMethodName() throws Exception {
		myRestSession.setIsAuthenticated(true);
		String moduleId = "moduleId";
		String methodName = "otherMethod";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("forwarded", true, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "SslId(2)=null", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Method otherMethod passed because already authenticated", MyLogEntry.DEBUG);
	}

	@Test
	public void authorizedMethod_NotAuthenticated_OtherMethodName() throws Exception {
		String moduleId = "moduleId";
		String methodName = "otherMethod";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "SslId(2)=null", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "REST-API: Only login is allowed, but another method is called: /moduleId/otherMethod", MyLogEntry.INFO);
	}

	@Test
	public void login_NoAuthenticationModuleDefined() throws Exception {
		String moduleId = "moduleId";
		String methodName = "login";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "SslId(2)=null", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "ModuleControl for module " + moduleId + " has no authentication modules: port=443; remote host=remoteHost", MyLogEntry.INFO);
	}

	/**ModuleManager does not know the module, which shall be used for authentication.
	 * @throws Exception
	 */
	@Test
	public void login_AuthenticationModuleNotFound() throws Exception {
		String moduleId = "moduleId";
		String methodName = "login";
		String unknownAuthModuleId = "unknownAuthModuleId";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		myModuleControl.setRestAuthenticationModules(Arrays.asList(unknownAuthModuleId));
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "Authenticating module not found: unknownAuthModuleId", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Module moduleId: Authentication failed with authenticating modules [unknownAuthModuleId]", MyLogEntry.INFO);
	}

	/**Authenticating module denies the authentication.
	 * @throws Exception
	 */
	@Test
	public void login_AuthenticationModuleRejectsWithoutLoginResultMap() throws Exception {
		String moduleId = "moduleId";
		String methodName = "login";
		String authModuleId1 = "authModuleId1";
		String authModuleId2 = "authModuleId2";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		MyModuleControl myAuthModuleControl = new MyModuleControl(authModuleId2, true, null);
		myAuthModuleControl.setLoginResultMap(null);
		myModuleControl.setRestAuthenticationModules(Arrays.asList(authModuleId1, authModuleId2));
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl, myAuthModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "Authenticating module not found: authModuleId1", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Module moduleId: Authentication failed with authenticating modules [authModuleId1, authModuleId2]", MyLogEntry.INFO);
	}

	/**Authenticating module denies the authentication.
	 * @throws Exception
	 */
	@Test
	public void login_AuthenticationModuleRejectsWithLoginResultMap() throws Exception {
		String moduleId = "moduleId";
		String methodName = "login";
		String userLoginId = "userLoginId";
		int deviceId = 123;
		String authModuleId1 = "authModuleId1";
		String authModuleId2 = "authModuleId2";
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		int restLoggedInResponse = HttpServletResponse.SC_FORBIDDEN;
		myModuleControl.setRestLoggedInResponse(restLoggedInResponse);
		MyModuleControl myAuthModuleControl = new MyModuleControl(authModuleId2, true, null);
		Map<String, Object> loginResultMap = new HashMap<String, Object>(); // used AsmModuleControlSvc as an example
		loginResultMap.put(RESTLOGIN_DEVICE_ID, deviceId);
		loginResultMap.put(RESTLOGIN_USER_LOGIN_ID, userLoginId);
		myAuthModuleControl.setLoginResultMap(loginResultMap);
		myModuleControl.setRestAuthenticationModules(Arrays.asList(authModuleId1, authModuleId2));
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl, myAuthModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", restLoggedInResponse, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "Authenticating module not found: authModuleId1", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "REST login failed for module 'moduleId' with error '403'", MyLogEntry.WARN);
	}
	
	@Test
	public void login_success() throws Exception {
		String moduleId = "moduleId";
		String methodName = "login";
		String userLoginId = "userLoginId";
		int deviceId = 123;
		String authModuleId1 = "authModuleId1";
		String authModuleId2 = "authModuleId2"; // will get used
		int newSessionTimeout = 254;
		String servletPath = "/" + moduleId + "/" + methodName;
		MockHttpRequest request = new MockHttpRequest(remoteAddr, 443, requestUri, remoteHost, httpSession, servletPath);
		request.setParameter(Constants.RESTLOGIN_SESSION_TIMEOUT, String.valueOf(newSessionTimeout));
		MockHttpResponse response = new MockHttpResponse();
		MockFilterChain filterChain = new MockFilterChain();
		MyModuleControl myModuleControl = new MyModuleControl(moduleId, true, methodName);
		int restLoggedInResponse = 0;
		myModuleControl.setRestLoggedInResponse(restLoggedInResponse);
		MyModuleControl myAuthModuleControl = new MyModuleControl(authModuleId2, true, null);
		Map<String, Object> loginResultMap = new HashMap<String, Object>(); // used AsmModuleControlSvc as an example
		loginResultMap.put(RESTLOGIN_DEVICE_ID, deviceId);
		loginResultMap.put(RESTLOGIN_USER_LOGIN_ID, userLoginId);
		myAuthModuleControl.setLoginResultMap(loginResultMap);
		myModuleControl.setRestAuthenticationModules(Arrays.asList(authModuleId1, authModuleId2));
		MyModuleManager myModuleManager = new MyModuleManager(myModuleControl, myAuthModuleControl);
		RestLoginFilter restLoginFilter = setupRestLoginFilter(myModuleManager);

		restLoginFilter.doFilter(request, response, filterChain);
		assertEquals("wrong responseStatus", HttpServletResponse.SC_OK, response.getStatus());
		assertEquals("forwarded", false, myOcHttpServletFilter.isDoFilterWasCalled());
		validateLogEntry(getLastButOneLogEntry(), "Authenticating module not found: authModuleId1", MyLogEntry.DEBUG);
		validateLogEntry(getLastLogEntry(), "Authentication succeeded against module authModuleId2", MyLogEntry.DEBUG);
		assertEquals("wrong SslId", "httpSessionId", myRestSession.getSslId());
		assertEquals("wrong ModuleControlAuth", "authModuleId2", myRestSession.getModuleControlAuth().getModuleId());
		Map<String, Object> loginResultMap1 = myRestSession.getLoginResultMap();
		assertEquals("wrong deviceId", deviceId, ((Integer)loginResultMap1.get(RESTLOGIN_DEVICE_ID)).intValue());
		assertEquals("wrong userloginId", userLoginId, loginResultMap1.get(RESTLOGIN_USER_LOGIN_ID));
		assertEquals("wrong sessionId", "httpSessionId", loginResultMap1.get(Constants.RESTLOGIN_SESSION_ID));
		
		assertEquals("wrong ContentType", "application/json", response.getContentType());
		MyPrintWriter myPrintWriter = (MyPrintWriter) response.getWriter();
		assertEquals("wrong format string", "{ \"sessionTimeout\" : %d }", myPrintWriter.getFormat());
		assertEquals("wrong format string", newSessionTimeout, ((Integer)myPrintWriter.getO1()).intValue());
		assertEquals("wrong newSessionTimeout", newSessionTimeout, request.getSession().getMaxInactiveInterval());
	}

	private RestLoginFilter setupRestLoginFilter(MyModuleManager myModuleManager) throws Exception {
		RestLoginFilter restLoginFilter = new RestLoginFilter();
		UnitTestUtils.replaceLogger(restLoginFilter.getClass(), myLogger);
		myOcHttpServletFilter.reset();
		ReflectionUtils.setPrivateField(restLoginFilter, "ocHttpServletFilter", myOcHttpServletFilter);
		ReflectionUtils.setPrivateField(restLoginFilter, "externalSecurePort", 443);
		ReflectionUtils.setPrivateField(restLoginFilter, "ssmsServicesPort", 8445);
		ReflectionUtils.setPrivateField(restLoginFilter, "checkSecurePort", true);
		ReflectionUtils.setPrivateField(restLoginFilter, "kernelSettings", kernelSettings);
		ReflectionUtils.setPrivateField(restLoginFilter, "requestsStatisticsManager", requestsStatisticsManager);
		ReflectionUtils.setPrivateField(restLoginFilter, "tenantCtx", tenantCtx);
		ReflectionUtils.setPrivateField(restLoginFilter, "traceManager", traceManager);
		if (myModuleManager != null) {
			ReflectionUtils.setPrivateField(restLoginFilter, "moduleManager", myModuleManager);
		}
		return restLoginFilter;
	}

	private String createEncodedAuthString(String credentials) throws Exception {
		return Base64.encode(credentials.getBytes(StandardCharsets.UTF_8));
	}

	private RestLoginFilter setupRestLoginFilter() throws Exception {
		return setupRestLoginFilter(null);
	}

	private void validateLogEntry(MyLogEntry lastLogEntry, String message, String logLevel) {
		assertEquals("wrong log message", message, lastLogEntry.getMessage());
		assertEquals("wrong log level", logLevel, lastLogEntry.getLevel());
	}

	private MyLogEntry getLastLogEntry() {
		return myLogger.getLastLogEntry();
	}

	private MyLogEntry getLastButOneLogEntry() {
		return myLogger.getLastButOneLogEntry();
	}
}