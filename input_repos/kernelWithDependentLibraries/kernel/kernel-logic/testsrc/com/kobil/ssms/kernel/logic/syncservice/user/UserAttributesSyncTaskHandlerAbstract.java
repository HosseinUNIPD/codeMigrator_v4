package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class UserAttributesSyncTaskHandlerAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class, SsmsTasksManager.class,
				TransactionMethodStackProducer.class, PermissionEscape.class, UserManager.class, KernelRoleLogic.class,
				RoleCertificateManager.class, RolePermissionLogic.class, RolePermissionAssignment.class,
				InformationManager.class, UserRoleMgtLogic.class, KernelAuditingLogic.class,
				LocaleBean.class, SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class,
				X509CertificateLogic.class, UserSyncTaskHandler.class, UserAttributesSyncTaskHandler.class, AddressBookClient.class,
				SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class, SyncServiceUtils.class,
				CalculateConfigValue.class, TenantSessionContext.class, MasterTenant.class, 
				ReadonlyEntityManager.class, TraceTestHandler.class, TestTraceManager.class, KernelTenantLogic.class, 
				TenantContextMock.class, DefaultTenant.class, KernelCVCertificateLogic.class, IamDataManager.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class, IamConfigHolder.class,
				TokenVerifier.class };
	}

	private static final String TENANT_ID = "MASTER";

	@Inject
	UserSyncTaskHandler userSyncTaskHandler;
	
	@Inject
	UserAttributesSyncTaskHandler userAttributesSyncTaskHandler;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	UserManager userManager;
	
	@Inject
	EntityManager em;
	
	private static boolean firstTest = true;

	private String ssmsUserAttributesSyncTestUserId = null;
	private String ssmsUserAttributesSyncTestUserId2 = null;

	@BeforeClass
    public static void setupClass() {
         firstTest = true;
     }
	
	@Before
	public void setUp() throws Exception {
		SettingsProducer.setMgtRunning(true);

		if (firstTest) {
			firstTest = false;
			
			Properties absV3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
			kernelSettings.setAddressBookUserName(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
			kernelSettings.setAddressBookPassword(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
			kernelSettings.setUrlsAddressBookServers(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
			kernelSettings.setAddressBookCertificateIgnore(true);
			kernelSettings.setAddressBookTimeoutConnect(20);
			kernelSettings.setAddressBookTimeoutRead(20);
			ReflectionUtils.setPrivateStaticField(SettingsProducer.class, "mgtRunning", true);
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);
			em.getTransaction().begin();
			em.persist(SyncServiceTestUtils.createKobilRootCert());
			em.persist(SyncServiceTestUtils.createSSMSTestInstallationCACert());
			em.getTransaction().commit();
		}
		ssmsUserAttributesSyncTestUserId = null;
		ssmsUserAttributesSyncTestUserId2 = null;
	}

	@After
	public void tearDown() throws SyncServiceException {
		cleanUpABS(ssmsUserAttributesSyncTestUserId);
		cleanUpABS(ssmsUserAttributesSyncTestUserId2);
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	private void cleanUpSSMS(String userLoginId) throws KernelUserException {

		KernelUser user = userManager.getUserByLoginId(userLoginId);
		assertNotNull(user);
		assertEquals(userLoginId, user.getUserLoginId());
		
		em.getTransaction().begin();
		em.remove(user);
		em.getTransaction().commit();
	}
	
	private void cleanUpABS(String userLoginId) throws SyncServiceException {
		if (userLoginId != null) {
			userSyncTaskHandler.deleteFromABS(new UserDataSyncTask(SsmsDataSyncAction.DELETE, SyncServiceUtils.getUniqueId(), TENANT_ID, userLoginId));
		}
	}
	
	@Test
	public void putAtSsms() throws SyncServiceException, KernelUserException {
		
		String ssmsUserAttributesSyncTestUserId = "put At Ssms /UserAttributes\\_testUId";

		String taskId = SyncServiceUtils.getUniqueId();
		Map<String, String> attributeData = new HashMap<>();

		/**
		 * case : user not found
		 */
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("phone", "0123456789");

		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static", attributeData);

		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.NOT_FOUND, e.getErrorCode());
		}	

		/**
		 * case : success
		 */
		UserData userData = new UserData();
		userData.setUserType("person");

		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, userData);

		userSyncTaskHandler.putAtSsms(userTask);

		KernelUser user = userManager.getUserByLoginId(ssmsUserAttributesSyncTestUserId);
		assertNotNull(user);
		assertEquals(ssmsUserAttributesSyncTestUserId, user.getUserLoginId());
		
		userAttributesSyncTaskHandler.putAtSsms(task);
		
		cleanUpSSMS(ssmsUserAttributesSyncTestUserId);
	}
	
	@Test
	public void putAtABS() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException, SyncServiceException {
		ssmsUserAttributesSyncTestUserId = "put At ABS /UserAttributes\\_testUId_1";
		ssmsUserAttributesSyncTestUserId2 = "put At ABS /UserAttributes\\_testUId_2";

		String taskId = SyncServiceUtils.getUniqueId();
		Map<String, String> attributeData = new HashMap<>();
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("phone", "0123456789");
		
		/**
		 * User not found
		 */
		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static", attributeData);
		AddressBookResponse response = userAttributesSyncTaskHandler.putAtABS(task);
		
		assertNotNull("Response is null", response);
		assertEquals("Expect User not found, but ABS Response :: " + response.getResponseStatus(), HttpServletResponse.SC_CONFLICT, response.getResponseStatus());

		/**
		 * SUCCESS
		 */
		UserData userData = new UserData();
		userData.setUserType("person");
		taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, userData);
		response = userSyncTaskHandler.putAtABS(userTask);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		taskId = SyncServiceUtils.getUniqueId();
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static", attributeData);
		response = userAttributesSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("User Attributes synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		/**
		 * SUCCESS USER WITH ATTRIBUTES
		 */
		userData = new UserData();
		userData.setUserType("person");
		userData.setStaticAttributes(attributeData);
		taskId = SyncServiceUtils.getUniqueId();
		userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId2, userData);
		response = userSyncTaskHandler.putAtABS(userTask);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
	}
	
	@Test
	public void deleteFromSsms_userNotFound() {
		String ssmsUserAttributesSyncTestUserId = "deleteFromSSMS_userNotFound_UserAttributes_testUId";

		String taskId = SyncServiceUtils.getUniqueId();
		
		/**
		 * User not found in SSMS
		 */
		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static");
		try {
			userAttributesSyncTaskHandler.deleteFromSsms(task);
		} catch (SyncServiceException ex) {
			assertEquals(SyncServiceResultCodes.NOT_FOUND, ex.getErrorCode());
		}
	}
	
	@Test
	public void deleteFromABS_userNotFound() throws SyncServiceException {
		
		String ssmsUserAttributesSyncTestUserId = "deleteFromABS_userNotFound_UserAttributes_testUId";

		String taskId = SyncServiceUtils.getUniqueId();
		
		/**
		 * User not found
		 */
		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static");
		AddressBookResponse response = userAttributesSyncTaskHandler.deleteFromABS(task);
		
		assertNotNull("Response is null", response);
		assertEquals("Expect User not found, but ABS Response :: " + response.getResponseStatus(), HttpServletResponse.SC_NOT_FOUND, response.getResponseStatus());
	}	
	
	@Test
	public void deleteFromABS_success() throws SyncServiceException {
		
		ssmsUserAttributesSyncTestUserId = "delete From ABS /UserAttributes\\_testUId_1";
		ssmsUserAttributesSyncTestUserId2 = "delete From ABS /UserAttributes\\_testUId_2";
		
		UserData userData = new UserData();
		userData.setUserType("person");
		String taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, userData);
		AddressBookResponse response = userSyncTaskHandler.putAtABS(userTask);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		taskId = SyncServiceUtils.getUniqueId();
		
		Map<String, String> attributeData = new HashMap<>();
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("phone", "0123456789");
		
		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static", attributeData);
		response = userAttributesSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("User Attributes synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		// test delete Attributes
		task = new UserAttributesSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId, "static");
		response = userAttributesSyncTaskHandler.deleteFromABS(task);
		assertNotNull("Response is null", response);
		assertTrue("Deletion of User Attributes synchronization failed. ABS Response :: " + response.getResponseStatus(), 
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);
		
		// test adding user with attributes
		userData = new UserData();
		userData.setUserType("person");
		userData.setStaticAttributes(attributeData);
		
		taskId = SyncServiceUtils.getUniqueId();
		userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId2, userData);
		response = userSyncTaskHandler.putAtABS(userTask);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		// test delete attributes
		task = new UserAttributesSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAttributesSyncTestUserId2, "static");
		response = userAttributesSyncTaskHandler.deleteFromABS(task);
		assertNotNull("Response is null", response);
		assertTrue("Deletion of User Attributes synchronization failed. ABS Response :: " + response.getResponseStatus(), 
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);
	}
	
	@Test
	public void asynchAbs() throws SyncServiceException, NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		ssmsUserAttributesSyncTestUserId = "asynch Abs /UserAttributes\\_testUId";

		String taskId = SyncServiceUtils.getUniqueId();
		Map<String, String> attributeData = new HashMap<>();

		// delete user if exist
		userSyncTaskHandler.asynchAbs(new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", ssmsUserAttributesSyncTestUserId));

		/**
		 * case : user not found
		 */
		attributeData.put("firstName", "test");
		attributeData.put("lastName", "user");
		attributeData.put("phone", "0123456789");

		UserAttributesSyncTask task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", ssmsUserAttributesSyncTestUserId, "static", attributeData);

		boolean result = userAttributesSyncTaskHandler.asynchAbs(task);
		assertFalse(result);
		
		/**
		 * case : success
		 */
		UserData userData = new UserData();
		userData.setUserType("person");
		
		taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", ssmsUserAttributesSyncTestUserId, userData);

		result = userSyncTaskHandler.asynchAbs(userTask);
		assertTrue(result);
		
		result = userAttributesSyncTaskHandler.asynchAbs(task);
		assertTrue(result);
		
		taskId = SyncServiceUtils.getUniqueId();
		task = new UserAttributesSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", ssmsUserAttributesSyncTestUserId, "static");

		result = userAttributesSyncTaskHandler.asynchAbs(task);
		assertTrue(result);
		
		taskId = SyncServiceUtils.getUniqueId();
		userTask = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", ssmsUserAttributesSyncTestUserId);
		
		result = userSyncTaskHandler.asynchAbs(userTask);
		assertTrue(result);
	}
}
