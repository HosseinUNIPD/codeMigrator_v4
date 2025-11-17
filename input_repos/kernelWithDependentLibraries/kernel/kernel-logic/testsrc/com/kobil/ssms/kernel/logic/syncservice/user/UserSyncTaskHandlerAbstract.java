package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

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

import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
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
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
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
public abstract class UserSyncTaskHandlerAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
				TransactionMethodStackProducer.class, PermissionEscape.class, UserManager.class, KernelRoleLogic.class,
				RoleCertificateManager.class, RolePermissionLogic.class, RolePermissionAssignment.class,
				InformationManager.class, UserRoleMgtLogic.class, KernelAuditingLogic.class, LocaleBean.class,
				SsmsAudit.class, ITTestAuditingLogic.class, UpdateLoginDate.class, X509CertificateLogic.class,
				UserSyncTaskHandler.class, AddressBookClient.class, SsmsTasksManager.class,
				SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class, SyncServiceUtils.class,
				CalculateConfigValue.class, TenantSessionContext.class, MasterTenant.class,
				ReadonlyEntityManager.class, TraceTestHandler.class, TestTraceManager.class,
				KernelTenantLogic.class, SpanInformationLogicKernel.class, KernelCVCertificateLogic.class,
				TenantContextMock.class, DefaultTenant.class, MasterTenant.class, IamSettingsProducer.class, IamLogin.class, 
				SsmsMonitorManager.class, EventRequestLogic.class, IamDataManager.class, KernelGroupLogic.class,
				KernelUserGroupLogic.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	UserSyncTaskHandler userSyncTaskHandler;

	@Inject
	UserManager userManager;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	EntityManager em;

	private static final String TENANT_ID = "kobil";

	private String ssmsUserSyncTestUserId = null;

	private static boolean firstTest = true;
	
	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@BeforeClass
    public static void setupClass() {
         firstTest = true;
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			firstTest = false;

			SettingsProducer.setMgtRunning(true);

			Properties absV3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
			kernelSettings.setAddressBookUserName(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
			kernelSettings.setAddressBookPassword(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
			kernelSettings.setUrlsAddressBookServers(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
			kernelSettings.setAddressBookCertificateIgnore(true);
			kernelSettings.setAddressBookTimeoutConnect(20);
			kernelSettings.setAddressBookTimeoutRead(20);
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);
			em.getTransaction().begin();
			em.persist(SyncServiceTestUtils.createKobilRootCert());
			em.persist(SyncServiceTestUtils.createSSMSTestInstallationCACert());
			em.getTransaction().commit();
		}
		ssmsUserSyncTestUserId = null;
	}

	@After
	public void tearDown() throws SyncServiceException {
		cleanUpABS(ssmsUserSyncTestUserId);
		EntityManagerHelper.close(em);
	}

	private void cleanUpABS(String userLoginId) throws SyncServiceException {
		if (userLoginId != null) {
			userSyncTaskHandler.deleteFromABS(new UserDataSyncTask(SsmsDataSyncAction.DELETE, SyncServiceUtils.getUniqueId(), TENANT_ID, userLoginId));
		}
	}

	@Test
	public void testPutAtSsms() throws SyncServiceException, KernelUserException {
		
		String ssmsUserSyncTestUserId = "Put At SSMS User~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";

		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.putAtSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, null, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, "", null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is empty
		 */
		UserData userData = new UserData();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : success
		 */

		userData.setUserType("person");

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);

		userSyncTaskHandler.putAtSsms(task);

		KernelUser user = userManager.getUserByLoginId(ssmsUserSyncTestUserId);
		assertNotNull(user);
		assertEquals(ssmsUserSyncTestUserId, user.getUserLoginId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				ssmsUserSyncTestUserId,
				ssmsUserSyncTestUserId,
				KernelModuleControl.ID);
	}

	@Test
	public void testDeleteFromSsms() throws SyncServiceException, KernelUserException {

		String ssmsUserSyncTestUserId = "Delete From SSMS User~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";
		
		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.deleteFromSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, null, null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, "", null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : success
		 */
		UserData userData = new UserData();
		userData.setUserType("person");

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);

		userSyncTaskHandler.putAtSsms(task);

		// check SSMS
		KernelUser user = userManager.getUserByLoginId(ssmsUserSyncTestUserId);
		assertNotNull(user);
		assertEquals(ssmsUserSyncTestUserId, user.getUserLoginId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				ssmsUserSyncTestUserId,
				ssmsUserSyncTestUserId,
				KernelModuleControl.ID);

		task = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserSyncTestUserId, null);
		
		userSyncTaskHandler.deleteFromSsms(task);

		// check SSMS after deletion
		user = userManager.getUserByLoginId(ssmsUserSyncTestUserId);
		assertNull(user);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				ssmsUserSyncTestUserId,
				ssmsUserSyncTestUserId,
				KernelModuleControl.ID);
	}

	@Test
	public void testPutAtABS() throws SyncServiceException, NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		
		ssmsUserSyncTestUserId = "Put at ABS User~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";

		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.putAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, null, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, "", null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : userData is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is empty
		 */
		UserData userData = new UserData();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		/**
		 * SUCCESS
		 */
		userData.setUserType("person");
		Map<String, String> attributeData = new HashMap<>();
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("email", "user@kobil.com");
		attributeData.put("phone", "0123456789");
		userData.setStaticAttributes(attributeData);
		
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);
		AddressBookResponse response = userSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
	}
	
	@Test
	public void testDeleteFromABS() throws SyncServiceException, SecurityException, IllegalArgumentException {
		
		ssmsUserSyncTestUserId = "Delete From ABS User~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";

		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.deleteFromABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, null, null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, "", null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : User not found
		 */
		
		taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserSyncTestUserId);
		
		AddressBookResponse response = userSyncTaskHandler.deleteFromABS(userTask);
		
		assertNotNull("Response is null", response);
		assertEquals("Expect User not found, but ABS Response :: " + response.getResponseStatus(), HttpServletResponse.SC_NOT_FOUND, response.getResponseStatus());

		/**
		 * SUCCESS
		 */
		UserData userData = new UserData();
		userData.setUserType("person");
		
		Map<String, String> attributeData = new HashMap<>();
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("email", "user@kobil.com");
		attributeData.put("phone", "0123456789");
		userData.setStaticAttributes(attributeData);
		
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);
		response = userSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		//delete user
		taskId = SyncServiceUtils.getUniqueId();
		userTask = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserSyncTestUserId);
		
		response = userSyncTaskHandler.deleteFromABS(userTask);
		
		assertNotNull("Response is null", response);
		assertTrue("User deletion failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
	}
	
	@Test
	public void testAsyncAbs() throws SyncServiceException, NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		ssmsUserSyncTestUserId = "Async Abs User~`'!@\"#$%^&*?(),.;:-_=+\\|/<>{}[ ]";

		UserData userData = new UserData();
		String taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask task;
		
		/**
		 * case : put success
		 */
		userData.setUserType("person");
		
		Map<String, String> attributeData = new HashMap<>();
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("email", "user@kobil.com");
		attributeData.put("phone", "0123456789");
		userData.setStaticAttributes(attributeData);

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);

		boolean result = userSyncTaskHandler.asynchAbs(task);
		assertTrue(result);

		taskId = SyncServiceUtils.getUniqueId();
		task = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserSyncTestUserId, userData);

		result = userSyncTaskHandler.asynchAbs(task);
		assertTrue(result);
	}
}
