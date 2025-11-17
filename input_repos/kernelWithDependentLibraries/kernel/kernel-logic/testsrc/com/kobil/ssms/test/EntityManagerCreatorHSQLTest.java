package com.kobil.ssms.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Date;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.FakeLicenceService;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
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
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;

/**
 * Class creates a memory HSQL test data base and a kernel_user table, adding
 * one entry during the setUp. After the tests are done, the created table is
 * deleted. The tests use the EntityManagerCreator and the HSQL data base to
 * test the creation function of EntityManagerCreator by accessing the created
 * EntityManager and receive data from the HSQL data base.
 * 
 * @author Christian Valentin
 *
 */
@RunWith(Arquillian.class)
public class EntityManagerCreatorHSQLTest {

	private static final String HSQL_TEST_DATA_KERNEL_USER = "hsqlTestUser";

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar")
				.addClasses(addDependencies(EntityManagerHSQLProducer.class)).addAsManifestResource(
						new ByteArrayAsset(
								("<beans><interceptors><class>" + EntityTransactionInterceptor.class.getName()
										+ "</class></interceptors></beans>").getBytes()),
						ArchivePaths.create("beans.xml"));

	}

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityTransactionInterceptor.class, KernelAuditingLogic.class,
				KernelAuthorizationRequirements.class, KernelCommunicationLogicFake.class, FakeLicenceService.class,
				LicenceLogic.class, LocalConfigProvider.class, InformationManager.class, KernelConfigLogic.class,
				ModuleManager.class, MembershipLogic.class, KernelJunitTestAuditingLogic.class, KernelNodeLogic.class,
				KernelRoleLogic.class, KernelSettingsProducer.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, TransactionMethodStackProducer.class,
				UserManager.class, UserRoleMgtLogic.class, UserSession.class, X509CertificateLogic.class,
				UpdateLoginDate.class, TestTraceManager.class, TenantSessionContext.class, MasterTenant.class, 
				ReadonlyEntityManager.class, KernelTenantLogic.class, LocaleBean.class, KernelCVCertificateLogic.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Before
	public void setup() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();

		createDatabaseTable();

	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	@Inject
	EntityManager em;

	@Inject
	UserManager userManager;

	protected void createDatabaseTable() throws Exception {
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	/**
	 * tests the creation of an EntityManager and its connection to HSQL data
	 * base.
	 */
	@Test
	public void testEntityManagerCreatorWithHSQL() throws Exception {
		assertNotNull(em);

		String userId = userManager.addUser(HSQL_TEST_DATA_KERNEL_USER);

		// check base functionality of the emc

		// check for the existing test user
		KernelUser testUser = em.find(KernelUser.class, userId);
		assertNotNull(testUser);
		assertEquals(HSQL_TEST_DATA_KERNEL_USER, testUser.getUserLoginId());

		// check for a not existing user
		testUser = em.find(KernelUser.class, ("hsqlTestUser" + new Date().getTime()));
		assertNull(testUser);
	}

}
