package com.kobil.ssms.kernel.realm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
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
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.util.LoginOperator;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;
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
public abstract class SsmsLoginFilterAbsSyncAbstract {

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
				SsmsSyncServiceBuffer.class, SsmsSyncServiceProvider.class, CalculateConfigValue.class,
				SyncServicesMonitor.class, DbTextResources.class, KernelAuditingWSLogicWrapper.class,
				KernelUserGroupLogic.class, LocaleBean.class, TestTraceManager.class, SpanInformationLogicKernel.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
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
	KernelSettings kernelSettings;

	@Inject
	IamConfigHolder iamConfigHolder;

	@Inject
	TraceManager traceManager;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	KernelTenantLogic kernelTenantLogic;

	@Inject
	X509CertificateLogic x509CertificateLogic;

	@Inject
	TemporaryBlockedOperators temporaryBlockedOperators;

	@Inject
	private DefaultTenant defaultTenant;

	private static final int DEFAULT_BLOCK_DURATION = ReflectionUtils.getPrivateStaticField(TemporaryBlockedOperators.class, "DEFAULT_BLOCK_DURATION");

	private static boolean firstRun = true;

	private static final String WEB_NAME = "MyWebName";

	private static final int MGT_PORT = 12345;

	private static final String MASTER_TENANT_ADMIN = "SuperAdmin";
	private static final String MASTER_TENANT_NAME = "MASTER";

	private static final String OFFICER1 = "Officer1";

	private static final String SUB_TENANT_ADMIN = "SUB_TENANT_ADMIN";
	private static final String SUB_TENANT_NAME = "SUBTENANT1";

	private static final String ANY_OPERATOR_PWD = "123456";

	private static UUID uuidSubTenant;

	private static String nameOfLastUsedOperator;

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

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			cf = CertificateFactory.getInstance("X.509");
			x509Cert_IsNotInDb = (X509Certificate) cf
					.generateCertificate(new FileInputStream("testdata/certificatemanagement/test-ssms-root-ca.crt"));

			// create kernelX509_SuperAdminCert in db
			masterSuperAdminKernelX509CertificatePK = createKernelX509CertificateFromFile("ssms-superadmin.crt",
					"ssms-superadmin.p12").getId();

