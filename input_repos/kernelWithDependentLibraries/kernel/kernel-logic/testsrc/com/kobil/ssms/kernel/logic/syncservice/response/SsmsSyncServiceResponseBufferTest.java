package com.kobil.ssms.kernel.logic.syncservice.response;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Properties;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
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
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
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
public class SsmsSyncServiceResponseBufferTest {
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
				TransactionMethodStackProducer.class, PermissionEscape.class, UserManager.class, KernelRoleLogic.class,
				RoleCertificateManager.class, RolePermissionLogic.class, RolePermissionAssignment.class,
				InformationManager.class, UserRoleMgtLogic.class, KernelAuditingLogic.class,
				LocaleBean.class, SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class,
				X509CertificateLogic.class, SsmsSyncServiceResponseBuffer.class, SyncServiceUtils.class,
				SyncServicesMonitor.class, TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, 
				KernelTenantLogic.class, KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, TestTraceManager.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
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
	SsmsSyncServiceResponseBuffer responseBuffer;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	SyncServicesMonitor syncServicesMonitor;
	
	@Inject
	EntityManager entityManager;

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
		
		responseBuffer.initSyncServiceResponseBuffer();
	}

	@BeforeClass
	public static void setUpEnvironment() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setMgtRunning(true);
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);		
	}

	class TestResponseProducer implements Runnable {

		private SsmsSyncServiceResponseBuffer testResponseBuffer;

		public TestResponseProducer(SsmsSyncServiceResponseBuffer testResponseBuffer) {
			this.testResponseBuffer = testResponseBuffer;
		}

		@Override
		public void run() {

			int counter = 1;

			try {
				while (counter <= 3) {

					Thread.sleep(500);

					SyncServiceResponse response = new SyncServiceResponse(String.valueOf(counter), "PutUser",
							"user" + counter, SyncServiceResultCodes.OK, null);

					testResponseBuffer.enqueueResponse(response);

					counter++;
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}

	class TestResponseConsumer implements Runnable {

		private SsmsSyncServiceResponseBuffer testResponseBuffer;

		public TestResponseConsumer(SsmsSyncServiceResponseBuffer testResponseBuffer) {
			this.testResponseBuffer = testResponseBuffer;
		}

		@Override
		public void run() {

			int counter = 1;

			try {
				while (counter <= 3) {

					Thread.sleep(500);

					testResponseBuffer.getNextResponse();

					counter++;
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}

	@Test
	public void testEnqueueResponse() throws SyncServiceException {
		
		SyncServiceResponse response1 = new SyncServiceResponse(String.valueOf(1), "PutUser",
				"user1", SyncServiceResultCodes.OK, null);

		responseBuffer.enqueueResponse(response1);
		

		SyncServiceResponse response2 = new SyncServiceResponse(String.valueOf(2), "PutUser",
				"user2", SyncServiceResultCodes.OK, null);

		responseBuffer.enqueueResponse(response2);

		SyncServiceResponse response3 = new SyncServiceResponse(String.valueOf(3), "PutUser",
				"user3", SyncServiceResultCodes.OK, null);

		responseBuffer.enqueueResponse(response3);
		
		SyncServiceResponse response1FromBuffer = responseBuffer.getNextResponse();
		assertNotNull(response1FromBuffer);
		assertEquals(response1.getTaskId(), response1FromBuffer.getTaskId());
		assertEquals(response1.toString(), response1FromBuffer.toString());
		
		SyncServiceResponse response2FromBuffer = responseBuffer.getNextResponse();
		assertNotNull(response2FromBuffer);
		assertEquals(response2.getTaskId(), response2FromBuffer.getTaskId());
		assertEquals(response2.toString(), response2FromBuffer.toString());

		
		SyncServiceResponse response3FromBuffer = responseBuffer.getNextResponse();
		assertNotNull(response3FromBuffer);
		assertEquals(response3.getTaskId(), response3FromBuffer.getTaskId());
		assertEquals(response3.toString(), response3FromBuffer.toString());
	}
}
