package com.kobil.ssms.kernel.logic.jgroups;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.powermock.reflect.Whitebox;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.DateUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.test.ArquillianTestUtils;
import com.kobil.ssms.test.UnitTestUtils;

@RunWith(Arquillian.class)
public abstract class KernelCommunicationLogicIT {

	public static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive.addClasses(DatabaseEncryption.class, EntityTransactionInterceptor.class,
						TransactionMethodStackProducer.class, KernelTenantLogic.class, X509CertificateLogic.class,
						KernelRoleLogic.class, TenantSessionContext.class, RolePermissionLogic.class,
						UserRoleMgtLogic.class, KernelJunitTestAuditingLogic.class, KernelCommunicationLogicFake.class,
						RolePermissionAssignment.class, KernelRoleLogic.class, RolePermissionLogic.class,
						UserSession.class, KernelAuthorizationRequirements.class, UpdateLoginDate.class,
						LocalConfigProvider.class, KernelSettingsProducer.class, RoleCertificateManager.class,
						UserManager.class, KernelConfigLogic.class, KernelNodeLogic.class, KernelAuditingLogic.class,
						TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class,
						KernelCVCertificateLogic.class, LocaleBean.class, TenantManager.class, TenantContextMock.class,
						DefaultTenant.class, IamSettingsProducer.class, IamLogin.class, LicenceService.class,
						ModuleManager.class, LicenceLogic.class, EventRequestLogic.class, SettingsProducer.class)
				.addClasses(ArquillianTestUtils.KERNEL_DISTRIBUTED_TRACING_INJECTIONS);
	}

	@Inject
	KernelTenantLogic tenantLogic;

	@Inject
	LocalConfigProvider localConfigProvider;

	@Spy
	DefaultTenant spyDefaultTenantBean = new DefaultTenant();

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Before
	public void setUp() {
		tenantLogic.getKernelTenants().get(0);
	}

	@Test
	public void multiThreadingTest() throws NoSuchAlgorithmException, InterruptedException {

		Date startDate = new Date();
		System.out.println("Start time: " + DateUtils.formatDateTime(startDate));

		int numberOfThreads = 1000;

		ExecutorService service = Executors.newFixedThreadPool(10);
		CountDownLatch latch = new CountDownLatch(numberOfThreads);

		for (int i = 0; i < numberOfThreads; i++) {

			service.execute(() -> {
				Random rand = new Random();
				int randomNum = rand.nextInt((10 - 1) + 1) + 1;

				try {
					Thread.sleep(randomNum);
				} catch (InterruptedException e1) {
					e1.printStackTrace();
				}

				KernelCommunicationLogic kernelCommunicationLogic = new KernelCommunicationLogic();
				localConfigProvider = mock(LocalConfigProvider.class);
				kernelCommunicationLogic.setLocalConfigProvider(localConfigProvider);
				when(localConfigProvider.getLocalNodeID()).thenReturn("TestNode");
				kernelCommunicationLogic.init();

				SsmsNode ssmsNode = mock(SsmsNode.class);
				KernelCommunicationLogicAbstract.isActive(ssmsNode);

				UUID uuid = UUID.randomUUID();
				KernelTenant kernelTenant = new KernelTenant();
				kernelTenant.setId(uuid);
				kernelTenant.setDefaultTenant(false);

				KernelTenant currentDefaultKernelTenant = new KernelTenant();
				currentDefaultKernelTenant.setDefaultTenant(true);
				currentDefaultKernelTenant.setId(uuid);
				Whitebox.setInternalState(spyDefaultTenantBean, "tenant", currentDefaultKernelTenant);

				Mockito.verify(spyDefaultTenantBean, Mockito.never()).clearLocalCache();
				try {
					Mockito.verify(kernelCommunicationLogic, Mockito.never()).triggerEvict2ndCache(KernelTenant.class,
							kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID,
							KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
				} catch (LogicLayerException e) {
					fail("Failed with LogicLayerException: "+e.getMessage());
				}
				Mockito.verify(kernelCommunicationLogic, Mockito.never()).triggerDefaultTenantRefresh();
				kernelTenant.update2ndLayerCache();
				Mockito.verify(spyDefaultTenantBean).clearLocalCache();
				try {
					Mockito.verify(kernelCommunicationLogic).triggerEvict2ndCache(KernelTenant.class,
							kernelTenant.getId(), KernelTenant.QUERY_REGION_LOGIN_ID,
							KernelTenant.QUERY_REGION_MASTER_TENANT, KernelTenant.QUERY_REGION_DEFAULT_TENANT);
				} catch (LogicLayerException e) {
					fail("Failed with LogicLayerException: "+e.getMessage());
				}
				Mockito.verify(kernelCommunicationLogic).triggerDefaultTenantRefresh();

				latch.countDown();
			});
		}

		Date endDate = new Date();
		System.out.println("End time: " + DateUtils.formatDateTime(endDate));

		long diffInMillies = Math.abs(endDate.getTime() - startDate.getTime());

		System.out.println("Spend time: " + diffInMillies + " milliseconds.");
		System.out.println("Number Of Threads: " + numberOfThreads);
	}
}
