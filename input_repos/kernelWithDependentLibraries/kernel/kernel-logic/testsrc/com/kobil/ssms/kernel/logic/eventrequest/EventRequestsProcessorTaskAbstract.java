package com.kobil.ssms.kernel.logic.eventrequest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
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
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelAuditing;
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
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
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
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class EventRequestsProcessorTaskAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, DatabaseEncryption.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelTenantLogic.class, X509CertificateLogic.class,
				KernelRoleLogic.class, TenantSessionContext.class, RolePermissionLogic.class, UserRoleMgtLogic.class,
				KernelAuditingLogic.class, ITTestAuditingLogic.class, KernelCommunicationLogicFake.class,
				RolePermissionAssignment.class, KernelRoleLogic.class, RolePermissionLogic.class, UserSession.class,
				KernelAuthorizationRequirements.class, UpdateLoginDate.class, LocalConfigProvider.class,
				KernelSettingsProducer.class, RoleCertificateManager.class, UserManager.class, KernelConfigLogic.class,
				KernelNodeLogic.class, TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class,
				KernelCVCertificateLogic.class, LocaleBean.class, TenantManager.class, TenantContextMock.class,
				DefaultTenant.class, IamSettingsProducer.class, IamLogin.class, EventRequestLogic.class,
				SpanInformationLogicKernel.class, TraceTestHandler.class, TestTraceManager.class, LicenceService.class,
				ModuleManager.class, IamDataManager.class, LicenceLogic.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@Inject
	private EntityManager em;

	@Inject
	UserSession userSession;

	@Inject
	KernelTenantLogic kernelTenantLogic;

	@Inject
	EventRequestLogic eventRequestLogic;

	private static boolean firstRun = true;
	private static final String TESTDATA_FOLDER = "testdata/certificatemanagement/";
	private static final String SUPER_ADMIN_PW = "SuperAdminPw";

	private static KernelX509Certificate superadmin_kernel;
	private static KernelX509Certificate second_superadmin_kernel;
	private static UUID SUB_TENANT_UUID;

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

			SUB_TENANT_UUID = addTenant("EventRequestsProcessorTask", false);

		}
		cleanKernelEventRequests();

	}

	@Test
	public void runTask_success() throws EventRequestException, WrongArgumentException, InterruptedException {
		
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
		
		EventRequestsProcessorTask eventRequestsProcessorTask = new EventRequestsProcessorTask();
		eventRequestsProcessorTask.run();
		
		Thread.sleep(2000);
		
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.EXPIRED, eventRequestLogic.getRequest(eventsOld.get(0)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.REJECTED_EXPIRED, eventRequestLogic.getRequest(eventsOld.get(1)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.APPROVED, eventRequestLogic.getRequest(eventsOld.get(2)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.EXPIRED, eventRequestLogic.getRequest(eventsOld.get(3)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.REJECTED_EXPIRED, eventRequestLogic.getRequest(eventsOld.get(4)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.WAITING, eventRequestLogic.getRequest(eventsRecent.get(0)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.REJECTED, eventRequestLogic.getRequest(eventsRecent.get(1)).getStatus());
		assertEquals("Incorrect status of kernel event request", EventRequestStatus.APPROVED, eventRequestLogic.getRequest(eventsRecent.get(2)).getStatus());
		
		List<KernelAuditing> expiredAudits = AuditingTestUtils.getLastAudits(em, 2);
		for(KernelAuditing auditing : expiredAudits) {
			if(auditing.getAuditDetails().contains(eventsOld.get(0).toString())) {
				AuditingTestUtils.verifyAuditDirectly(auditing, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSMODIFY,
						EventRequestType.OPERATOR_REQUEST.name(),
						String.format("Event request[ID=%s,TYPE=%s] was marked as %s.", eventsOld.get(0).toString(),
								EventRequestType.OPERATOR_REQUEST.name(), EventRequestStatus.EXPIRED.name()),
						KernelModuleControl.ID);
			} else if(auditing.getAuditDetails().contains(eventsOld.get(1).toString())) {
				AuditingTestUtils.verifyAuditDirectly(auditing, KernelAuditingSubject.SSMSEVENTREQUEST, KernelAuditingAction.SSMSMODIFY,
						EventRequestType.OPERATOR_REQUEST.name(),
						String.format("Event request[ID=%s,TYPE=%s] was marked as %s.", eventsOld.get(1).toString(),
								EventRequestType.OPERATOR_REQUEST.name(), EventRequestStatus.REJECTED_EXPIRED.name()),
						KernelModuleControl.ID);
			} else {
				fail("Incorrect auditing");
			}
		}
		
	}

	private void cleanKernelEventRequests() {
		em.getTransaction().begin();
		em.createQuery("delete from KernelEventRequest").executeUpdate();
		em.getTransaction().commit();
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, CertificateStates state) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf.generateCertificate(
				new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/", certFilename)));

		PKCS12 p12 = null;
		if (p12Filename != null) {
			p12 = new PKCS12(new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/", p12Filename)));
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

		UUID uuid = kernelTenantLogic.addTenant(kernelTenantOperator);
		kernelTenant.setId(uuid);
		return uuid;
	}

}
