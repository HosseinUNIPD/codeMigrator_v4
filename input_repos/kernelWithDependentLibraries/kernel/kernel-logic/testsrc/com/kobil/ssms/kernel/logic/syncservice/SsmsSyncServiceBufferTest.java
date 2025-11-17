package com.kobil.ssms.kernel.logic.syncservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.Properties;

import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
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
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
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
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.user.UserDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.ABSSyncUnitTestUtils;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * 
 * @author Tarana Desai
 *
 */

@RunWith(Arquillian.class)
public class SsmsSyncServiceBufferTest {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
				TransactionMethodStackProducer.class, PermissionEscape.class, UserManager.class, KernelRoleLogic.class,
				RoleCertificateManager.class, RolePermissionLogic.class, RolePermissionAssignment.class,
				InformationManager.class, UserRoleMgtLogic.class, KernelAuditingLogic.class, LocaleBean.class,
				SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class, X509CertificateLogic.class,
				SsmsSyncServiceBuffer.class, SyncServiceUtils.class, SyncServicesMonitor.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar")
				.addClasses(addDependencies(EntityManagerHSQLProducer.class)).addAsManifestResource(
						new ByteArrayAsset(
								("<beans><interceptors><class>" + EntityTransactionInterceptor.class.getName()
										+ "</class></interceptors></beans>").getBytes()),
						ArchivePaths.create("beans.xml"));
	}

	@Inject
	SsmsSyncServiceBuffer ssmsSyncServiceBuffer;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	private SyncServicesMonitor syncServicesMonitor;
	
	private static final String tenantId = "master";

	@Before
	public void setUp() throws Exception {
		Properties absv3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
		kernelSettings.setAddressBookUserName(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
		kernelSettings.setAddressBookPassword(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
		kernelSettings.setUrlsAddressBookServers(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
		kernelSettings.setAddressBookTaskAcceptCount(3);		
		kernelSettings.setAddressBookCertificateIgnore(true);
		kernelSettings.setAddressBookTimeoutConnect(20);
		kernelSettings.setAddressBookTimeoutRead(20);
		ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);
		
		ssmsSyncServiceBuffer.initSyncServiceBuffer();
	}

	@BeforeClass
	public static void setUpEnvironment() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
		SettingsProducer.setMgtRunning(true);
	}
	
	class TestTaskProducer implements Runnable {

		private SsmsSyncServiceBuffer testBuffer;

		public TestTaskProducer(SsmsSyncServiceBuffer ssmsSyncServiceBuffer) {
			this.testBuffer = ssmsSyncServiceBuffer;
		}

		@Override
		public void run() {

			WeldRequestContext requestContext = null;
			WeldSessionContext sessionContext = null;

			int counter = 1;

			try {
				requestContext = WeldContextUtils.activateRequestContext();
				sessionContext = WeldContextUtils.activateSessionContext();

				while (counter <= 3) {

					Thread.sleep(500);

					UserData userData = new UserData();
					userData.setUserType("person");

					UserDataSyncTask task1 = new UserDataSyncTask(SsmsDataSyncAction.PUT, String.valueOf(counter),
							tenantId, "user" + counter, userData);

					testBuffer.enqueueTask(task1);

					counter++;
				}
				
			} catch (Exception e) {
				
				throw new RuntimeException(e);
				
			} finally {
				try {
					WeldContextUtils.deactivateRequestContext(requestContext);
				} finally {
					WeldContextUtils.deactivateSessionContext(sessionContext);
				}
			}
		}
	}

	@Test
	public void testEnqueueTask() throws SyncServiceException {

		long totalRequestUnillNow = syncServicesMonitor.getTotalNoOfPutUserRequest();
		
		UserData userData = new UserData();
		userData.setUserType("person");

		UserDataSyncTask task1 = new UserDataSyncTask(SsmsDataSyncAction.PUT, "1", tenantId, "user1", userData);
		ssmsSyncServiceBuffer.enqueueTask(task1);

		assertEquals(syncServicesMonitor.getTotalNoOfPutUserRequest(), ++totalRequestUnillNow);

		UserDataSyncTask task2 = new UserDataSyncTask(SsmsDataSyncAction.PUT, "2", tenantId, "user2", userData);
		ssmsSyncServiceBuffer.enqueueTask(task2);

		assertEquals(syncServicesMonitor.getTotalNoOfPutUserRequest(), ++totalRequestUnillNow);

		UserDataSyncTask task3 = new UserDataSyncTask(SsmsDataSyncAction.PUT, "3", tenantId, "user3", userData);
		ssmsSyncServiceBuffer.enqueueTask(task3);

		assertEquals(syncServicesMonitor.getTotalNoOfPutUserRequest(), ++totalRequestUnillNow);

		UserDataSyncTask task4 = new UserDataSyncTask(SsmsDataSyncAction.PUT, "4", tenantId, "user4", userData);
		try {
			ssmsSyncServiceBuffer.enqueueTask(task4);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.SERVICE_UNAVAILABLE, e.getErrorCode());
			assertEquals(syncServicesMonitor.getTotalNoOfRequestRejectedDueToHighLoad(), 1);
		}

		assertEquals(syncServicesMonitor.getTotalNoOfPutUserRequest(), totalRequestUnillNow);

		ssmsSyncServiceBuffer.getTask();

		ssmsSyncServiceBuffer.enqueueTask(task4);

		assertEquals(syncServicesMonitor.getTotalNoOfPutUserRequest(), ++totalRequestUnillNow);

		ssmsSyncServiceBuffer.getTask();

		UserDataSyncTask task5 = new UserDataSyncTask(SsmsDataSyncAction.PUT, "5", tenantId, "user5", userData);
		ssmsSyncServiceBuffer.enqueueTask(task5);

		assertEquals(syncServicesMonitor.getTotalNoOfPutUserRequest(), ++totalRequestUnillNow);
	}

	@Test
	public void testGetTask() throws InterruptedException {
		Thread testThread = new Thread(new TestTaskProducer(ssmsSyncServiceBuffer));
		testThread.start();
		
		Thread.sleep(500);

		SsmsDataSyncTask<?,?> task1 = ssmsSyncServiceBuffer.getTask();
		assertNotNull(task1);
		assertEquals(String.valueOf(1), task1.getTaskId());

		SsmsDataSyncTask<?,?> task2 = ssmsSyncServiceBuffer.getTask();
		assertNotNull(task2);
		assertEquals(String.valueOf(2), task2.getTaskId());

		SsmsDataSyncTask<?,?> task3 = ssmsSyncServiceBuffer.getTask();
		assertNotNull(task3);
		assertEquals(String.valueOf(3), task3.getTaskId());
	}

//	@SessionScoped
//	public static class FakeTenantContext extends TenantContext {
//
//		@Inject
//		MasterTenant masterTenant;
//		/**
//		 * 
//		 */
//		private static final long serialVersionUID = 1L;
//		
//		@Override
//		public String getCurrentTenant() {
//			return masterTenant.getMasterTenant();
//		}		
//	}
//	
//	@ApplicationScoped
//	public static class FakeMasterTenant extends MasterTenant{
//		/**
//		 * 
//		 */
//		private static final long serialVersionUID = 1L;
//		
//		private UUID masterTenantUuid;
//		
//		@PostConstruct
//		@Override
//		public void init() {
//			masterTenantUuid = new UUID(0l,0l);
//		}
//
//		@Override
//		public String getMasterTenant() {
//			return masterTenantUuid.toString();
//		}
//		
//	}
}
