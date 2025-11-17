package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelAuditing_;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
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
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import org.junit.*;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.*;

import static org.junit.Assert.*;

public abstract class TenantContextAbstract {
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, CommunicationManager.class, EntityTransactionInterceptor.class,
				InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
				KernelCommunicationLogic.class, KernelConfigLogic.class, KernelJunitTestAuditingLogic.class,
				KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
				LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
				MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
				TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
				X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}


	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	KernelTenantLogic kernelTenantLogic;

	@Inject
	EntityManager em;

	private static KernelTenant subTenant;

	private static boolean firstTest = true;

	@BeforeClass
	public static void setupClass() {
		firstTest = true;
	}
	
	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			firstTest = false;

			EntityTransaction transaction = em.getTransaction();
			transaction.begin();

			subTenant = KernelTenantTestHelper.createSubTenant();
			em.persist(subTenant);

			em.flush();
			transaction.commit();
		}
	}

	@After
	public void tearDown() throws KernelTenantException {
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void getCurrentTenant_success() throws KernelTenantException {

		assertEquals("currentTenant must be MasterTenant",
				tenantCtx.getKsTenantId(), masterTenant.getKsTenantId());

		tenantCtx.initTenantByKsTenantId(subTenant.getId());

		assertNotEquals("currentTenant must NOT be MasterTenant",
				tenantCtx.getKsTenantId(), masterTenant.getKsTenantId());

		assertEquals("currentTenant must be subTenant",
				subTenant.getId(), tenantCtx.getKsTenantId());

		assertEquals("currentTenant must be subTenant",
				subTenant.getTenantId(), tenantCtx.getTenantId());
	}

	@Test
	public void setMasterTenantAsCurrent() throws KernelTenantException {
		tenantCtx.initTenantByKsTenantId(subTenant.getId());

		assertEquals("currentTenant MUST be subTenant",
				subTenant.getId(), tenantCtx.getKsTenantId());

		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());

		assertEquals("currentTenant MUST be masterTenant",
				masterTenant.getKsTenantId(), tenantCtx.getKsTenantId());
	}

	@Test
	public void initTenant_tenantIdBlank_noDefaultTenant() throws KernelTenantException {
		assertEquals("currentTenant must be Master", tenantCtx.getKsTenantId(), masterTenant.getKsTenantId());

		KernelTenant masterTenantEntity = null;
		try {
			masterTenantEntity = kernelTenantLogic.getKernelTenantByKsTenantId(masterTenant.getKsTenantId());
		} catch (KernelTenantException e) {
			fail("Fail retrieving masterTenant");
		}

		try {
			em.getTransaction().begin();
			masterTenantEntity.setDefaultTenant(false);
			em.merge(masterTenantEntity);
			em.flush();
			em.getTransaction().commit();
	
			String blankStr = "  ";
			try {
				tenantCtx.initTenantByTenantLoginId(blankStr);
				fail("Blank tenantId must not accepted by SSMS");
			} catch (KernelTenantRuntimeException e) {
				assertEquals(DefaultTenant.MSG_DEFAULT_TENANT_NOT_FOUND, e.getMessage());
			}
		} finally {
			em.getTransaction().begin();
			masterTenantEntity.setDefaultTenant(true);
			em.merge(masterTenantEntity);
			em.flush();
			em.getTransaction().commit();
		}
	}

	@Test
	public void initTenat_tenantIdBlank_defaultTenantExist() {
		assertEquals("currentTenant must be Master", tenantCtx.getKsTenantId(), masterTenant.getKsTenantId());

		KernelTenant masterTenantEntity = null;
		try {
			masterTenantEntity = kernelTenantLogic.getKernelTenantByKsTenantId(masterTenant.getKsTenantId());
		} catch (KernelTenantException e) {
			fail("Fail retrieving masterTenant");
		}

		// Here, considering masterTenant is default tenant.
		String blankStr = "  ";
		try {
			tenantCtx.initTenantByTenantLoginId(blankStr);
		} catch (KernelTenantException e) {
			fail("There must NOT be exception");
		}

		assertEquals("currentTenant must be defaultTenant", tenantCtx.getKsTenantId(), masterTenantEntity.getId());
	}


	@Test
	public void enableFilter_withRequestScopeEm() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		KernelAuditing dummyAuditing = createDummyAuditEntity();
		em.persist(dummyAuditing);
		em.flush();
		transaction.commit();

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Integer> cQuery = cb.createQuery(Integer.class);
		Root<KernelAuditing> root = cQuery.from(KernelAuditing.class);
		cQuery.select(root.get(KernelAuditing_.auditAction));
		cQuery.where(cb.equal(root.get(KernelAuditing_.auditOperatorName), dummyAuditing.getAuditOperatorName()));


		UUID randomUUID = UUID.randomUUID();
		kernelTenantLogic.enableFilter(randomUUID);
		List<Integer> resultList = em.createQuery(cQuery).getResultList();
		assertTrue("random filter value must NOT find entity", resultList.isEmpty());

		kernelTenantLogic.enableFilter(masterTenant.getKsTenantId());
		resultList = em.createQuery(cQuery).getResultList();
		assertFalse("masterTenant filter value must find entity", resultList.isEmpty());
	}

	@Test
	public void getCurrentTenantLoginId() throws KernelTenantException {

		// set subTenant as current tenant.
		tenantCtx.initTenantByKsTenantId(subTenant.getId());

		assertEquals("currentTenant LoginId must be subTenant' LoginId",
				subTenant.getTenantId(), tenantCtx.getTenantId());
	}

	private KernelAuditing createDummyAuditEntity() {
		KernelAuditing auditing = new KernelAuditing();
		auditing.setAuditAction(1);
		auditing.setAuditModuleId(KernelModuleControl.ID);
		auditing.setAuditTimestamp(new Date());
		auditing.setAuditOperatorName("ssms_operator");
		auditing.setAuditSubject(1);
		return auditing;
	}

	@Test
	public void executeExecFuncTest() throws Exception {
		UUID tenantIdBefore = tenantCtx.getKsTenantId();
		Assert.assertNotNull(tenantIdBefore);

		UUID subTenantId = subTenant.getId();
		Assert.assertNotNull(subTenantId);

		Integer arg1 = new Integer(2);
		Integer operationResult = tenantCtx.execute(subTenantId, () -> {
			return arg1 * 10;
		});

		assertNotNull(operationResult);
		assertEquals(arg1.intValue() * 10, operationResult.intValue() );

		UUID tenantIdAfter = tenantCtx.getKsTenantId();
		assertNotNull(tenantIdAfter);
		assertEquals( tenantIdBefore, tenantIdAfter );
	}

	@Test
	public void executeExecVoidTest() throws Exception {
		UUID tenantIdBefore = tenantCtx.getKsTenantId();
		Assert.assertNotNull(tenantIdBefore);

		UUID subTenantId = subTenant.getId();
		Assert.assertNotNull(subTenantId);

		tenantCtx.execute(subTenantId, () -> {
			System.out.println("INNER METHOD");
		});

		UUID tenantIdAfter = tenantCtx.getKsTenantId();
		assertNotNull(tenantIdAfter);
		assertEquals( tenantIdBefore, tenantIdAfter );
	}

	@Test
	public void execOrThrow_String_Test() throws KernelTenantException {
		UUID tenantIdBefore = tenantCtx.getKsTenantId();
		Assert.assertNotNull(tenantIdBefore);

		UUID subTenantId = subTenant.getId();
		Assert.assertNotNull(subTenantId);

		Optional<String> result = tenantCtx.execOrThrow(UUID.randomUUID(), (uuid) ->{
			return String.format("VALUE_FROM_FUNCTION : %s", uuid.toString() );
		}, () -> {
			return "DEFAULT_VALUE";
		}, KernelTenantException.class, true);

		Assert.assertNotNull(result);
		Assert.assertTrue(result.isPresent());
	}

	@Test
	public void execOrThrow_String_Suppress_Exception_Test() throws KernelTenantException {
		UUID tenantIdBefore = tenantCtx.getKsTenantId();
		Assert.assertNotNull(tenantIdBefore);

		UUID subTenantId = subTenant.getId();
		Assert.assertNotNull(subTenantId);

		String default_value = "DEFAULT_VALUE";

		Optional<String> result = tenantCtx.execOrThrow(UUID.randomUUID(), (uuid) ->{
			// GENERATE EXCEPTION
			int i = 5 / 0;

			return String.format("VALUE_FROM_FUNCTION : %s", uuid.toString() );
		}, () -> {
			return default_value;
		}, KernelTenantException.class, true);

		Assert.assertNotNull(result);
		Assert.assertTrue(result.isPresent());

		assertEquals( default_value, result.get() );
	}

	@Test
	public void execOrThrow_String_Catch_Exception_Test() {
		UUID tenantIdBefore = tenantCtx.getKsTenantId();
		Assert.assertNotNull(tenantIdBefore);

		UUID subTenantId = subTenant.getId();
		Assert.assertNotNull(subTenantId);

		String default_value = "DEFAULT_VALUE";

		Optional<String> result = null;

		try {
			result = tenantCtx.execOrThrow(UUID.randomUUID(), (uuid) ->{
				// GENERATE EXCEPTION
				int i = 5 / 0;

				return String.format("VALUE_FROM_FUNCTION : %s", uuid.toString() );
			}, () -> {
				return default_value;
			}, KernelTenantException.class);
		} catch (KernelTenantException e) {
			Assert.assertNotNull(e);
			Assert.assertNull(result);
		}
	}

	@Test
	public void execOrThrow_List_Integer_Test() throws KernelTenantException {
		UUID tenantIdBefore = tenantCtx.getKsTenantId();
		Assert.assertNotNull(tenantIdBefore);

		UUID subTenantId = subTenant.getId();
		Assert.assertNotNull(subTenantId);

		Optional<List<Integer>> result = tenantCtx.execOrThrow(UUID.randomUUID(), (uuid) ->{
			List<Integer> data = new ArrayList<>();
			data.add(10);
			data.add(20);
			data.add(30);
			data.add(40);

			return data;
		}, () -> {
			return new ArrayList<Integer>();
		}, KernelTenantException.class, true);

		Assert.assertNotNull(result);
		Assert.assertTrue(result.isPresent());
		Assert.assertEquals(4, result.get().size());
	}
}
