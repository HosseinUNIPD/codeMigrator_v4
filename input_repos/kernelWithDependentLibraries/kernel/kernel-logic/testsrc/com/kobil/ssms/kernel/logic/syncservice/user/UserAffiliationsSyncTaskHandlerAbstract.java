package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;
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
import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListID;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations;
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
 * @author Tarana Desai
 *
 */
@RunWith(Arquillian.class)
public abstract class UserAffiliationsSyncTaskHandlerAbstract {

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
				UserAffiliationsSyncTaskHandler.class, UserSyncTaskHandler.class, SsmsTasksManager.class,
				AddressBookClient.class, SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class,
				SyncServiceUtils.class, CalculateConfigValue.class, TraceTestHandler.class,
				TestTraceManager.class, TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class,
				KernelTenantLogic.class, TenantContextMock.class, DefaultTenant.class, KernelCVCertificateLogic.class,
				IamSettingsProducer.class, IamLogin.class, IamDataManager.class, SsmsMonitorManager.class,
				EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}
	
	@Inject
	UserSyncTaskHandler userSyncTaskHandler;

	@Inject
	UserAffiliationsSyncTaskHandler userAffiliationsSyncTaskHandler;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	UserManager userManager;
	
	@Inject
	EntityManager em;

	private static final String TENANT_ID = "master";

	private static boolean firstTest = true;

	private String ssmsUserAffiliationsSyncTestUserId = null;

	@BeforeClass
	public static void setupClass() {
		 firstTest = true;
	}
	
	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			firstTest = false;
			Properties absV3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
			kernelSettings.setAddressBookUserName(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
			kernelSettings.setAddressBookPassword(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
			kernelSettings.setUrlsAddressBookServers(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
			kernelSettings.setAddressBookCertificateIgnore(true);
			kernelSettings.setAddressBookTimeoutConnect(20);
			ReflectionUtils.setPrivateStaticField(SettingsProducer.class, "mgtRunning", true);
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);
			em.getTransaction().begin();
			em.persist(SyncServiceTestUtils.createKobilRootCert());
			em.persist(SyncServiceTestUtils.createSSMSTestInstallationCACert());
			em.getTransaction().commit();
		}
		ssmsUserAffiliationsSyncTestUserId = null;
	}

	@After
	public void tearDown() throws SyncServiceException {
		cleanUpABS(ssmsUserAffiliationsSyncTestUserId);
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

	private void cleanUpABS(String userName) throws SyncServiceException {
		if (userName != null) {
			userSyncTaskHandler.deleteFromABS(new UserDataSyncTask(SsmsDataSyncAction.DELETE, SyncServiceUtils.getUniqueId(), TENANT_ID, userName));
		}
	}
	
	@Test
	public void putAtSsms() throws SyncServiceException, KernelUserException {
		
		ssmsUserAffiliationsSyncTestUserId = "put At Ssms /UserAffiliation\\_testUId";
		
		String taskId = SyncServiceUtils.getUniqueId();

		UserAffiliations affiliationData = new UserAffiliations();
		/**
		 * case : user not found
		 */
		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);
		affiliationData.setContactListsMember(members);
		
		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);
		affiliationData.setContactListsAccessor(accessors);

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, affiliationData);

		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.NOT_FOUND, e.getErrorCode());
		}	


		/**
		 * case : success
		 */
		UserData userData = new UserData();
		userData.setUserType("person");

		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, userData);

		userSyncTaskHandler.putAtSsms(userTask);

		KernelUser user = userManager.getUserByLoginId(ssmsUserAffiliationsSyncTestUserId);
		assertNotNull(user);
		assertEquals(ssmsUserAffiliationsSyncTestUserId, user.getUserLoginId());
		
		userAffiliationsSyncTaskHandler.putAtSsms(task);
		
		cleanUpSSMS(ssmsUserAffiliationsSyncTestUserId);
	}
	
	@Test
	public void putAtABS() throws SyncServiceException, KernelUserException, NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		
		ssmsUserAffiliationsSyncTestUserId = "put At ABS /UserAffiliation\\_testUId";
		
		String taskId = SyncServiceUtils.getUniqueId();

		UserAffiliations affiliationData = new UserAffiliations();
		/**
		 * case : success
		 */
		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);
		affiliationData.setContactListsMember(members);
		
		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);
		affiliationData.setContactListsAccessor(accessors);

		/**
		 * User not found
		 */
		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, affiliationData);
		AddressBookResponse response = userAffiliationsSyncTaskHandler.putAtABS(task);
		
		assertNotNull("Response is null", response);
		assertEquals("Expect User not found, but ABS Response :: " + response.getResponseStatus(), HttpServletResponse.SC_CONFLICT, response.getResponseStatus());

		/**
		 * SUCCESS
		 */
		// Add User
		UserData userData = new UserData();
		userData.setUserType("person");
		taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, userData);
		response = userSyncTaskHandler.putAtABS(userTask);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		// Add User Affiliations
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, affiliationData);
		userAffiliationsSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("User Affiliations synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
	}

	@Test
	public void deleteFromABS_UserNotFound() throws SyncServiceException {
		
		ssmsUserAffiliationsSyncTestUserId = "deleteFromABS__UserNotFound_UserAffiliation_testUId";
		
		String taskId = SyncServiceUtils.getUniqueId();
		
		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId);
		AddressBookResponse response = userAffiliationsSyncTaskHandler.deleteFromABS(task);
		
		assertNotNull("Response is null", response);
		assertEquals("Expect User not found, but ABS Response :: " + response.getResponseStatus(), HttpServletResponse.SC_NOT_FOUND, response.getResponseStatus());
	}
	
	@Test
	public void deleteFromABS_success() throws SyncServiceException {
		
		ssmsUserAffiliationsSyncTestUserId = "delete From ABS /UserAffiliation\\_testUId";

		// Add User
		UserData userData = new UserData();
		userData.setUserType("person");
		String taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, userData);
		AddressBookResponse response = userSyncTaskHandler.putAtABS(userTask);
		assertNotNull("Response is null", response);
		assertTrue("User synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		// Add User Affiliations
		taskId = SyncServiceUtils.getUniqueId();
		UserAffiliations affiliationData = new UserAffiliations();
		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);
		affiliationData.setContactListsMember(members);
		
		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);
		affiliationData.setContactListsAccessor(accessors);

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, affiliationData);
		userAffiliationsSyncTaskHandler.putAtABS(task);
		assertNotNull("Response is null", response);
		assertTrue("User Affiliations synchronization failed. ABS Response :: " + response.getResponseStatus(), response.getResponseStatus() == HttpServletResponse.SC_OK
				|| response.getResponseStatus() == HttpServletResponse.SC_CREATED
				|| response.getResponseStatus() == HttpServletResponse.SC_NO_CONTENT);
		
		
		// test delete Affiliations
		taskId = SyncServiceUtils.getUniqueId();
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId);
		userAffiliationsSyncTaskHandler.deleteFromABS(task);
		assertNotNull("Response is null", response);
		assertTrue("Deletion of User Affiliations synchronization failed. ABS Response :: " + response.getResponseStatus(), 
				response.getResponseStatus() >= 200 && response.getResponseStatus() <= 299);
	}
	
	@Test
	public void asynchAbs() throws SyncServiceException, KernelUserException {
		
		ssmsUserAffiliationsSyncTestUserId = "asynch Abs /UserAffiliation\\_testUId";
		
		String taskId = SyncServiceUtils.getUniqueId();

		UserAffiliations affiliationData = new UserAffiliations();

		// delete user if exist
		userSyncTaskHandler.asynchAbs(new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId));

		/**
		 * case : user not found
		 */
		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);
		affiliationData.setContactListsMember(members);
		
		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);
		affiliationData.setContactListsAccessor(accessors);

		UserAffiliationsSyncTask task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, affiliationData);

		boolean result = userAffiliationsSyncTaskHandler.asynchAbs(task);
		assertFalse(result);
		
		/**
		 * case : success
		 */
		UserData userData = new UserData();
		userData.setUserType("person");
		
		taskId = SyncServiceUtils.getUniqueId();
		UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId, userData);

		result = userSyncTaskHandler.asynchAbs(userTask);
		assertTrue(result);
		
		result = userAffiliationsSyncTaskHandler.asynchAbs(task);
		assertTrue(result);

		taskId = SyncServiceUtils.getUniqueId();
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId);
		
		result = userAffiliationsSyncTaskHandler.asynchAbs(task);
		assertTrue(result);
		
		taskId = SyncServiceUtils.getUniqueId();
		userTask = new UserDataSyncTask(SsmsDataSyncAction.DELETE, taskId, TENANT_ID, ssmsUserAffiliationsSyncTestUserId);
		result = userSyncTaskHandler.asynchAbs(userTask);
		assertTrue(result);
	}
}