			// create another operator cert in db
			X509Certificate x509_OfficerCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream("testdata/certificatemanagement/dsm-KeyRecoveryOfficer1.crt"));
			KernelTestHelper.createKernelX509Certificate(x509_OfficerCert,
					new PKCS12(new FileInputStream("testdata/certificatemanagement/dsm-KeyRecoveryOfficer1.p12")), em, OFFICER1,
					"Officer1_pw", CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			uuidSubTenant = addTenant(SUB_TENANT_NAME, false);
			tenantCtx.switchTenant(uuidSubTenant);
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
		temporaryBlockedOperators.unblockOperator(nameOfLastUsedOperator);
	}

	@Test
	public void init_NoKernelConfigInDb() throws Exception {
		KernelConfig kernelConfig = em.find(KernelConfig.class, 1);
		if (kernelConfig != null) {
			em.getTransaction().begin();
			em.remove(kernelConfig);
			em.getTransaction().commit();
		}

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter_forInitFailed();

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);

		ssmsLoginFilter.init(filterConfig);

		int expectedManagementPort = 8443;
		validateManagementPort(ssmsLoginFilter, expectedManagementPort);
	}

	@Test
	public void init_success() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter_forInitSucess();

		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);

		ssmsLoginFilter.init(filterConfig);

		validateManagementPort(ssmsLoginFilter, MGT_PORT);
	}

	@Test
	public void doFilter_WrongPort() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setLocalPort(123);
		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Wrong port: 123\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_ClientAuth_CertChainIsEmpty() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = {};
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_ClientAuth_CertNotFoundInDb() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_ClientAuth_success() throws Exception {
		String sslId = "MySslId";

		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60,
				"CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE", "SSMS Super Admin", sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em),
				"CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, "SSMS Super Admin", "SSMS Super Admin", 1, null);
	}

	@Test
	public void doFilter_ClientAuth_multithreading_success() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();

		// don't remove this
		makeCertAccessCallByMaster(ssmsLoginFilter);
		resetUserSession();
		makeCertAccessCallBySubTenant(ssmsLoginFilter);
		resetUserSession();
		// don't remove this

		int threads = 100;
		List<Callable<Boolean>> httpRequests = new ArrayList<>(threads);
		for (int i = 0; i < threads / 2; i++) {
			Callable<Boolean> httpRequestMaster = new Callable<Boolean>() {
				@Override
				public Boolean call() throws Exception {

					WeldRequestContext requestContext = null;
					WeldSessionContext sessionContext = null;

					try {

						requestContext = WeldContextUtils.activateRequestContext();
						sessionContext = WeldContextUtils.activateSessionContext();

						return makeCertAccessCallByMaster(ssmsLoginFilter);

					} finally {
						try {
							WeldContextUtils.deactivateRequestContext(requestContext);
						} finally {
							WeldContextUtils.deactivateSessionContext(sessionContext);
						}
					}
				}
			};

			Callable<Boolean> httpRequestSubTenant = new Callable<Boolean>() {
				@Override
				public Boolean call() throws Exception {

					WeldRequestContext requestContext = null;
					WeldSessionContext sessionContext = null;

					try {

						requestContext = WeldContextUtils.activateRequestContext();
						sessionContext = WeldContextUtils.activateSessionContext();

						return makeCertAccessCallBySubTenant(ssmsLoginFilter);

					} finally {
						try {
							WeldContextUtils.deactivateRequestContext(requestContext);
						} finally {
							WeldContextUtils.deactivateSessionContext(sessionContext);
						}
					}
				}
			};
			httpRequests.add(httpRequestMaster);
			httpRequests.add(httpRequestSubTenant);
		}

		ExecutorService executor = Executors.newFixedThreadPool(threads);
		List<Future<Boolean>> results = executor.invokeAll(httpRequests);
		executor.shutdown();
		assertTrue("All login filter calls should be successful", results.stream().allMatch(future -> {
			try {
				return future.get();
			} catch (InterruptedException | ExecutionException e) {
				return false;
			}
		}));

		tenantCtx.switchToMasterTenant();
		List<KernelAuditing> masterAuditings = AuditingTestUtils.getLastAudits(em, threads).stream()
				.filter(audit -> audit.getAuditAction() != KernelAuditingAction.SSMSLOGOUT.getKey())
				.collect(Collectors.toList());
		masterAuditings.forEach(audit -> {
			KernelTestHelper.validateAudit(audit, "CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
					KernelModuleControl.ID, "SSMS Super Admin", "SSMS Super Admin", 1, null, false);
		});

		tenantCtx.switchTenant(uuidSubTenant);
		List<KernelAuditing> subTenantAuditings = AuditingTestUtils.getLastAudits(em, threads).stream()
				.filter(audit -> audit.getAuditAction() != KernelAuditingAction.SSMSLOGOUT.getKey())
				.collect(Collectors.toList());
		subTenantAuditings.forEach(audit -> {
			KernelTestHelper.validateAudit(audit, "CN=SubTenantAdmin,UID=uEXuEMm4ok,O=test,C=DE",
					KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
					KernelModuleControl.ID, "SubTenantAdmin", "SubTenantAdmin", 1, null, false);
		});

	}

	@Test
	public void doFilter_BasicAuth_NoBase64() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setHeader("Authorization", "Basic  x");

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());

	}

	@Test
	public void doFilter_BasicAuth_WrongCredentials() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = OFFICER1 + '@' + MASTER_TENANT_NAME;
		String password = "wrong";
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(OFFICER1, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), "Incorrect password",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, OFFICER1, OFFICER1, null, null);
	}

	@Test
	public void doFilter_BasicAuth_OperatorDoesNotExist() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName_Wrong = "Fake";
		String password = "Does Not Matter";
		String b64Creds = Base64.encode((operatorName_Wrong + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = operatorName_Wrong + "@" + defaultTenant.get().getTenantId();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), "Operator not found",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, operatorName_Wrong, operatorName_Wrong, null, null);
	}

	@Test
	public void doFilter_BasicAuth_success() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60, MASTER_TENANT_ADMIN, MASTER_TENANT_ADMIN, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), "SuperAdmin",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, "SuperAdmin", "SuperAdmin", 1, null);
	}

	@Test
	public void doFilter_Master_BasicAuth_TenantsMismatch() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(MASTER_TENANT_NAME);
		String operatorName = MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		request.setRequestURI(request.getRequestURI().replace(MASTER_TENANT_NAME, SUB_TENANT_NAME));

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data",
				"{\"code\":\"TENANTS_MISMATCH\",\"detail\":\"TenantId in URL does not match authorized tenantId. Your tenantId in URL is " + SUB_TENANT_NAME + "\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_Master_BasicAuth_TenantsMismatchUnexisting() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(MASTER_TENANT_NAME);
		String operatorName = MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		request.setRequestURI(request.getRequestURI().replace(MASTER_TENANT_NAME, "SuchTenantDoesNotExist"));

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data",
				"{\"code\":\"TENANTS_MISMATCH\",\"detail\":\"TenantId in URL does not match authorized tenantId. Your tenantId in URL is SuchTenantDoesNotExist\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_BasicAuth_multithreading_success() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();

		// don't remove this
		makeBasicAuthAccessCallByMaster(ssmsLoginFilter);
		resetUserSession();
		makeBasicAuthAccessCallBySubTenant(ssmsLoginFilter);
		resetUserSession();
		// don't remove this

		int threads = 100;
		List<Callable<Boolean>> httpRequests = new ArrayList<>(threads);
		for (int i = 0; i < threads / 2; i++) {
			Callable<Boolean> httpRequestMaster = new Callable<Boolean>() {
				@Override
				public Boolean call() throws Exception {

					WeldRequestContext requestContext = null;
					WeldSessionContext sessionContext = null;

					try {

						requestContext = WeldContextUtils.activateRequestContext();
						sessionContext = WeldContextUtils.activateSessionContext();

						return makeBasicAuthAccessCallByMaster(ssmsLoginFilter);

					} finally {
						try {
							WeldContextUtils.deactivateRequestContext(requestContext);
						} finally {
							WeldContextUtils.deactivateSessionContext(sessionContext);
						}
					}

				}
			};

			Callable<Boolean> httpRequestTenant = new Callable<Boolean>() {
				@Override
				public Boolean call() throws Exception {

					WeldRequestContext requestContext = null;
					WeldSessionContext sessionContext = null;

					try {

						requestContext = WeldContextUtils.activateRequestContext();
						sessionContext = WeldContextUtils.activateSessionContext();

						return makeBasicAuthAccessCallBySubTenant(ssmsLoginFilter);

					} finally {
						try {
							WeldContextUtils.deactivateRequestContext(requestContext);
						} finally {
							WeldContextUtils.deactivateSessionContext(sessionContext);
						}
					}

				}
			};

			httpRequests.add(httpRequestMaster);
			httpRequests.add(httpRequestTenant);
		}

		ExecutorService executor = Executors.newFixedThreadPool(threads);
		List<Future<Boolean>> results = executor.invokeAll(httpRequests);
		executor.shutdown();
		assertTrue("All login filter calls should be successful", results.stream().allMatch(future -> {
			try {
				return future.get();
			} catch (InterruptedException | ExecutionException e) {
				return false;
			}
		}));

		tenantCtx.switchToMasterTenant();
		List<KernelAuditing> masterAuditings = AuditingTestUtils.getLastAudits(em, threads).stream()
				.filter(audit -> audit.getAuditAction() != KernelAuditingAction.SSMSLOGOUT.getKey())
				.collect(Collectors.toList());
		masterAuditings.forEach(audit -> {
			KernelTestHelper.validateAudit(audit, "SuperAdmin", KernelAuditingSubject.SSMSOPERATOR.getKey(),
					KernelAuditingAction.SSMSLOGIN.getKey(), KernelModuleControl.ID, "SuperAdmin", "SuperAdmin", 1,
					null, false);
		});

		tenantCtx.switchTenant(uuidSubTenant);
		List<KernelAuditing> subTenantAuditings = AuditingTestUtils.getLastAudits(em, threads).stream()
				.filter(audit -> audit.getAuditAction() != KernelAuditingAction.SSMSLOGOUT.getKey())
				.collect(Collectors.toList());
		subTenantAuditings.forEach(audit -> {
			KernelTestHelper.validateAudit(audit, SUB_TENANT_ADMIN, KernelAuditingSubject.SSMSOPERATOR.getKey(),
					KernelAuditingAction.SSMSLOGIN.getKey(), KernelModuleControl.ID, SUB_TENANT_ADMIN, SUB_TENANT_ADMIN,
					1, null, false);
		});
	}

	@Test
	public void doFilter_BasicAuth_emptyPassword() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = OFFICER1 + '@' + MASTER_TENANT_NAME;
		String password = StringUtils.EMPTY;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(OFFICER1, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em),
				"Basic Authorization Error: Empty operator password", KernelAuditingSubject.SSMSOPERATOR.getKey(),
				KernelAuditingAction.SSMSLOGIN_FAILED.getKey(), KernelModuleControl.ID, OFFICER1,
				OFFICER1, null, null);
	}

	@Test
	public void doFilter_FilterchainThrowsException() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		chain.setDoThrowException(true);
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		assertFalse("method FilterChain.dofilter() must not be called", chain.doFilterWasCalled());
		assertEquals("wrong statusCode", 403, response.getStatus());
		assertEquals("wrong PricipalName", "SuperAdmin", userSession.getPrincipalName());
		assertEquals("wrong commonName", "SuperAdmin", userSession.getCommonName());
		assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
		assertNull("sslId must not be set in UserSession", userSession.getSslId());
		assertNull("redirectUrl not be set", response.getRedirectUrl());
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_SslVerification_success() throws Exception {
		String sslId = "mySslId";

		tenantCtx.switchToMasterTenant();

		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SuperAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		// do a first login
		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60,
				"CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE", "SSMS Super Admin", sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		// from now on the SSL will be used for authentication
		ssmsLoginFilter.doFilter(request, response, chain);
		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60,
				"CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE", "SSMS Super Admin", sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em),
				"CN=SSMS Super Admin,UID=XMeeZ1PBe5,O=Internal testing,C=DE",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, "SSMS Super Admin", "SSMS Super Admin", 1, null);
	}

	@Test
	public void doFilter_BasicAuth_emptyOperator() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = StringUtils.EMPTY + '@' + MASTER_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em),
				"Basic Authorization Error: Empty operator name", KernelAuditingSubject.SSMSOPERATOR.getKey(),
				KernelAuditingAction.SSMSLOGIN_FAILED.getKey(), KernelModuleControl.ID, "",
				ITTestAuditingLogic.OPERATORNAME_NOT_SET, null, null);
	}

	@Test
	public void doFilter_BasicAuth_OperatorsCertIsBlocked() throws Exception {
		setBlockedValueForSuperAdminCertificate(true, masterSuperAdminKernelX509CertificatePK);

		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		SsmsLoginFilterTestHelper.validateBlockData(temporaryBlockedOperators.getBlockDataForOperator(nameOfLastUsedOperator), nameOfLastUsedOperator, DEFAULT_BLOCK_DURATION);

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), "User certificate is blocked.",
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN_FAILED.getKey(),
				KernelModuleControl.ID, MASTER_TENANT_ADMIN, MASTER_TENANT_ADMIN, null, null);

		setBlockedValueForSuperAdminCertificate(false, masterSuperAdminKernelX509CertificatePK);
	}

	@Test
	public void doFilter_BasicAuth_TenantDoesNotExist() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME + "typo";
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), MASTER_TENANT_NAME + "typo").getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
	}

	@Test
	public void doFilter_ClientAuth_SubTenant_CertNotFoundInDb() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");

		X509Certificate[] emptyCertChain = { x509Cert_IsNotInDb };
		request.setAttribute("javax.servlet.request.X509Certificate", emptyCertChain);

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();

		tenantCtx.switchTenant(uuidSubTenant);

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("wrong data", "{\"code\":\"GENERAL_ERROR\",\"detail\":\"Authorization failed\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());

	}

	@Test
	public void doFilter_SubTenant_BasicAuth_Success() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(SUB_TENANT_NAME);
		String operatorName = SUB_TENANT_ADMIN + '@' + SUB_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUB_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), SUB_TENANT_NAME).getAsString();

		MyHttpServletResponse response = new MyHttpServletResponse();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		PrintWriter pw = new PrintWriter(baos, true);
		response.setPrintWriter(pw);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60, SUB_TENANT_ADMIN, SUB_TENANT_ADMIN, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), SUB_TENANT_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, SUB_TENANT_ADMIN, SUB_TENANT_ADMIN, 1, null);
	}

	@Test
	public void doFilter_SubTenant_BasicAuth_TenantIsSuspended() throws Exception {
		setSuspended(uuidSubTenant, true);

		MyHttpServletRequest request = setupMyHttpServletRequest(SUB_TENANT_NAME);
		String operatorName = SUB_TENANT_ADMIN + '@' + SUB_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUB_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), SUB_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "{\"code\":\"PASSIVE_TENANT\",\"detail\":\"Tenant not available.\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());

		setSuspended(uuidSubTenant, false);
	}

	@Test
	public void doFilter_SubTenant_BasicAuth_TenantsMismatch() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(SUB_TENANT_NAME);
		String operatorName = SUB_TENANT_ADMIN + '@' + SUB_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUB_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), SUB_TENANT_NAME).getAsString();

		request.setRequestURI(request.getRequestURI().replace(SUB_TENANT_NAME, MASTER_TENANT_NAME));

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data",
				"{\"code\":\"TENANTS_MISMATCH\",\"detail\":\"TenantId in URL does not match authorized tenantId. Your tenantId in URL is " + MASTER_TENANT_NAME + "\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_SubTenant_BasicAuth_TenantsMismatchUnexisting() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(SUB_TENANT_NAME);
		String operatorName = SUB_TENANT_ADMIN + '@' + SUB_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUB_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), SUB_TENANT_NAME).getAsString();

		request.setRequestURI(request.getRequestURI().replace(SUB_TENANT_NAME, "SuchTenantDoesNotExist"));

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data",
				"{\"code\":\"TENANTS_MISMATCH\",\"detail\":\"TenantId in URL does not match authorized tenantId. Your tenantId in URL is SuchTenantDoesNotExist\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());
	}

	@Test
	public void doFilter_SubTenant_BasicAuth_TenantIsInactive() throws Exception {
		setStatus(uuidSubTenant, TenantStatus.INACTIVE);

		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = SUB_TENANT_ADMIN + '@' + SUB_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUB_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), SUB_TENANT_NAME).getAsString();

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
		assertEquals("wrong data", "{\"code\":\"PASSIVE_TENANT\",\"detail\":\"Tenant not available.\"}",
				response.getBaos().toString());
		assertEquals("wrong ContentType", "application/json", response.getContentType());

		setStatus(uuidSubTenant, TenantStatus.ACTIVE);
	}

	@Test
	public void doFilter_SubTenant_For_Master_BasicAuth_fail() throws Exception {
		MyHttpServletRequest request = setupMyHttpServletRequest(null);
		String operatorName = MASTER_TENANT_ADMIN + '@' + SUB_TENANT_NAME;
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(MASTER_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), SUB_TENANT_NAME).getAsString();

		MyHttpServletResponse response = new MyHttpServletResponse();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		PrintWriter pw = new PrintWriter(baos, true);
		response.setPrintWriter(pw);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestFailed(chain, response, request.getSession(), 403, 0, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());
	}

	@Test
	public void doFilter_SubTenant_Cert_success() throws Exception {
		String sslId = "mySslId";

		MyHttpServletRequest request = setupMyHttpServletRequest(SUB_TENANT_NAME);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509_SubTenantAdminCert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = setupMyHttpServletResponse(true);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		// do a first login
		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);
		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60, "CN=SubTenantAdmin,UID=uEXuEMm4ok,O=test,C=DE",
				"SubTenantAdmin", sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		// from now on the SSL will be used for authentication
		ssmsLoginFilter.doFilter(request, response, chain);
		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60, "CN=SubTenantAdmin,UID=uEXuEMm4ok,O=test,C=DE",
				"SubTenantAdmin", sslId);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em),
				"CN=SubTenantAdmin,UID=uEXuEMm4ok,O=test,C=DE", KernelAuditingSubject.SSMSOPERATOR.getKey(),
				KernelAuditingAction.SSMSLOGIN.getKey(), KernelModuleControl.ID, "SubTenantAdmin", "SubTenantAdmin", 1,
				null);
	}

	@Test
	public void doFilter_SubTenant_default_BasicAuth_Success() throws Exception {
		tenantCtx.switchToMasterTenant();

		KernelTenantTestHelper.setDefaultTenant(kernelTenantLogic, em, masterTenant.getKsTenantId(), false);
		KernelTenantTestHelper.setDefaultTenant(kernelTenantLogic, em, uuidSubTenant, true);

		MyHttpServletRequest request = setupMyHttpServletRequest(SUB_TENANT_NAME);
		String operatorName = SUB_TENANT_ADMIN; // Tenant is not specified. SubTenant should be used as default
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((operatorName + ":" + password).getBytes());
		request.setHeader("Authorization", "Basic " + b64Creds);
		nameOfLastUsedOperator = new LoginOperator(SUB_TENANT_ADMIN, password.getBytes(StandardCharsets.UTF_8), null).getAsString();

		MyHttpServletResponse response = new MyHttpServletResponse();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		PrintWriter pw = new PrintWriter(baos, true);
		response.setPrintWriter(pw);
		MyFilterChain chain = new MyFilterChain();
		int sizeBefore = getCountOfBlockedOperators();

		SsmsLoginFilter ssmsLoginFilter = setupLoginMgtFilter();
		ssmsLoginFilter.doFilter(request, response, chain);

		validateRequestSucceeded(chain, response, request.getSession(), 200,
				kernelSettings.getClientInactivityTimeout() + 60, SUB_TENANT_ADMIN, SUB_TENANT_ADMIN, null);
		assertEquals("Count of blocked operators must not be changed", sizeBefore, getCountOfBlockedOperators());

		KernelTestHelper.validateAudit(KernelTestHelper.getLastAuditing(em), SUB_TENANT_ADMIN,
				KernelAuditingSubject.SSMSOPERATOR.getKey(), KernelAuditingAction.SSMSLOGIN.getKey(),
				KernelModuleControl.ID, SUB_TENANT_ADMIN, SUB_TENANT_ADMIN, 1, null);

		// Set Master tenant as default
		KernelTenantTestHelper.setDefaultTenant(kernelTenantLogic, em, uuidSubTenant, false);
		KernelTenantTestHelper.setDefaultTenant(kernelTenantLogic, em, masterTenant.getKsTenantId(), true);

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
		assertEquals("wrong PrincipalName", expectedPrincipalName, userSession.getPrincipalName());
		assertEquals("wrong commonName", expectedCommonName, userSession.getCommonName());
		assertEquals("wrong KernelRole", "SUPER_ADMIN", userSession.getRole().getRole());
		assertEquals("wrong sslId", sslId, userSession.getSslId());
		assertEquals("wrong MaxInactiveInterval", expectedTimeout, httpSession.getMaxInactiveInterval());
	}

	private SsmsLoginFilter setupLoginMgtFilter() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = new SsmsLoginFilter();
		ssmsLoginFilter.userSession = userSession;
		ssmsLoginFilter.kernelSettings = kernelSettings;
		ssmsLoginFilter.emp = emp;
		ssmsLoginFilter.localConfigProvider = localConfigProvider;
		ssmsLoginFilter.traceManager = traceManager;
		ssmsLoginFilter.tenantCtx = tenantCtx;
		ssmsLoginFilter.masterTenant = masterTenant;
		ssmsLoginFilter.kernelConfigLogic = kernelConfigLogic;
		ssmsLoginFilter.x509CertificateLogic = x509CertificateLogic;
		ssmsLoginFilter.defaultTenant = defaultTenant;
		ssmsLoginFilter.temporaryBlockedOperators = temporaryBlockedOperators;
		ssmsLoginFilter.iamConfigHolder = iamConfigHolder;
		ReflectionUtils.setPrivateField(ssmsLoginFilter, "localeBean", new LocaleBean());
		addKernelConfigToDb(WEB_NAME, MGT_PORT);
		FilterConfig filterConfig = mock(FilterConfig.class);
		ServletContext servletContext = mock(ServletContext.class);
		when(servletContext.getAttribute(OcHttpServletFilter.OC_TRACE_PROPAGATOR)).thenReturn(null);
		when(filterConfig.getServletContext()).thenReturn(servletContext);
		ssmsLoginFilter.init(filterConfig);
		return ssmsLoginFilter;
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

	private void setBlockedValueForSuperAdminCertificate(boolean flag,
			KernelX509CertificatePK superAdminKernelX509CertificatePK) {
		em.getTransaction().begin();
		KernelX509Certificate cert = em.find(KernelX509Certificate.class, superAdminKernelX509CertificatePK);
		cert.setBlocked(flag);
		em.persist(cert);
		em.getTransaction().commit();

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

	private SsmsLoginFilter setupLoginMgtFilter_forInitSucess() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = new SsmsLoginFilter();
		ssmsLoginFilter.emp = emp;
		ssmsLoginFilter.localConfigProvider = localConfigProvider;
		ssmsLoginFilter.tenantCtx = tenantCtx;
		ssmsLoginFilter.masterTenant = masterTenant;
		ssmsLoginFilter.kernelConfigLogic = kernelConfigLogic;
		ssmsLoginFilter.iamConfigHolder = iamConfigHolder;

		addKernelConfigToDb(WEB_NAME, MGT_PORT);

		return ssmsLoginFilter;
	}

	private SsmsLoginFilter setupLoginMgtFilter_forInitFailed() throws Exception {
		SsmsLoginFilter ssmsLoginFilter = new SsmsLoginFilter();
		ssmsLoginFilter.emp = emp;
		ssmsLoginFilter.localConfigProvider = localConfigProvider;
		ssmsLoginFilter.tenantCtx = tenantCtx;
		ssmsLoginFilter.masterTenant = masterTenant;
		ssmsLoginFilter.kernelConfigLogic = kernelConfigLogic;
		ssmsLoginFilter.iamConfigHolder = iamConfigHolder;

		return ssmsLoginFilter;
	}

	private void validateManagementPort(SsmsLoginFilter ssmsLoginFilter, int expectedManagementPort)
			throws Exception {
		Integer ssmsMgtWebAppPort = ReflectionUtils.getPrivateField(ssmsLoginFilter, "managementPort");
		assertEquals("wrong managementPort", expectedManagementPort, ssmsMgtWebAppPort.intValue());
	}

	private void setSuspended(UUID uuid, boolean suspended) throws KernelTenantException {
		KernelTenant tenantEntity = null;
		try {
			tenantEntity = kernelTenantLogic.getKernelTenantByKsTenantId(uuid);
		} catch (KernelTenantException e) {
			fail("Fail retrieving tenant");
		}

		try {
			em.getTransaction().begin();
			tenantEntity.setSuspended(suspended);
			em.merge(tenantEntity);
			em.flush();
			em.getTransaction().commit();
		} catch (Exception e) {
			fail("Fail setSuspended to " + suspended);
		}
	}

	private void setStatus(UUID uuid, TenantStatus tenantStatus) throws KernelTenantException {
		KernelTenant tenantEntity = null;
		try {
			tenantEntity = kernelTenantLogic.getKernelTenantByKsTenantId(uuid);
		} catch (KernelTenantException e) {
			fail("Fail retrieving tenant");
		}

		try {
			em.getTransaction().begin();
			tenantEntity.setStatus(tenantStatus);
			em.merge(tenantEntity);
			em.flush();
			em.getTransaction().commit();
		} catch (Exception e) {
			fail("Fail setStatus to " + tenantStatus.toString());
		}
	}

	private UUID addTenant(String tenantLoginId, boolean isDefaultTenant) throws KernelTenantException {
		return SsmsLoginFilterTestHelper.addTenant(kernelTenantLogic, tenantLoginId, isDefaultTenant, SUB_TENANT_NAME, MASTER_TENANT_ADMIN);
	}

	private Boolean makeCertAccessCallByMaster(SsmsLoginFilter ssmsLoginFilter)
			throws IOException, ServletException {
		return makeCertAccessCall(ssmsLoginFilter, x509_SuperAdminCert, "sslSessionMaster", MASTER_TENANT_NAME);
	}

	private Boolean makeCertAccessCallBySubTenant(SsmsLoginFilter ssmsLoginFilter)
			throws IOException, ServletException {
		return makeCertAccessCall(ssmsLoginFilter, x509_SubTenantAdminCert, "sslSessionSubtenant", SUB_TENANT_NAME);
	}

	private Boolean makeCertAccessCall(SsmsLoginFilter ssmsLoginFilter, X509Certificate x509cert, String sslId,
			String tenantId) throws IOException, ServletException {
		MyHttpServletRequest request = setupMyHttpServletRequest(tenantId);
		request.setAttribute("javax.servlet.request.cipher_suite", "MyCipherSuite");
		request.setAttribute("javax.servlet.request.ssl_session", sslId);

		X509Certificate[] certChain = { x509cert };
		request.setAttribute("javax.servlet.request.X509Certificate", certChain);

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();

		ssmsLoginFilter.doFilter(request, response, chain);

		return chain.doFilterWasCalled();
	}

	private Boolean makeBasicAuthAccessCallByMaster(SsmsLoginFilter ssmsLoginFilter)
			throws IOException, ServletException {
		return makeBasicAuthCallByUsername(ssmsLoginFilter, MASTER_TENANT_ADMIN + '@' + MASTER_TENANT_NAME,
				MASTER_TENANT_NAME);
	}

	private Boolean makeBasicAuthAccessCallBySubTenant(SsmsLoginFilter ssmsLoginFilter) throws Exception {
		return makeBasicAuthCallByUsername(ssmsLoginFilter, SUB_TENANT_ADMIN + '@' + SUB_TENANT_NAME,
				SUB_TENANT_NAME);
	}

	private Boolean makeBasicAuthCallByUsername(SsmsLoginFilter ssmsLoginFilter, String username, String tenantId)
			throws IOException, ServletException {
		String password = ANY_OPERATOR_PWD;
		String b64Creds = Base64.encode((username + ":" + password).getBytes());

		MyHttpServletResponse response = new MyHttpServletResponse();
		MyFilterChain chain = new MyFilterChain();
		MyHttpServletRequest request = setupMyHttpServletRequest(tenantId);
		request.setHeader("Authorization", "Basic " + b64Creds);

		ssmsLoginFilter.doFilter(request, response, chain);
		return chain.doFilterWasCalled();
	}

	private int getCountOfBlockedOperators() {
		return temporaryBlockedOperators.getCountOfBlockedOperators();
	}
}
