package com.kobil.ssms.kernel.logic.eventrequest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelEventRequest_;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class EventRequestLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, DatabaseEncryption.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelTenantLogic.class, X509CertificateLogic.class,
				KernelRoleLogic.class, TenantSessionContext.class, RolePermissionLogic.class, UserRoleMgtLogic.class,
				KernelAuditingLogic.class, ITTestAuditingLogic.class,
				KernelCommunicationLogicFake.class, RolePermissionAssignment.class,
				KernelRoleLogic.class, RolePermissionLogic.class, UserSession.class,
				KernelAuthorizationRequirements.class, UpdateLoginDate.class, LocalConfigProvider.class,
				KernelSettingsProducer.class, RoleCertificateManager.class, UserManager.class, KernelConfigLogic.class,
				KernelNodeLogic.class, TenantSessionContext.class, MasterTenant.class,
				ReadonlyEntityManager.class, KernelCVCertificateLogic.class, LocaleBean.class,
				TenantManager.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				EventRequestLogic.class, SpanInformationLogicKernel.class, TraceTestHandler.class,
				TestTraceManager.class, LicenceService.class, ModuleManager.class, LicenceLogic.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	private static boolean firstRun = true;
	private static final String TESTDATA_FOLDER = "testdata/certificatemanagement/";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";

	private static KernelX509Certificate superadmin_kernel;
	private static KernelX509Certificate second_superadmin_kernel;
	private static String issuerDn;
	private static BigInteger serialNumber2;

	long ALLOWED_DATE_DIFF = 1000*60;

	@Inject
	private EntityManager em;

	@Inject
	MasterTenant masterTenant;

	@Inject
	EventRequestLogic eventRequestLogic;

	@Inject
	UserSession userSession;
	
	@Inject
	KernelTenantLogic kernelTenantLogic;
	
	private static UUID SUB_TENANT_UUID;

	class TestEventRequest implements EventRequest {
		private static final long serialVersionUID = 1L;
	}

	class TestEventRequestResult implements EventRequestResult {
		private static final long serialVersionUID = 1L;
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@Before
	public void setUp()	throws Exception {
		if (firstRun == true) {
			firstRun = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
					CertificateStates.PRODUCED);
			createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
					CertificateStates.PRODUCED);

			CertificateFactory cf = CertificateFactory.getInstance("X.509");
			X509Certificate superadminKernelCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.crt"));
			superadmin_kernel = KernelTestHelper.createKernelX509Certificate(superadminKernelCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-superadmin.p12")), em, "test1",
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			X509Certificate secondSuperadminKernelCert = (X509Certificate) cf
					.generateCertificate(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.crt"));
			second_superadmin_kernel = KernelTestHelper.createKernelX509Certificate(secondSuperadminKernelCert,
					new PKCS12(new FileInputStream(TESTDATA_FOLDER + "ssms-subadmin1.p12")), em, "test2",
					SUPER_ADMIN_PW, CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, true);

			issuerDn = secondSuperadminKernelCert.getIssuerDN().getName();
			serialNumber2 = secondSuperadminKernelCert.getSerialNumber();

			userSession.setOperator(superadmin_kernel);

			SUB_TENANT_UUID = addTenant("EventRequestLogicAbstract", false);

		}
		cleanKernelEventRequests();

	}
	
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void addRequest_EventRequestIsNull() throws EventRequestException {
		try {
			eventRequestLogic.addRequest(null);
			fail("addRequest should throw exception");
		} catch (IllegalArgumentException ex) {
			Assert.assertEquals("Incorrect error message", "EventRequest must not be null", ex.getMessage());
		}
	}

	@Test
	public void addRequest_failed() throws EventRequestException {
		try {
			eventRequestLogic.addRequest(new TestEventRequest());
			fail("addRequest should throw exception");
		} catch (EventRequestException ex) {
			Assert.assertEquals("Incorrect error code", EventRequestException.ErrorCode.GENERAL_ERROR, ex.getErrorCode());
			Assert.assertEquals("Incorrect error message", "Incorrect event request data for type null", ex.getMessage());
		}

		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<>(
				LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND,
				new FilterCollection<>(LogicalOperators.AND), userFilters);
		RangeResponse<KernelEventRequest> result = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);

		Assert.assertNotNull("SsmsQueryResultList should exist", result);
		List<KernelEventRequest> requests = result.getValues();
		Assert.assertEquals("KernelEventRequest list should be empty", requests.size(),0);
	}

	@Test
	public void addOperatorRequest() throws WrongArgumentException {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);


		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(operatorRequest);
			Assert.assertNotNull("Event request id is null", requestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Recipient id is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipientId());
		Assert.assertNotNull("Recipient is null", kernelEventRequest.getRecipient());
		Assert.assertEquals("Recipient is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipient().getId());
		Assert.assertEquals("Request id is incorrect", requestId, kernelEventRequest.getId());
		Assert.assertNotNull("Create date is null", kernelEventRequest.getCreateDate());
		
		Assert.assertTrue("Create date is incorrect", Math.abs(System.currentTimeMillis() - kernelEventRequest.getCreateDate().getTime())<ALLOWED_DATE_DIFF);
		Assert.assertNotNull("Last update date is null", kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Create date and last update are not equal", kernelEventRequest.getCreateDate(), kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Request status is incorrect", EventRequestStatus.WAITING, kernelEventRequest.getStatus());
		Assert.assertEquals("Request type is incorrect", EventRequestType.OPERATOR_REQUEST, kernelEventRequest.getType());
		Assert.assertNull("Request result should be null", kernelEventRequest.getResult());
		Assert.assertEquals("Request data is incorrect", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<operator>\n" + "    <email>test@email.com</email>\n" + "    <name>testName</name>\n"
				+ "    <password>testPassword</password>\n" + "    <roleId>1</roleId>\n" + "</operator>\n", kernelEventRequest.getData());
		Assert.assertNotNull("Owner is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner is incorrect",superadmin_kernel.getId(), kernelEventRequest.getOwner().getId());
		Assert.assertNotNull("Owner tenant is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner tenant is incorrect",masterTenant.getMasterTenant().getId(), kernelEventRequest.getOwnerTenant().getId());
		Assert.assertEquals("Owner tenant id is incorrect",superadmin_kernel.getKsTid(), kernelEventRequest.getOwnerTenantId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.OPERATOR_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", requestId, EventRequestType.OPERATOR_REQUEST.name()),
				KernelModuleControl.ID);
	}

	@Test
	public void addRenewCertificateRequest() throws WrongArgumentException {
		RenewCertificateRequest renewCertificateRequest = new RenewCertificateRequest();
		renewCertificateRequest.setName("testName");
		renewCertificateRequest.setEmail("test@email.com");
		renewCertificateRequest.setPassword("testPassword");
		renewCertificateRequest.setCertSN(serialNumber2);
		renewCertificateRequest.setIssuerDN(issuerDn);
		renewCertificateRequest.setRoleId(1);

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(renewCertificateRequest);
			Assert.assertNotNull("Event request id is null", requestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Recipient id is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipientId());
		Assert.assertNotNull("Recipient is null", kernelEventRequest.getRecipient());
		Assert.assertEquals("Recipient is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipient().getId());
		Assert.assertEquals("Request id is incorrect", requestId, kernelEventRequest.getId());
		Assert.assertNotNull("Create date is null", kernelEventRequest.getCreateDate());
		Assert.assertTrue("Create date is incorrect", Math.abs(System.currentTimeMillis() - kernelEventRequest.getCreateDate().getTime())<ALLOWED_DATE_DIFF);
		Assert.assertNotNull("Last update date is null", kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Create date and last update are not equal", kernelEventRequest.getCreateDate(), kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Request status is incorrect", EventRequestStatus.WAITING, kernelEventRequest.getStatus());
		Assert.assertEquals("Request type is incorrect", EventRequestType.RENEW_CERTIFICATE_REQUEST, kernelEventRequest.getType());
		Assert.assertNull("Request result should be null", kernelEventRequest.getResult());
		Assert.assertEquals("Request data is incorrect", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<renewOperator>\n" + "    <email>test@email.com</email>\n" + "    <name>testName</name>\n"
				+ "    <password>testPassword</password>\n" + "    <roleId>1</roleId>\n"
				+ "    <certSN>200417115447734091</certSN>\n"
				+ "    <issuerDN>CN=SSMS TEST INSTALLATION, UID=OGcR0Q8mNN, O=KOBIL SYSTEMS, C=DE</issuerDN>\n"
				+ "</renewOperator>\n", kernelEventRequest.getData());
		Assert.assertNotNull("Owner is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner is incorrect",superadmin_kernel.getId(), kernelEventRequest.getOwner().getId());
		Assert.assertNotNull("Owner tenant is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner tenant is incorrect",masterTenant.getMasterTenant().getId(), kernelEventRequest.getOwnerTenant().getId());
		Assert.assertEquals("Owner tenant id is incorrect",superadmin_kernel.getKsTid(), kernelEventRequest.getOwnerTenantId());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.RENEW_CERTIFICATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", requestId,
						EventRequestType.RENEW_CERTIFICATE_REQUEST.name()), KernelModuleControl.ID);
	}

	@Test
	public void addBundleRequest() throws WrongArgumentException, MalformedURLException {
		BundleRequest bundleRequest = new BundleRequest();
		bundleRequest.setWebPortalSecureUrl(new URL("https://webPortalSecureUrl.com"));
		bundleRequest.setSecureAsmUrl(new URL("https://secureAsmUrl.com"));
		bundleRequest.setTrustStore("trustStore".getBytes());

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(bundleRequest);
			Assert.assertNotNull("Event request id is null", requestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Recipient id is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipientId());
		Assert.assertNotNull("Recipient is null", kernelEventRequest.getRecipient());
		Assert.assertEquals("Recipient is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipient().getId());
		Assert.assertEquals("Request id is incorrect", requestId, kernelEventRequest.getId());
		Assert.assertNotNull("Create date is null", kernelEventRequest.getCreateDate());
		Assert.assertTrue("Create date is incorrect", Math.abs(System.currentTimeMillis() - kernelEventRequest.getCreateDate().getTime())<ALLOWED_DATE_DIFF);
		Assert.assertNotNull("Last update date is null", kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Create date and last update are not equal", kernelEventRequest.getCreateDate(), kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Request status is incorrect", EventRequestStatus.WAITING, kernelEventRequest.getStatus());
		Assert.assertEquals("Request type is incorrect", EventRequestType.BUNDLE_REQUEST, kernelEventRequest.getType());
		Assert.assertNull("Request result should be null", kernelEventRequest.getResult());
		Assert.assertEquals("Request data is incorrect", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<bundle>\n"
				+ "    <secureAsmUrl>https://secureAsmUrl.com</secureAsmUrl>\n"
				+ "    <trustStore>dHJ1c3RTdG9yZQ==</trustStore>\n"
				+ "    <webPortalSecureUrl>https://webPortalSecureUrl.com</webPortalSecureUrl>\n" + "</bundle>\n", kernelEventRequest.getData());
		Assert.assertNotNull("Owner is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner is incorrect",superadmin_kernel.getId(), kernelEventRequest.getOwner().getId());
		Assert.assertNotNull("Owner tenant is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner tenant is incorrect",masterTenant.getMasterTenant().getId(), kernelEventRequest.getOwnerTenant().getId());
		Assert.assertEquals("Owner tenant id is incorrect",superadmin_kernel.getKsTid(), kernelEventRequest.getOwnerTenantId());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.BUNDLE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", requestId,
						EventRequestType.BUNDLE_REQUEST.name()), KernelModuleControl.ID);
	}

	@Test
	public void addDeactivationRequest() throws WrongArgumentException {
		TenantDeactivateRequest request = new TenantDeactivateRequest();
		request.setTenantUuid(SUB_TENANT_UUID);

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequestFor(request, SUB_TENANT_UUID);
			Assert.assertNotNull("Event request id is null", requestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Recipient id is incorrect", SUB_TENANT_UUID, kernelEventRequest.getRecipientId());
		Assert.assertNotNull("Recipient is null", kernelEventRequest.getRecipient());
		Assert.assertEquals("Recipient is incorrect", SUB_TENANT_UUID, kernelEventRequest.getRecipient().getId());
		Assert.assertEquals("Request id is incorrect", requestId, kernelEventRequest.getId());
		Assert.assertNotNull("Create date is null", kernelEventRequest.getCreateDate());
		Date currDate = new Date(); currDate.setTime(System.currentTimeMillis());
		
		Date createDate = kernelEventRequest.getCreateDate();		
		Assert.assertTrue("Create date is incorrect", Math.abs(currDate.getTime() - createDate.getTime())<ALLOWED_DATE_DIFF);
		Assert.assertNotNull("Last update date is null", kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Create date and last update are not equal", kernelEventRequest.getCreateDate(), kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Request status is incorrect", EventRequestStatus.WAITING, kernelEventRequest.getStatus());
		Assert.assertEquals("Request type is incorrect", EventRequestType.TENANT_DEACTIVATE_REQUEST, kernelEventRequest.getType());
		Assert.assertNull("Request result should be null", kernelEventRequest.getResult());
		Assert.assertEquals("Request data is incorrect", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<tenant>\n" + "    <tenantUuid>" + SUB_TENANT_UUID.toString() + "</tenantUuid>\n" + "</tenant>\n", kernelEventRequest.getData());
		Assert.assertNotNull("Owner is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner is incorrect", superadmin_kernel.getId(), kernelEventRequest.getOwner().getId());
		Assert.assertNotNull("Owner tenant is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner tenant is incorrect",masterTenant.getMasterTenant().getId(), kernelEventRequest.getOwnerTenant().getId());
		Assert.assertEquals("Owner tenant id is incorrect",superadmin_kernel.getKsTid(), kernelEventRequest.getOwnerTenantId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSADD,
				EventRequestType.TENANT_DEACTIVATE_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", requestId, EventRequestType.TENANT_DEACTIVATE_REQUEST.name()),
				KernelModuleControl.ID);
	}

	@Test
	public void getRequest_failed() {
		try {
			eventRequestLogic.getRequest(null);
			fail("The getRequest should throw exception");
		} catch (WrongArgumentException e) {
			Assert.assertEquals("Exception message is wrong", "Event request id is null", e.getMessage());
		}
	}

	@Test
	public void getRequest() throws WrongArgumentException {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(operatorRequest);
			Assert.assertNotNull("Event request id is null", requestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
	}

	@Test
	public void getRequestList_failed() {
		try {
			eventRequestLogic.getRequestsWithAssociations(null, null, null);
			fail("The getRequestsList should throw exception");
		} catch (IllegalArgumentException | EventRequestException e) {
			Assert.assertEquals("Exception message is wrong", "Error, filter null.", e.getMessage());
		}
	}

	@Test
	public void getRequestList() throws EventRequestException {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(operatorRequest);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();

		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<>(
				LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND,
				new FilterCollection<>(LogicalOperators.AND), userFilters);
		RangeResponse<KernelEventRequest> result = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);
		Assert.assertNotNull("SsmsQueryResultList should exist", result);
		List<KernelEventRequest> requests = result.getValues();
		Assert.assertNotNull("KernelEventRequest list should exist", requests);
		Assert.assertEquals("Number of requests is wrong", 1, requests.size());

		KernelEventRequest kernelEventRequest = requests.get(0);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Recipient id is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipientId());
		Assert.assertNotNull("Recipient is null", kernelEventRequest.getRecipient());
		Assert.assertEquals("Recipient is incorrect", masterTenant.getKsTenantId(), kernelEventRequest.getRecipient().getId());
		Assert.assertEquals("Request id is incorrect", requestId, kernelEventRequest.getId());
		Assert.assertNotNull("Create date is null", kernelEventRequest.getCreateDate());
		Assert.assertTrue("Create date is incorrect", Math.abs(System.currentTimeMillis() - kernelEventRequest.getCreateDate().getTime())<ALLOWED_DATE_DIFF);
		Assert.assertNotNull("Last update date is null", kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Create date and last update are not equal", kernelEventRequest.getCreateDate(), kernelEventRequest.getLastUpdate());
		Assert.assertEquals("Request status is incorrect", EventRequestStatus.WAITING, kernelEventRequest.getStatus());
		Assert.assertEquals("Request type is incorrect", EventRequestType.OPERATOR_REQUEST, kernelEventRequest.getType());
		Assert.assertNull("Request result should be null", kernelEventRequest.getResult());
		Assert.assertEquals("Request data is incorrect", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<operator>\n" + "    <email>test@email.com</email>\n" + "    <name>testName</name>\n"
				+ "    <password>testPassword</password>\n" + "    <roleId>1</roleId>\n" + "</operator>\n", kernelEventRequest.getData());
		Assert.assertNotNull("Owner is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner is incorrect",superadmin_kernel.getId(), kernelEventRequest.getOwner().getId());
		Assert.assertNotNull("Owner tenant is null", kernelEventRequest.getOwner());
		Assert.assertEquals("Owner tenant is incorrect",masterTenant.getMasterTenant().getId(), kernelEventRequest.getOwnerTenant().getId());
		Assert.assertEquals("Owner tenant id is incorrect",superadmin_kernel.getKsTid(), kernelEventRequest.getOwnerTenantId());

		RenewCertificateRequest renewCertificateRequest = new RenewCertificateRequest();
		renewCertificateRequest.setName("testName");
		renewCertificateRequest.setEmail("test@email.com");
		renewCertificateRequest.setPassword("testPassword");
		renewCertificateRequest.setCertSN(serialNumber2);
		renewCertificateRequest.setIssuerDN(issuerDn);
		renewCertificateRequest.setRoleId(1);

		UUID secondRequestId = null;
		try {
			secondRequestId = eventRequestLogic.addRequest(renewCertificateRequest);
			Assert.assertNotNull("Event request id is null", secondRequestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		result = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);

		requests = result.getValues();
		Assert.assertNotNull("KernelEventRequest list should exist", requests);
		Assert.assertEquals("Number of requests is wrong", 2, requests.size());

		userFilters = new FilterCollection<>(
				LogicalOperators.AND);
		cFilter = new CombinedFilter(LogicalOperators.AND,
				new FilterCollection<>(LogicalOperators.AND), userFilters);
		userFilters.addFilter(JPAFilterHelper
		.createEnumInternalSearchFilter(1, KernelEventRequest_.type,
				FilterConditionType.EQUALS, EventRequestType.RENEW_CERTIFICATE_REQUEST.name()));
		result = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);

		requests = result.getValues();
		Assert.assertNotNull("KernelEventRequest list should exist", requests);
		Assert.assertEquals("Number of requests is wrong", 1, requests.size());


		Assert.assertEquals("Request id is incorrect", secondRequestId, requests.get(0).getId());
		Assert.assertEquals("Request type is incorrect", EventRequestType.RENEW_CERTIFICATE_REQUEST, requests.get(0).getType());

	}

	@Test //ORACLE does not allow 1000+ parameters in the IN clause and we need to check workaround for it
	public void getRequestList_MoreThan1000() throws EventRequestException {
		
		System.out.print("== Start addRequest: " + new Date());
		for(int i = 0; i<=1000; i++) {
			OperatorRequest operatorRequest = new OperatorRequest();
			operatorRequest.setName("testName" + i);
			operatorRequest.setEmail("test@email.com");
			operatorRequest.setPassword("testPassword");
			operatorRequest.setRoleId(1);

			eventRequestLogic.addRequest(operatorRequest);
			if(i%100 == 0) {
				System.out.println("== Count of requests="+i+" at time: " + new Date());
			}
		}
		System.out.print("== End addRequest: " + new Date());
		em.clear();

		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<>(
				LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND,
				new FilterCollection<>(LogicalOperators.AND), userFilters);
		RangeResponse<KernelEventRequest> result = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);
		Assert.assertNotNull("SsmsQueryResultList should exist", result);
		List<KernelEventRequest> requests = result.getValues();
		Assert.assertNotNull("KernelEventRequest list should exist", requests);
		Assert.assertEquals("Number of requests is wrong", 1001, requests.size());

	}

	@Test
	public void updateRequest_failed() throws WrongArgumentException, EventRequestException {
		try {
			eventRequestLogic.updateRequest(null, null, new TestEventRequestResult());
			fail("The updateRequest should throw exception");
		} catch (WrongArgumentException e) {
			Assert.assertEquals("Exception message is wrong", "Event request id is null", e.getMessage());
		}

		UUID randomId = UUID.randomUUID();
		try {
			eventRequestLogic.updateRequest(randomId, null, new TestEventRequestResult());
			fail("The updateRequest should throw exception");
		} catch (EventRequestException e) {
			Assert.assertEquals("Exception message is wrong", EventRequestException.ErrorCode.NOT_FOUND, e.getErrorCode());
			Assert.assertEquals("Exception message is wrong", "Event request not found for id:" + randomId, e.getMessage());
		}
	}

	@Test
	public void updateRequest_success() throws WrongArgumentException, EventRequestException {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testNameUpdateRequest_success");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(operatorRequest);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		em.clear();
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Status is wrong", EventRequestStatus.WAITING, kernelEventRequest.getStatus());

		try {
			eventRequestLogic.updateRequest(requestId, EventRequestStatus.REJECTED, null);
		} catch (WrongArgumentException e) {
			fail("The event request should have been updated successfully");
		}

		em.clear();
		kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Status is wrong", EventRequestStatus.REJECTED, kernelEventRequest.getStatus());
		Assert.assertNull("Result is not null", kernelEventRequest.getResult());

		MessageRequestResult messageRequestResult = new MessageRequestResult();
		messageRequestResult.setMessage("result message");
		try {
			eventRequestLogic.updateRequest(requestId, null, messageRequestResult);
		} catch (WrongArgumentException e) {
			fail("The event request should have been updated successfully");
		}

		em.clear();
		kernelEventRequest = eventRequestLogic.getRequest(requestId);
		Assert.assertNotNull("KernelEventRequest should exist", kernelEventRequest);
		Assert.assertEquals("Status is wrong", EventRequestStatus.REJECTED, kernelEventRequest.getStatus());
		Assert.assertEquals("Result is wrong", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<messageResult>\n" + "    <message>result message</message>\n" + "</messageResult>\n", kernelEventRequest.getResult());

		AuditingTestUtils.verifyLastButOneAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSMODIFY,
				EventRequestType.OPERATOR_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was updated. Status was changed from %s to %s.", requestId,
						EventRequestType.OPERATOR_REQUEST.name(), EventRequestStatus.WAITING.name(), EventRequestStatus.REJECTED.name()), KernelModuleControl.ID);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSMODIFY,
				EventRequestType.OPERATOR_REQUEST.name(),
				String.format("Event request[ID=%s,TYPE=%s] was updated. Status: %s. Result was changed.", requestId,
						EventRequestType.OPERATOR_REQUEST.name(), EventRequestStatus.REJECTED.name()), KernelModuleControl.ID);

	}

	@Test
	public void getRequestsNumberByStatus() throws EventRequestException {

		long count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
		Assert.assertEquals("Number of event requests is wrong", 0, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.APPROVED);
		Assert.assertEquals("Number of event requests is wrong", 0, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.REJECTED);
		Assert.assertEquals("Number of event requests is wrong", 0, count);

		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);

		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(operatorRequest);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName2");
		operatorRequest.setEmail("test2@email.com");
		operatorRequest.setPassword("testPassword2");
		operatorRequest.setRoleId(1);

		UUID requestId2 = null;
		try {
			requestId2 = eventRequestLogic.addRequest(operatorRequest);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
		Assert.assertEquals("Number of event requests is wrong", 2, count);

		try {
			eventRequestLogic.updateRequest(requestId, EventRequestStatus.REJECTED, null);
		} catch (WrongArgumentException e) {
			fail("The event request should have been updated successfully");
		}

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
		Assert.assertEquals("Number of event requests is wrong", 1, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.REJECTED);
		Assert.assertEquals("Number of event requests is wrong", 1, count);

		try {
			eventRequestLogic.updateRequest(requestId2, EventRequestStatus.APPROVED, null);
		} catch (WrongArgumentException e) {
			fail("The event request should have been updated successfully");
		}

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
		Assert.assertEquals("Number of event requests is wrong", 0, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.REJECTED);
		Assert.assertEquals("Number of event requests is wrong", 1, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.APPROVED);
		Assert.assertEquals("Number of event requests is wrong", 1, count);

		try {
			eventRequestLogic.updateRequest(requestId, EventRequestStatus.APPROVED, null);
		} catch (WrongArgumentException e) {
			fail("The event request should have been updated successfully");
		}

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
		Assert.assertEquals("Number of event requests is wrong", 0, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.REJECTED);
		Assert.assertEquals("Number of event requests is wrong", 0, count);

		count = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.APPROVED);
		Assert.assertEquals("Number of event requests is wrong", 2, count);
	}
	
	@Test
	public void getRequestsForTenantByTypeAndStatus() throws EventRequestException, KernelTenantException, WrongArgumentException {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);
		
		UUID t1 = addTenant("getRequestsForTenant1", false);
		
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.REJECTED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.REJECTED).size());
		
		TenantDeactivateRequest eventRequest = new TenantDeactivateRequest();
		eventRequest.setTenantUuid(t1);
		UUID deactRequestId = eventRequestLogic.addRequestFor(eventRequest, t1);
		UUID createOperatorId = eventRequestLogic.addRequestFor(operatorRequest, t1);
		assertEquals(1, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.REJECTED).size());
		assertEquals(1, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.REJECTED).size());
		
		eventRequestLogic.updateRequest(deactRequestId, EventRequestStatus.REJECTED, null);
		
		assertEquals(1, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.REJECTED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(1, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.REJECTED).size());
		
		eventRequestLogic.updateRequest(createOperatorId, EventRequestStatus.APPROVED, null);
		
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(1, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.OPERATOR_REQUEST, EventRequestStatus.REJECTED).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING).size());
		assertEquals(0, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.APPROVED).size());
		assertEquals(1, eventRequestLogic.getRequestsForTenantByTypeAndStatus(t1, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.REJECTED).size());
	}
	
	@Test
	public void remove_success() throws EventRequestException, WrongArgumentException {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName("testName");
		operatorRequest.setEmail("test@email.com");
		operatorRequest.setPassword("testPassword");
		operatorRequest.setRoleId(1);
		
		UUID createOperatorId = eventRequestLogic.addRequest(operatorRequest);
		assertNotNull("Newly created kernelEventRequest must exist in DB", eventRequestLogic.getRequest(createOperatorId));
		eventRequestLogic.remove(eventRequestLogic.getRequest(createOperatorId));
		assertNull("Newly created kernelEventRequest must NOT exist in DB", eventRequestLogic.getRequest(createOperatorId));
		
		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSREMOVE,
				EventRequestType.OPERATOR_REQUEST.name(), String.format("Event request[ID=%s,TYPE=%s] was removed.",
						createOperatorId, EventRequestType.OPERATOR_REQUEST.name()),
				KernelModuleControl.ID);
	}
	
	@Test
	public void test_getEventsOlderThanDays() throws EventRequestException, WrongArgumentException  {
		List<UUID> eventsOld = new ArrayList<>();
		
		//let's create 5 events
		for(int i = 0; i < 5; i++) {
			OperatorRequest operatorRequest = new OperatorRequest();
			operatorRequest.setName("old" + i);
			operatorRequest.setEmail("test@email.com");
			operatorRequest.setPassword("testPassword");
			operatorRequest.setRoleId(1);
			
			UUID requestId = eventRequestLogic.addRequest(operatorRequest);
			eventsOld.add(requestId);
		}
		
		eventRequestLogic.updateRequest(eventsOld.get(0), EventRequestStatus.WAITING, null);
		eventRequestLogic.updateRequest(eventsOld.get(1), EventRequestStatus.REJECTED, null);
		eventRequestLogic.updateRequest(eventsOld.get(2), EventRequestStatus.APPROVED, null);
		eventRequestLogic.updateRequest(eventsOld.get(3), EventRequestStatus.EXPIRED, null);
		eventRequestLogic.updateRequest(eventsOld.get(4), EventRequestStatus.REJECTED_EXPIRED, null);
		
		//those 5 events - let's send them to past
		em.getTransaction().begin();
		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DATE, -35);
		Date dateInPast = calendar.getTime();
		em.createQuery("update KernelEventRequest set lastUpdate = :dateInPast").setParameter("dateInPast", dateInPast).executeUpdate();
		em.getTransaction().commit();
		
		List<UUID> eventsRecent = new ArrayList<>();
		
		//let's create 3 more WAITING events
		for(int i = 0; i < 3; i++) {
			OperatorRequest operatorRequest = new OperatorRequest();
			operatorRequest.setName("new" + i);
			operatorRequest.setEmail("test@email.com");
			operatorRequest.setPassword("testPassword");
			operatorRequest.setRoleId(1);
			
			UUID requestId = eventRequestLogic.addRequest(operatorRequest);
			eventsRecent.add(requestId);
		}
		
		eventRequestLogic.updateRequest(eventsRecent.get(0), EventRequestStatus.WAITING, null);
		eventRequestLogic.updateRequest(eventsRecent.get(1), EventRequestStatus.REJECTED, null);
		eventRequestLogic.updateRequest(eventsRecent.get(2), EventRequestStatus.APPROVED, null);
		
		List<KernelEventRequest> list1 = eventRequestLogic.getEventsOlderThanDays(30, EventRequestStatus.WAITING, EventRequestStatus.REJECTED);
		assertEquals("Incorrect result set size: ", 2, list1.size());
		List<KernelEventRequest> list2 = eventRequestLogic.getEventsOlderThanDays(30, EventRequestStatus.REJECTED_EXPIRED, EventRequestStatus.EXPIRED);
		assertEquals("Incorrect result set size: ", 2, list2.size());
		List<KernelEventRequest> list3 = eventRequestLogic.getEventsOlderThanDays(30, EventRequestStatus.APPROVED);
		assertEquals("Incorrect result set size: ", 1, list3.size());
		List<KernelEventRequest> listAll = eventRequestLogic.getEventsOlderThanDays(30);
		assertEquals("Incorrect result set size: ", 5, listAll.size());
		List<KernelEventRequest> listEmpty = eventRequestLogic.getEventsOlderThanDays(300);
		assertTrue("Incorrect result set size: ", listEmpty.isEmpty());
	}

	private void cleanKernelEventRequests() {
		em.getTransaction().begin();
		em.createQuery("delete from KernelEventRequest").executeUpdate();
		em.getTransaction().commit();
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, CertificateStates state) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf.generateCertificate(new FileInputStream(new File(
				SettingsProducer.getSsmsInstall() + "/init/", certFilename)));

		PKCS12 p12 = null;
		if (p12Filename != null) {
			p12 = new PKCS12(new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/",
					p12Filename)));
		}

		return KernelTestHelper.createKernelX509Certificate(certificate, p12, em, null, null, profile, state, false);
	}

	private UUID addTenant(String tenantLoginId, boolean isDefaultTenant) throws KernelTenantException {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
		
		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(true);
		kernelTenant.setFullName("EventRequestLogicAbstract");
		kernelTenant.setContactEmail("testEmail@test.my");
		kernelTenant.setContactPhone("123456789");
		kernelTenant.setDefaultTenant(isDefaultTenant);
		
		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName("SUPER_ADMIN");
		operator.setOrganization("organization");
	    operator.setCountryCode("TR");
	    operator.setPassPhrase("123456");
	    operator.setConfirmPassPhrase("123456");
	    operator.setCaKeyStorePassphrase("123456");

	    UUID uuid =  kernelTenantLogic.addTenant(kernelTenantOperator);
	    kernelTenant.setId(uuid);
	    return uuid;
    }
}
