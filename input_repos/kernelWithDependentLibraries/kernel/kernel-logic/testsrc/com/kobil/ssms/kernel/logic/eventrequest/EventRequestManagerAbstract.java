package com.kobil.ssms.kernel.logic.eventrequest;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
import java.util.List;
import java.util.UUID;

import javax.enterprise.inject.Instance;
import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.interfaces.asm.AsmInterface;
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
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantBaseModel;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantCertificateException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.PassphraseInputProcessor;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class EventRequestManagerAbstract {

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
				EventRequestLogic.class, SpanInformationLogicKernel.class, TraceTestHandler.class, TestTraceManager.class,
				EventRequestManager.class, LicenceService.class, ModuleManager.class, LicenceLogic.class,
				FakeAsmInterface.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	private static boolean firstRun = true;
	private static final String TESTDATA_FOLDER = "testdata/certificatemanagement/";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";

	private static KernelX509Certificate superadmin_kernel;
	private static KernelX509Certificate second_superadmin_kernel;

	@Inject
	private EntityManager em;

	@Inject
	UserSession userSession;

	@Inject
	EventRequestManager eventRequestManager;
	
	@Inject
	KernelTenantLogic kernelTenantLogic;
	
	@Inject
	EventRequestLogic eventRequestLogic;
	
	@Inject
	TenantContext tenantContext;
		
	@Inject
	X509CertificateLogic x509CertificateLogic;
	
	@Inject
	Instance<AsmInterface> asmInterface;
	
	@Inject
	private KernelRoleLogic kernelRoleLogic;
	
	private static UUID SUB_TENANT1_UUID;
	private static UUID SUB_TENANT2_UUID;
	private static String SUB_TENANT1 = "EventReqSubTenant1";
	private static String SUB_TENANT2 = "EventReqSubTenant2";
	

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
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

			userSession.setOperator(superadmin_kernel);

			String masterTenant = tenantContext.getTenantId();
			tenantContext.initTenantLight(masterTenant);
			
			SUB_TENANT1_UUID = addTenant(SUB_TENANT1, false);

			SUB_TENANT2_UUID = addTenant(SUB_TENANT2, false);
		}
		cleanKernelEventRequests();
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Test
	public void convertToModel_failed() {

	try {
		eventRequestManager.convertToModel(null);
		fail("Exception expected");
	} catch (IllegalArgumentException ex) {
		assertEquals("Error message is wrong", "KernelEventRequest is null", ex.getMessage());
	} catch (Exception ex) {
		fail("IllegalArgumentException expected");
	}

	KernelEventRequest kernelEventRequest = new KernelEventRequest();

	validateConvertToModel(kernelEventRequest, "KernelEventRequest data is incorrect");

	kernelEventRequest.setType(EventRequestType.OPERATOR_REQUEST);
	kernelEventRequest.setData(null);

	validateConvertToModel(kernelEventRequest, "KernelEventRequest data is incorrect");

	kernelEventRequest.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<operator>\n" + "    <email>test@email.com</email>\n" + "    <name>testName</name>\n"
				+ "    <password>testPassword</password>\n" + "    <roleId>1</roleId>\n" + "</operator>\n");

	kernelEventRequest.setResult("incorrect");
	kernelEventRequest.setStatus(EventRequestStatus.WAITING);

	validateConvertToModel(kernelEventRequest, "KernelEventRequest result is incorrect");

	kernelEventRequest.setStatus(EventRequestStatus.REJECTED);

	validateConvertToModel(kernelEventRequest, "KernelEventRequest result is incorrect");
	}

	@Test
	public void convertToModel_operatorSuccess() {
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		kernelEventRequest.setType(EventRequestType.OPERATOR_REQUEST);
		kernelEventRequest.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" + "<operator>\n"
				+ "    <email>test@email.com</email>\n" + "    <name>testName</name>\n"
				+ "    <password>testPassword</password>\n" + "    <roleId>1</roleId>\n" + "</operator>\n");

		kernelEventRequest.setResult("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<messageResult>\n" + "    <message>result message</message>\n" + "</messageResult>\n");

		kernelEventRequest.setStatus(EventRequestStatus.REJECTED);

		EventRequestModel eventRequestModel = null;
		try {
			eventRequestModel = eventRequestManager.convertToModel(kernelEventRequest);
		} catch (EventRequestException e) {
			fail("convertToModel should passed without exception");
		}
		assertNotNull("EventRequestModel should be not null", eventRequestModel);
		assertEquals("KernelEventRequest should be the same", kernelEventRequest, eventRequestModel.getKernelEventRequest());
		assertTrue("Request should be the OperatorRequest", eventRequestModel.getRequest() instanceof OperatorRequest);

		OperatorRequest operatorRequest = (OperatorRequest) eventRequestModel.getRequest();
		assertEquals("Email of operator is wrong", "test@email.com", operatorRequest.getEmail());
		assertEquals("Name of operator is wrong", "testName", operatorRequest.getName());
		assertEquals("Password of operator is wrong", "testPassword", operatorRequest.getPassword());
		assertEquals("RoleId of operator is wrong", new Integer(1), operatorRequest.getRoleId());

		assertNotNull("Result is null", eventRequestModel.getResult());
		assertTrue("Request result should be the MessageRequestResult", eventRequestModel.getResult() instanceof MessageRequestResult);
		MessageRequestResult messageRequestResult = (MessageRequestResult) eventRequestModel.getResult();

		assertEquals("Result message is wrong", "result message", messageRequestResult.getMessage());

		assertNotNull("Details is null", eventRequestModel.getDetails());

		List<EventRequestModel.KeyValue> details =  eventRequestModel.getDetails();

		List<EventRequestModel.KeyValue> expectedDetails = new ArrayList<>();
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.OPERATOR_REQUEST.name", "testName"));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.OPERATOR_REQUEST.email", "test@email.com"));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.OPERATOR_REQUEST.role", "Super Administrator"));

		validateDetails(expectedDetails, details);
	}

	@Test
	public void convertToModel_renewRequestSuccess() {
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		kernelEventRequest.setType(EventRequestType.RENEW_CERTIFICATE_REQUEST);
		kernelEventRequest.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<renewOperator>\n" + "    <email>test@email.com</email>\n" + "    <name>testName</name>\n"
				+ "    <password>testPassword</password>\n" + "    <roleId>1</roleId>\n"
				+ "    <certSN>201202151458261980356622</certSN>\n"
				+ "    <issuerDN>CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE</issuerDN>\n"
				+ "</renewOperator>\n");

		kernelEventRequest.setResult("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<messageResult>\n" + "    <message>result message</message>\n" + "</messageResult>\n");

		kernelEventRequest.setStatus(EventRequestStatus.REJECTED);

		EventRequestModel eventRequestModel = null;
		try {
			eventRequestModel = eventRequestManager.convertToModel(kernelEventRequest);
		} catch (EventRequestException e) {
			fail("convertToModel should passed without exception");
		}
		assertNotNull("EventRequestModel should be not null", eventRequestModel);
		assertEquals("KernelEventRequest should be the same", kernelEventRequest, eventRequestModel.getKernelEventRequest());
		assertTrue("Request should be the RenewCertificateRequest", eventRequestModel.getRequest() instanceof RenewCertificateRequest);

		RenewCertificateRequest certificateRequest = (RenewCertificateRequest) eventRequestModel.getRequest();
		assertEquals("Email of operator is wrong", "test@email.com", certificateRequest.getEmail());
		assertEquals("Name of operator is wrong", "testName", certificateRequest.getName());
		assertEquals("Password of operator is wrong", "testPassword", certificateRequest.getPassword());
		assertEquals("RoleId of operator is wrong", new Integer(1), certificateRequest.getRoleId());
		assertEquals("CertSN of operator is wrong", new BigInteger("201202151458261980356622"), certificateRequest.getCertSN());
		assertEquals("IssuerDN of operator is wrong", "CN=ssms-test,UID=A8EZr9aCUP,O=Flexsecure Testabteilung,C=DE", certificateRequest.getIssuerDN());
		assertTrue("LockOldCert flag is wrong", certificateRequest.isLockOldCert());

		assertNotNull("Result is null", eventRequestModel.getResult());
		assertTrue("Request result should be the MessageRequestResult", eventRequestModel.getResult() instanceof MessageRequestResult);
		MessageRequestResult messageRequestResult = (MessageRequestResult) eventRequestModel.getResult();

		assertEquals("Result message is wrong", "result message", messageRequestResult.getMessage());

		assertNotNull("Details is null", eventRequestModel.getDetails());

		List<EventRequestModel.KeyValue> details =  eventRequestModel.getDetails();

		List<EventRequestModel.KeyValue> expectedDetails = new ArrayList<>();
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.RENEW_CERTIFICATE_REQUEST.name", "testName"));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.RENEW_CERTIFICATE_REQUEST.email", "test@email.com"));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.RENEW_CERTIFICATE_REQUEST.lockOldCert", true));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.RENEW_CERTIFICATE_REQUEST.role", "Super Administrator"));


		validateDetails(expectedDetails, details);
	}

	@Test
	public void convertToModel_bundleRequestSuccess() throws MalformedURLException, CorruptedCodeException {
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		kernelEventRequest.setType(EventRequestType.BUNDLE_REQUEST);
		kernelEventRequest.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<bundle>\n" + "    <asmUrl>http://asm.com</asmUrl>\n"
				+ "    <secureAsmUrl>https://secureAsmUrl.com</secureAsmUrl>\n"
				+ "    <trustStore>dHJ1c3RTdG9yZQ==</trustStore>\n"
				+ "    <webPortalSecureUrl>https://webPortalSecureUrl.com</webPortalSecureUrl>\n" + "</bundle>\n");

		kernelEventRequest.setResult("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<bundleResult><bundle>UEsDBAoAAAAAADZ/eFEMfn/YBAAAAAQAAAAIAAAAdGVzdC50eHR0ZXN0UEsBAj8ACgAAAAAANn94UQx+"
				+ "f9gEAAAABAAAAAgAJAAAAAAAAAAgAAAAAAAAAHRlc3QudHh0CgAgAAAAAAABABgANL1IZWHC1gE0vUhlYcLWAZYSe"
				+ "l9hwtYBUEsFBgAAAAABAAEAWgAAACoAAAAAAA==</bundle></bundleResult>");

		EventRequestModel eventRequestModel = null;
		try {
			eventRequestModel = eventRequestManager.convertToModel(kernelEventRequest);
		} catch (EventRequestException e) {
			fail("convertToModel should passed without exception");
		}
		assertNotNull("EventRequestModel should be not null", eventRequestModel);
		assertEquals("KernelEventRequest should be the same", kernelEventRequest, eventRequestModel.getKernelEventRequest());
		assertTrue("Request should be the BundleRequest", eventRequestModel.getRequest() instanceof BundleRequest);

		BundleRequest bundleRequest = (BundleRequest) eventRequestModel.getRequest();
		assertEquals("SecureAsmUrl of bundle request is wrong", new URL("https://secureAsmUrl.com"), bundleRequest.getSecureAsmUrl());
		assertEquals("WebPortalSecureUrl of bundle request is wrong", new URL("https://webPortalSecureUrl.com"), bundleRequest.getWebPortalSecureUrl());
		assertTrue("TrustStore used flag is wrong", bundleRequest.isTrustStoreUsed());
		assertArrayEquals("TrustStore of bundle request is wrong", Base64.decode("dHJ1c3RTdG9yZQ=="),
				bundleRequest.getTrustStore());

		assertNotNull("Result is null", eventRequestModel.getResult());
		assertTrue("Request result should be the MessageRequestResult", eventRequestModel.getResult() instanceof BundleRequestResult);
		BundleRequestResult bundleRequestResult = (BundleRequestResult) eventRequestModel.getResult();

		assertArrayEquals("Bundle request result is wrong", Base64.decode(
				"UEsDBAoAAAAAADZ/eFEMfn/YBAAAAAQAAAAIAAAAdGVzdC50eHR0ZXN0UEsBAj8ACgAAAAAANn94UQx+"
						+ "f9gEAAAABAAAAAgAJAAAAAAAAAAgAAAAAAAAAHRlc3QudHh0CgAgAAAAAAABABgANL1IZWHC1gE0vUhlYcLWAZYSe"
						+ "l9hwtYBUEsFBgAAAAABAAEAWgAAACoAAAAAAA=="), bundleRequestResult.getBundle());

		assertNotNull("Details is null", eventRequestModel.getDetails());

		List<EventRequestModel.KeyValue> details =  eventRequestModel.getDetails();

		List<EventRequestModel.KeyValue> expectedDetails = new ArrayList<>();
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.BUNDLE_REQUEST.webPortalSecureUrl", new URL("https://webPortalSecureUrl.com")));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.BUNDLE_REQUEST.secureAsmUrl", new URL("https://secureAsmUrl.com")));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.BUNDLE_REQUEST.trustStoreUsed", true));

		validateDetails(expectedDetails, details);
	}

	@Test
	public void convertToModel_tenantDeactivateRequestSuccess() {
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		kernelEventRequest.setType(EventRequestType.TENANT_DEACTIVATE_REQUEST);
		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setTenantId("recipientTenant");
		kernelEventRequest.setRecipient(kernelTenant);
		kernelEventRequest.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" + "<tenant>\n"
				+ "    <tenantUuid>643c19ca-16b7-4145-a21b-785d77a66aec</tenantUuid>\n" + "</tenant>\n");

		kernelEventRequest.setResult("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
				+ "<messageResult>\n" + "    <message>result message</message>\n" + "</messageResult>\n");

		kernelEventRequest.setStatus(EventRequestStatus.REJECTED);

		EventRequestModel eventRequestModel = null;
		try {
			eventRequestModel = eventRequestManager.convertToModel(kernelEventRequest);
		} catch (EventRequestException e) {
			fail("convertToModel should passed without exception");
		}
		assertNotNull("EventRequestModel should be not null", eventRequestModel);
		assertEquals("KernelEventRequest should be the same", kernelEventRequest, eventRequestModel.getKernelEventRequest());
		assertTrue("Request should be the TenantDeactivateRequest", eventRequestModel.getRequest() instanceof TenantDeactivateRequest);

		TenantDeactivateRequest tenantDeactivateRequest = (TenantDeactivateRequest) eventRequestModel.getRequest();
		assertEquals("TenantUuid of request is wrong", UUID.fromString("643c19ca-16b7-4145-a21b-785d77a66aec"), tenantDeactivateRequest.getTenantUuid());


		assertNotNull("Result is null", eventRequestModel.getResult());
		assertTrue("Request result should be the MessageRequestResult", eventRequestModel.getResult() instanceof MessageRequestResult);
		MessageRequestResult messageRequestResult = (MessageRequestResult) eventRequestModel.getResult();

		assertEquals("Result message is wrong", "result message", messageRequestResult.getMessage());

		assertNotNull("Details is null", eventRequestModel.getDetails());

		List<EventRequestModel.KeyValue> details =  eventRequestModel.getDetails();

		List<EventRequestModel.KeyValue> expectedDetails = new ArrayList<>();
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.TENANT_DEACTIVATE_REQUEST.uuid", UUID.fromString("643c19ca-16b7-4145-a21b-785d77a66aec")));
		expectedDetails.add(new EventRequestModel.KeyValue("view.requests.dialog.processRequest.details.TENANT_DEACTIVATE_REQUEST.tenantLoginId", "recipientTenant"));

		validateDetails(expectedDetails, details);
	}
	
	@Test
	public void testCreatedOperatorForSubtenant() throws KernelTenantException, RoleCertificateLogicException, EventRequestException, WrongArgumentException {

		tenantContext.switchToMasterTenant();
		assertEquals("Unexpected tenant", "MASTER", tenantContext.getTenantId()); 
		
		//-- Switch to Sub Tenant --
		String newOperatorName = "testSubName";
		String passPhrase = "123456";
		
		tenantContext.switchTenant(SUB_TENANT1_UUID);

		
		KernelRole subTenantRole = kernelRoleLogic.getKernelRolesByName(KernelRoles.SUPER_ADMIN).get(0);
		
		OperatorRequest operatorRequest = createOperatorRequest(newOperatorName, passPhrase, subTenantRole.getId());
		
		UUID requestId = null;
		try {
			requestId = eventRequestLogic.addRequest(operatorRequest);
			Assert.assertNotNull("Event request id is null", requestId);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}
		
		//-- Switch back to MASTER Tenant --
		// and Approve operator request
		tenantContext.switchToMasterTenant();
		
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		kernelEventRequest.setStatus(EventRequestStatus.APPROVED);

		EventRequestModel eventRequestModel = null;

		try {
			eventRequestModel = eventRequestManager.convertToModel(kernelEventRequest);
		} catch (EventRequestException e) {
			fail("convertToModel should passed without exception");
		}
				
		String caPassPhrase = "123456";
		eventRequestManager.createOperator(eventRequestModel, caPassPhrase );
		
		// -- Switch to Sub Tenant and check that operator is created in it
		tenantContext.switchTenant(SUB_TENANT1_UUID);
		
		KernelX509Certificate subOperator = x509CertificateLogic.getOperatorCertificate(newOperatorName);
		
		assertNotNull("Operator is not created for Sub Tenant", subOperator);
		assertEquals("Invalid Tenant of Operator", SUB_TENANT1_UUID,  subOperator.getKsTid());
	}
	
	
	@Test
	public void testCreatedBundleForSubtenant() throws MalformedURLException, WrongArgumentException, EventRequestException, DatabaseDecryptionException {

		tenantContext.switchToMasterTenant();
		assertEquals("Unexpected tenant", "MASTER", tenantContext.getTenantId()); 
		
		//-- Switch to Sub Tenant --
		
		tenantContext.switchTenant(SUB_TENANT1_UUID);
		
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
		
		//-- Switch back to MASTER Tenant --
		// and Approve operator request
		tenantContext.switchToMasterTenant();
		
		KernelEventRequest kernelEventRequest = eventRequestLogic.getRequest(requestId);
		kernelEventRequest.setStatus(EventRequestStatus.APPROVED);

		EventRequestModel eventRequestModel = null;

		try {
			eventRequestModel = eventRequestManager.convertToModel(kernelEventRequest);
		} catch (EventRequestException e) {
			fail("convertToModel should passed without exception");
		}
		
		AsmInterface asm = asmInterface.get();
		
		String caPassPhrase = "123456";
		eventRequestManager.createBundle(eventRequestModel, caPassPhrase );
		
		// -- Switch to Sub Tenant and check that operator is created in it
		tenantContext.switchTenant(SUB_TENANT1_UUID);
		
		kernelEventRequest = eventRequestLogic.getRequest(requestId);

		char[] pwdChars = PassphraseInputProcessor.binaryToUTF8EncodedPassPhrase(caPassPhrase.getBytes());
		
		Object bundle = asm.generateAppConfigurationBundle(bundleRequest.getWebPortalSecureUrl(),
				bundleRequest.getSecureAsmUrl(), bundleRequest.getTrustStore(), pwdChars);
		
		assertNotNull("Operator is not created for Sub Tenant", bundle);
		kernelEventRequest = eventRequestLogic.getRequest(requestId);
		
		assertNotNull("Event Request Result is not updated", kernelEventRequest.getResult());
	}

	
	@Test
	public void testTwoSubtenantRequestAccess() throws KernelTenantException, RoleCertificateLogicException, EventRequestException, WrongArgumentException {

		tenantContext.switchToMasterTenant();
		assertEquals("Unexpected tenant", "MASTER", tenantContext.getTenantId()); 
		
		//-- Switch to Sub Tenant --
		String newOperatorT1Name = "SubTenant1Operator";
		String newOperatorT2Name = "SubTenant2Operator";
		String passPhrase = "123456";
		
		UUID requestIdT1 = null;		
		UUID requestIdT2 = null;
		
		// == Sub Tenant 1 ==
		tenantContext.switchTenant(SUB_TENANT1_UUID);
		KernelRole subTenantRole = kernelRoleLogic.getKernelRolesByName(KernelRoles.SUPER_ADMIN).get(0);
		OperatorRequest operatorT1Request = createOperatorRequest(newOperatorT1Name, passPhrase, subTenantRole.getId());
		try {
			requestIdT1 = eventRequestLogic.addRequest(operatorT1Request);
			Assert.assertNotNull("Event request id is null", requestIdT1);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}
		
		// == Sub Tenant 2 ==
		tenantContext.switchTenant(SUB_TENANT2_UUID);
		 subTenantRole = kernelRoleLogic.getKernelRolesByName(KernelRoles.SUPER_ADMIN).get(0);
		OperatorRequest operatorT2Request = createOperatorRequest(newOperatorT2Name, passPhrase, subTenantRole.getId());
		try {
			requestIdT2 = eventRequestLogic.addRequest(operatorT2Request);
			Assert.assertNotNull("Event request id is null", requestIdT2);
		} catch (EventRequestException ex) {
			fail("The request should have been added successfully");
		}
		
		//-- Switch back to MASTER Tenant --
		// and get operator requests
		tenantContext.switchToMasterTenant();
		

		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<>(LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, new FilterCollection<>(LogicalOperators.AND), userFilters);
		RangeResponse<KernelEventRequest> rangeResult = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);
		
		List<KernelEventRequest> kernelEventRequests = rangeResult.getValues();		
		assertNotNull(kernelEventRequests);
		assertEquals(2, kernelEventRequests.size());
		
		long countWaiting = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
		assertEquals(2, countWaiting);
		
		// == Sub Tenant 1 ==
		tenantContext.switchTenant(SUB_TENANT1_UUID);		
		rangeResult = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);

		assertNotNull(rangeResult.getValues());
		assertEquals(1, rangeResult.getValues().size());
		assertEquals(requestIdT1, rangeResult.getValues().get(0).getId());
		
		// == Sub Tenant 2 ==
		tenantContext.switchTenant(SUB_TENANT2_UUID);
		
		rangeResult = eventRequestLogic.getRequestsWithAssociations(cFilter, null, null);
		assertNotNull(rangeResult.getValues());
		assertEquals(1, rangeResult.getValues().size());
		assertEquals(requestIdT2, rangeResult.getValues().get(0).getId());
	}
	
	
	private OperatorRequest createOperatorRequest(String operatorName, String passPhrase, int roleId) {
		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName(operatorName);
		operatorRequest.setEmail(operatorName+"@email.com");
		operatorRequest.setPassword(passPhrase);
		operatorRequest.setRoleId(roleId);
		return operatorRequest;
	}

	private void validateDetails(List<EventRequestModel.KeyValue> expectedDetails, List<EventRequestModel.KeyValue> details){
		assertNotNull("details is null", details);
		assertEquals("size of details is different", expectedDetails.size(), details.size());
		for (int i = 0; i<expectedDetails.size(); i++) {
			assertEquals("Key is different", expectedDetails.get(i).getKey(), details.get(i).getKey());
			assertEquals("Value is different", expectedDetails.get(i).getValue(), details.get(i).getValue());
		}
	}

	private void validateConvertToModel(KernelEventRequest kernelEventRequest, String message) {
		try {
			eventRequestManager.convertToModel(kernelEventRequest);
			fail("Exception expected");
		} catch (EventRequestException ex) {
			assertEquals("Error code is wrong", EventRequestException.ErrorCode.GENERAL_ERROR, ex.getErrorCode());
			assertEquals("Error message is wrong", message, ex.getMessage());
		} catch (Exception ex) {
			fail("EventRequestException expected");
		}
	}

	private void cleanKernelEventRequests() {
		em.getTransaction().begin();
		em.createNativeQuery("delete from kernel_event_request").executeUpdate();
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

	private UUID addTenant(String tenantLoginId, boolean isDefaultTenant)
			throws KernelTenantException, CACreationLogicException, KernelTenantCertificateException,
			RolePermissionLogicException, TextResourceLogicException {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
		
		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(true);
		kernelTenant.setFullName(tenantLoginId);
		kernelTenant.setContactEmail("testEmail@test.my");
		kernelTenant.setContactPhone("123456789");
		kernelTenant.setDefaultTenant(isDefaultTenant);
		
		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName(tenantLoginId);
		operator.setOrganization("organization");
	    operator.setCountryCode("TR");
	    operator.setPassPhrase("123456");
	    operator.setConfirmPassPhrase("123456");
	    operator.setCaKeyStorePassphrase("123456");

	    TenantBaseModel tenant =  kernelTenantLogic.createTenantBase(kernelTenantOperator);
	   // UUID tenantUUID =  kernelTenantLogic.addTenant(kernelTenantOperator);
	    kernelTenant.setId(tenant.getTenantId());
	    return tenant.getTenantId();
    }
}