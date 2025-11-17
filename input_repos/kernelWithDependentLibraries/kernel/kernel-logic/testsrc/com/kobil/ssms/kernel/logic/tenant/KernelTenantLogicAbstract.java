package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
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
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.junit.Assert.fail;

@RunWith(Arquillian.class)
public abstract class KernelTenantLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, DatabaseEncryption.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelTenantLogic.class, X509CertificateLogic.class,
				KernelRoleLogic.class, TenantSessionContext.class, RolePermissionLogic.class, UserRoleMgtLogic.class,
				KernelJunitTestAuditingLogic.class, KernelCommunicationLogicFake.class, RolePermissionAssignment.class,
				KernelRoleLogic.class, RolePermissionLogic.class, UserSession.class,
				KernelAuthorizationRequirements.class, UpdateLoginDate.class, LocalConfigProvider.class,
				KernelSettingsProducer.class, RoleCertificateManager.class, UserManager.class, KernelConfigLogic.class,
				KernelNodeLogic.class, KernelAuditingLogic.class, TenantSessionContext.class, MasterTenant.class, 
				ReadonlyEntityManager.class, KernelCVCertificateLogic.class, LocaleBean.class,
				TenantManager.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, LicenceService.class, ModuleManager.class, LicenceLogic.class, EventRequestLogic.class,
				TestTraceManager.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private EntityManager em;

	@Inject
	KernelTenantLogic tenantLogic;
	
	@Inject
	MasterTenant masterTenant;

	@Inject
	TenantManager tenantManager;

	private KernelTenant defaultTenant = null;

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Before
	public void setUp() {
		defaultTenant = tenantLogic.getKernelTenants().get(0);
	}
	
	@After
	public void tearDown() throws Exception {
		deleteAllKernelTenantsExceptMaster();
		EntityManagerHelper.close(em);
	}

	@Test
	public void getKernelTenants_OnlyMaster() {
		assertTrue("Master is expected!", defaultTenant.isMaster());
	}

	@Test
	public void getKernelTenants_oneTenant() {
		KernelTenant expectedTenant = addTenant("getKernelTenants_oneTenant");
		List<KernelTenant> expectedList = new ArrayList<>();
		expectedList.add(defaultTenant);
		expectedList.add(expectedTenant);

		List<KernelTenant> actualList = tenantLogic.getKernelTenants();
		assertEquals("One tenant was added to DB.", expectedList.size(), actualList.size());
		//assertArrayEquals(actualList.toArray(), expectedList.toArray());
	}

	private KernelTenant addTenant(String tenantLoginId) {
		KernelTenant tenant = new KernelTenant();
		tenant.setTenantId(tenantLoginId);
		tenant.setFullName("myfullName");
		tenant.setContactEmail("myContactEmail");
		tenant.setContactPhone("myContactPhone");
		tenant.setCreateDate(new Date());
		tenant.setDeactivateDate(null);
		tenant.setShared(true);
		tenant.setStatus(TenantStatus.ACTIVE);

		em.getTransaction().begin();
		em.persist(tenant);
		em.getTransaction().commit();

		return tenant;
	}

	private void deleteAllKernelTenantsExceptMaster() {
		List<KernelTenant> actualList = tenantLogic.getKernelTenants();
		em.getTransaction().begin();
		for (KernelTenant tenant : actualList) {
			if (!tenant.isMaster())
				em.remove(tenant);
		}
		em.getTransaction().commit();
	}

	@Test
	public void getKernelTenants_twoTenant() {
		KernelTenant expectedTenant1 = addTenant("getKernelTenants_twoTenant1");
		KernelTenant expectedTenant2 = addTenant("getKernelTenants_twoTenant2s");
		List<KernelTenant> expectedtwoTenantList = new ArrayList<>();
		expectedtwoTenantList.add(defaultTenant);
		expectedtwoTenantList.add(expectedTenant1);
		expectedtwoTenantList.add(expectedTenant2);
		List<KernelTenant> actualList = tenantLogic.getKernelTenants();
		assertEquals("Two tenant was added to DB.", expectedtwoTenantList.size(), actualList.size());
		//assertArrayEquals(expectedtwoTenantList.toArray(), actualList.toArray());
	}

	@Test
	public void suspendTenant() throws KernelTenantException {

		UUID tenantId = null;

		try {
			tenantManager.suspendTenant(tenantId);
			fail("exception expected");
		} catch (KernelTenantException e) {
			assertEquals(KernelTenantException.ErrorCode.INVALID_TENANT_ID, e.getErrorCode());
		}
		tenantId = masterTenant.getMasterTenant().getId();
		try {
			tenantManager.suspendTenant(tenantId);
		} catch (KernelTenantException e) {
			fail();
		}
		try {
			tenantManager.suspendTenant(UUID.randomUUID());
			fail("exception expected");
		} catch (KernelTenantException e) {
			assertEquals(KernelTenantException.ErrorCode.INVALID_TENANT_ID, e.getErrorCode());
		}

		KernelTenant kernelTenant = addTenant("test");
		tenantManager.suspendTenant(kernelTenant.getId());
		assertTrue("tenant has to become suspended", kernelTenant.isSuspended());


	}

}
