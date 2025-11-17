package com.kobil.ssms.kernel.logic.auditing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Date;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.MyTokenVerifier;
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
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

@RunWith(Arquillian.class)
public abstract class KernelAuditingStorageTaskAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, CommunicationManager.class, EntityTransactionInterceptor.class,
				InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
				KernelCommunicationLogic.class, KernelConfigLogic.class, KernelJunitTestAuditingLogic.class,
				KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
				LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
				MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
				TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
				X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class, KernelGroupLogic.class,
				KernelUserGroupLogic.class, KernelAuditingBuffer.class, SpanInformationLogicKernel.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class, IamConfigHolder.class, TokenVerifier.class };
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	private static boolean firstTest = true;

	private static KernelAuditingStorageTask storageTask;

	@Inject
	KernelAuditingBuffer kernelAuditingBuffer;

	@Inject
	EntityManager em;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			firstTest = false;

			storageTask = new KernelAuditingStorageTask();
			storageTask.init();

			kernelSettings.setAuditingsBufferSize(100);
			kernelSettings.setMaximumAuditingsToStoreAtOnce(10);
		}
	}

	@After
	public void cleanup() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelAuditing").executeUpdate();
		transaction.commit();

		int size = kernelAuditingBuffer.getSize();
		for (int i = 0; i <= size; i++) {
			kernelAuditingBuffer.getOne();
		}

	}
	
	@Test
	public void testBufferIsEmpty() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		storageTask.processStep();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, 1).isEmpty());
	}

	@Test
	public void testBufferIsNotFullEnough() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testBufferIsNotFullYet";
		int dummyAuditingsNumber = 5;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		storageTask.processStep();
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).isEmpty());

	}
	
	@Test
	public void testBufferIsNotFullEnough_ButTimeHasCome() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testBufferIsNotFullEnough_ButTimeHasCome";
		int dummyAuditingsNumber = 3;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		//simulate as if KernelAuditingStorageTask is waiting for a long time (now - 61 sec)
		ReflectionUtils.setPrivateField(storageTask, "waitingSince", (new Date().getTime() - kernelAuditingBuffer.getMaximumTimeToWaitForStorage() - 1000));

		storageTask.processStep();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", dummyAuditingsNumber,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}

	@Test
	public void testBufferIsFullEnough() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testBufferIsFullEnough";
		int dummyAuditingsNumber = 10;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		storageTask.processStep();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", dummyAuditingsNumber,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}
	
	@Test
	public void testBufferIsFullEnough_SeveralTransactions() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testBufferIsFullEnough_SeveralTransactions";
		int dummyAuditingsNumber = 50 + 3;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		storageTask.processStep();
		assertEquals("Incorrect buffer size", 3, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", 50,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, 50).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}

	@Test
	public void testShutDownBufferIsEmpty() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		storageTask.afterShutDown();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, 1).isEmpty());

	}

	@Test
	public void testShutDownBufferIsNotFullEnough() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testShutDownBufferIsNotFullEnough";
		int dummyAuditingsNumber = 8;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		storageTask.afterShutDown();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", dummyAuditingsNumber,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}
	
	@Test
	public void testShutDownBufferIsNotFullEnough_ButTimeHasCome() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testShutDownBufferIsNotFullEnough_ButTimeHasCome";
		int dummyAuditingsNumber = 3;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		//simulate as if KernelAuditingStorageTask is waiting for a long time (now - 61 sec)
		ReflectionUtils.setPrivateField(storageTask, "waitingSince", (new Date().getTime() - kernelAuditingBuffer.getMaximumTimeToWaitForStorage() - 1000));

		storageTask.afterShutDown();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", dummyAuditingsNumber,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}

	@Test
	public void testShutDownBufferIsFullEnough() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testShutDownBufferIsFullEnough";
		int dummyAuditingsNumber = 10;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		storageTask.afterShutDown();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", dummyAuditingsNumber,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}
	
	@Test
	public void testShutDownBufferIsFullEnough_SeveralTransactions() {
		
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());

		String batchId = "testShutDownBufferIsFullEnough_SeveralTransactions";
		int dummyAuditingsNumber = 70 + 4;

		populateBuffer(dummyAuditingsNumber, batchId);
		assertEquals("Incorrect buffer size", dummyAuditingsNumber, kernelAuditingBuffer.getSize());

		storageTask.afterShutDown();
		assertEquals("Incorrect buffer size", 0, kernelAuditingBuffer.getSize());
		assertEquals("Unexpected result of kernel auditings storage", dummyAuditingsNumber,
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).size());
		assertTrue("Unexpected result of kernel auditings storage",
				AuditingTestUtils.getLastAudits(em, dummyAuditingsNumber).stream()
						.allMatch(audit -> audit.getAuditDetails().equals(batchId)));

	}

	private void populateBuffer(int count, String batchId) {
		for (int i = 0; i < count; i++) {
			KernelAuditing kernelAuditing = new KernelAuditing();
			kernelAuditing.setAuditAction(1);
			kernelAuditing.setAuditModuleId(KernelModuleControl.ID);
			kernelAuditing.setAuditTimestamp(new Date());
			kernelAuditing.setAuditOperatorName("AuditOperatorName");
			kernelAuditing.setAuditDetails(batchId);
			kernelAuditing.setAuditSubject(1);
			kernelAuditing.setAuditSubjectId("AuditSubjectId");
			kernelAuditingBuffer.add(kernelAuditing);
		}
	}

}
