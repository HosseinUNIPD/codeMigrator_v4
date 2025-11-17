package com.kobil.ssms.kernel.logic.syncservice.list;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.servlet.http.HttpServletResponse;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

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
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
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
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListData;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.user.SyncServiceTestUtils;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.ABSSyncUnitTestUtils;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * 
 * @author Tarana Desai
 *
 */
@RunWith(Arquillian.class)
public abstract class ListDataSyncTaskAbstract {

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
				X509CertificateLogic.class, ListDataSyncTaskHandler.class, SsmsTasksManager.class,
				AddressBookClient.class, SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class,
				SyncServiceUtils.class, CalculateConfigValue.class, TraceTestHandler.class, 
				TestTraceManager.class, MasterTenant.class, ReadonlyEntityManager.class, 
				KernelTenantLogic.class, TenantContextMock.class, DefaultTenant.class, KernelCVCertificateLogic.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, IamDataManager.class, KernelUserGroupLogic.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	ListDataSyncTaskHandler listDataSyncTaskHandler;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	AddressBookClient addressBookClient;

	@Inject
	EntityManager em;
	
	@Inject
	TenantContext tenantContext;
	
	private static final String TENANT_ID = "MASTER";
	
	private static boolean firstTest = true;

	@BeforeClass
    public static void setupClass() {
        firstTest = true;
    }
	
	@Before
	public void setUp() throws Exception {
		tenantContext.initTenantByTenantLoginId(TENANT_ID);
		if (firstTest == true) {
			firstTest = false;
			
			Properties absv3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
			kernelSettings.setAddressBookUserName(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
			kernelSettings.setAddressBookPassword(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
			kernelSettings.setUrlsAddressBookServers(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
			kernelSettings.setAddressBookCertificateIgnore(true);
			kernelSettings.setAddressBookTimeoutConnect(20);
			ReflectionUtils.setPrivateStaticField(SettingsProducer.class, "mgtRunning", true);
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);

			em.getTransaction().begin();
			em.persist(SyncServiceTestUtils.createKobilRootCert());
			em.persist(SyncServiceTestUtils.createSSMSTestInstallationCACert());
			em.getTransaction().commit();
		}
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Test
	public void putAtABS() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException, SyncServiceException {
		
		String SSMS_LIST_SYNC_TEST_ID = "Put At ABS List~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";
		
		/**
		 * case : success
		 */
		ListData listData = new ListData();
		listData.setCategory("contact");
		listData.setType("static");
		Map<String, String> listAttributes = new HashMap<String, String>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
		listData.setAttributes(listAttributes);

		String taskId = SyncServiceUtils.getUniqueId();
		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", SSMS_LIST_SYNC_TEST_ID, listData);
		
		AddressBookResponse response = listDataSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("List synchronization failed. ABS Response :: " + response.getResponseStatus(),
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);
		
		// Clean up ABS
		taskId = SyncServiceUtils.getUniqueId();
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", SSMS_LIST_SYNC_TEST_ID);
		
		response = listDataSyncTaskHandler.deleteFromABS(task);
		assertNotNull("Response is null", response);
		assertTrue("List synchronization failed. ABS Response :: " + response.getResponseStatus(),
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);
	}
	
	@Test
	public void deleteFromABS() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException, SyncServiceException {
		
		String SSMS_LIST_SYNC_TEST_ID = "Delete From ABS List~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";
		
		/**
		 * List not found
		 */
		String taskId = SyncServiceUtils.getUniqueId();
		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", SSMS_LIST_SYNC_TEST_ID);
		AddressBookResponse response = listDataSyncTaskHandler.deleteFromABS(task);
		assertNotNull("Response is null", response);
		assertTrue("List synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_NOT_FOUND);
		
		/**
		 * case : success
		 */
		ListData listData = new ListData();
		listData.setCategory("contact");
		listData.setType("static");
		Map<String, String> listAttributes = new HashMap<String, String>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
		listData.setAttributes(listAttributes);
		
		taskId = SyncServiceUtils.getUniqueId();
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", SSMS_LIST_SYNC_TEST_ID, listData);
		
		response = listDataSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("List synchronization failed. ABS Response :: " + response.getResponseStatus(), 
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);
		
		taskId = SyncServiceUtils.getUniqueId();
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", SSMS_LIST_SYNC_TEST_ID);
		
		response = listDataSyncTaskHandler.deleteFromABS(task);
		assertNotNull("Response is null", response);
		assertTrue("Deletion of List synchronization failed. ABS Response :: " + response.getResponseStatus(), 
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);				
	}
	
	@Test
	public void asynchAbs() throws SyncServiceException, KernelUserException {
		
		String SSMS_LIST_SYNC_TEST_ID = "Asynch Abs List~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";

		/**
		 * case : success
		 */
		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("contact");
		Map<String, String> listAttributes = new HashMap<String, String>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
		listData.setAttributes(listAttributes);

		String taskId = SyncServiceUtils.getUniqueId();
		ListDataSyncTask task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", SSMS_LIST_SYNC_TEST_ID, listData);

		boolean result = listDataSyncTaskHandler.asynchAbs(task);
		assertTrue(result);
		
		taskId = SyncServiceUtils.getUniqueId();
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", SSMS_LIST_SYNC_TEST_ID, listData);
		
		result = listDataSyncTaskHandler.asynchAbs(task);
		assertTrue(result);	
	}
}
