package com.kobil.ssms.kernel.presentation.rest.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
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
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.consumer.SsmsSyncServiceProcessor;
import com.kobil.ssms.kernel.logic.syncservice.consumer.ThreadedBufferProcessor;
import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListMembersSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.RestErrorResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
import com.kobil.ssms.kernel.logic.syncservice.user.SyncServiceTestUtils;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAffiliationsSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAttributesSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSyncTaskHandler;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.rest.KernelRestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.RestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.UserResponse;
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.list.ListData;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;
import com.kobil.ssms.test.ABSSyncUnitTestUtils;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * @author Tarana Desai / Joachim Frank
 */
@RunWith(Arquillian.class)
public abstract class KernelUserRestServicesAbstract {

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
				X509CertificateLogic.class, UserSyncTaskHandler.class, AddressBookClient.class, SsmsTasksManager.class,
				SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class, SyncServiceUtils.class,
				RestServicesHelper.class, SyncServiceRegister.class, SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class,
				SsmsSyncServiceProvider.class, CalculateConfigValue.class, ThreadedBufferProcessor.class,
				SsmsSyncServiceProcessor.class, UserAttributesSyncTaskHandler.class, UserAffiliationsSyncTaskHandler.class,
				UserAffiliations.class, ListDataSyncTaskHandler.class, ListMembersSyncTaskHandler.class, KernelUserRestServices.class,
				KernelListRestServices.class, TraceTestHandler.class, TestTraceManager.class, TenantSessionContext.class,
				MasterTenant.class, KernelTenantLogic.class,
				ReadonlyEntityManager.class, TenantContextMock.class, DefaultTenant.class, KernelCVCertificateLogic.class,
				IamSettingsProducer.class, IamLogin.class, IamDataManager.class, SsmsMonitorManager.class,
				EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	KernelUserRestServices kernelUserRestServices;

	@Inject
	KernelListRestServices kernelListRestServices;

	@Inject
	UserSyncTaskHandler userSyncTaskHandler;

	@Inject
	UserManager userManager;

	@Inject
	EntityManager em;

	@Inject
	TenantContext tenantCtx;

	private static boolean firstTest = true;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	private static final int SYNC_RESPONSE_WAIT_TIME_SHORT = 2000;

	private static String urlAddressBookServer;

	private static final String TENANT_ID = KernelRestServicesHelper.TENANT_ID;

	private static final String LIST_ID = "listKernelUserRestTracing /1\\";
	private static final String USER_ID = "userKernelUserRestTracing /1\\";

	private static final String ASSERT_INCORRECT_STATUS = KernelRestServicesHelper.ASSERT_INCORRECT_STATUS;
	private static final String ASSERT_WRONG_CATEGORY = "Wrong category";
	private static final String ASSERT_WRONG_TYPE = "Wrong type";
	private static final String ASSERT_WRONG_LISTID = "Wrong listId";
	private static final String ASSERT_WRONG_TENANT_LOGIN_ID = KernelRestServicesHelper.ASSERT_WRONG_TENANT_LOGIN_ID;
	private static final String ASSERT_WRONG_USERID = KernelRestServicesHelper.ASSERT_WRONG_USERID;
	private static final String ASSERT_WRONG_USERTYPE = KernelRestServicesHelper.ASSERT_WRONG_USERTYPE;

	public static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setMgtRunning(true);
	}

	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			tenantCtx.initTenantByTenantLoginId(TENANT_ID);
			firstTest = false;

			WeldRequestContext requestContext = null;
			WeldSessionContext sessionContext = null;

			try {
				requestContext = WeldContextUtils.activateRequestContext();
				sessionContext = WeldContextUtils.activateSessionContext();

				em.getTransaction().begin();
				em.persist(SyncServiceTestUtils.createKobilRootCert());
				em.persist(SyncServiceTestUtils.createSSMSTestInstallationCACert());
				em.getTransaction().commit();
			} finally {
				try {
					WeldContextUtils.deactivateRequestContext(requestContext);
				} finally {
					WeldContextUtils.deactivateSessionContext(sessionContext);
				}
			}

			Properties absv3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
			kernelSettings.setAddressBookUserName(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
			kernelSettings.setAddressBookPassword(absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
			urlAddressBookServer = absv3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS);
			kernelSettings.setUrlsAddressBookServers(urlAddressBookServer);
			kernelSettings.setAddressBookCertificateIgnore(true);
			kernelSettings.setAddressBookTimeoutConnect(20);
			kernelSettings.setAddressBookTimeoutRead(20);

			SsmsSyncServiceProviderInterface syncServiceProvider = CDIUtils
					.getReference(SsmsSyncServiceProviderInterface.class);
			syncServiceProvider.onModuleStart();

		}
		kernelSettings.setUrlsAddressBookServers(urlAddressBookServer);
		kernelSettings.setAddressBookTaskAcceptCount(50000);
		kernelSettings.setAddressBookTimeoutConnect(20);
		kernelSettings.setAddressBookTimeoutRead(20);
		ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 20000);
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	@Test
	public void getUser_AbsSyncNotEnabled() {
		kernelSettings.setUrlsAddressBookServers(null);

		try {
			kernelUserRestServices.getUser(TENANT_ID, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR,
					"AddressBook Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab.");
		}
	}

	@Test
	public void getUser_UserNotFoundInAbs() {
		String userLoginId = "unknownUser";

		Response response = kernelUserRestServices.getUser(TENANT_ID, userLoginId);
        KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getUser, tenantId=" + TENANT_ID + ", resourceId=unknownUser");
	}

	@Test
	public void getUser_Success() throws Exception {
        String userLoginId = "getUser_Success";
        createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

		try {
        	Response response = kernelUserRestServices.getUser(TENANT_ID, userLoginId);
            assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
            UserResponse checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserResponse.class);
            assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, checkingResult.getUser().getEcoId());
            assertEquals(ASSERT_WRONG_USERID, userLoginId, checkingResult.getUser().getUserId());
            assertEquals(ASSERT_WRONG_USERTYPE, "person", checkingResult.getUserType());
            assertNull("No static attributes expected", checkingResult.getStaticAttributes());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void getUser_Success_WithAttributes() throws Exception {
		String userLoginId = "getUser_Success_WithAttributes";

		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", userLoginId, "user@kobil.com", "0123456789");
        createUserInSsmsAndAbs(TENANT_ID, userLoginId, attributes);

		try {
			Response response = kernelUserRestServices.getUser(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			UserResponse checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserResponse.class);
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, checkingResult.getUser().getEcoId());
			assertEquals(ASSERT_WRONG_USERID, userLoginId, checkingResult.getUser().getUserId());
			assertEquals(ASSERT_WRONG_USERTYPE, "person", checkingResult.getUserType());
			assertEquals("Wrong static attributes", attributes, checkingResult.getStaticAttributes());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void getUserAffiliations_UserNotFound() {
		Response response = kernelUserRestServices.getUserAffiliations(TENANT_ID, "unknownUser");
		KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getUser Affiliations, tenantId=" + TENANT_ID + ", resourceId=unknownUser");
	}

	@Test
	public void getUserAffiliations_UserAffiliationsNotFound() throws Exception {
		String userLoginId = "getUserAffiliations_UserAffiliationsNotFound";
		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);

			UserAffiliations checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertEquals("Number of contactListsMember is wrong", 0, checkingResult.getContactListsMember().size());
			assertEquals("Number of contactListsAccessor is wrong", 0, checkingResult.getContactListsAccessor().size());
			assertEquals("Number of chatGroupsMember is wrong", 0, checkingResult.getChatGroupsMember().size());
			assertEquals("Number of broadcastListsMember is wrong", 0, checkingResult.getBroadcastListsMember().size());
			assertEquals("Number of broadcastListsSender is wrong", 0, checkingResult.getBroadcastListsSender().size());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void getUserAffiliations_Success() throws Exception {
    	String userLoginId = "getUserAffiliations_Success";
		UserAffiliations affiliations = KernelRestServicesHelper.setupUserAffiliationsWithContactListsMembersAndContactListsAccessors("KOBIL1", "9b197e00-7bbd-4df9-a674-1c90992f15d5");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId, affiliations);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());

			response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());

			UserAffiliations checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, checkingResult.getContactListsMember().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, checkingResult.getContactListsAccessor().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_LISTID, affiliations.getContactListsMember().get(0).getListId(),
					checkingResult.getContactListsMember().get(0).getListId());
			assertEquals(ASSERT_WRONG_LISTID, affiliations.getContactListsAccessor().get(0).getListId(),
					checkingResult.getContactListsAccessor().get(0).getListId());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void getUserAttributes_UserNotFound() {
		String userLoginId = "unknownUser";
		String attributeType = "static";

		Response response = kernelUserRestServices.getUserAttributes(TENANT_ID, userLoginId, attributeType);
		KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getUser Attributes, tenantId=" + TENANT_ID + ", resourceId=unknownUser");
	}

	@Test
	public void getUserAttributes_AttributesNotFound() throws Exception {
		String userLoginId = "getUserAttributes_AttributesNotFound";
		String attributeType = "static";

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.getUserAttributes(TENANT_ID, userLoginId, attributeType);
			KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        			"SyncTaskProcess error, ABSv3 data not found: method=getUser Attributes, tenantId=" + TENANT_ID + ", resourceId=getUserAttributes_AttributesNotFound");
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	@SuppressWarnings("unchecked")
	public void getUserAttributes_Success() throws Exception {
		String userLoginId = "getUserAttributes_Success";
		String attributeType = "static";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", "user@kobil.com", "0123456789");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, attributes);

			Response response = kernelUserRestServices.getUserAttributes(TENANT_ID, userLoginId, attributeType);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			Map<String, Object> checkingResult = new ObjectMapper().readValue((String) response.getEntity(), HashMap.class);
			checkingResult.forEach((key, value) -> assertEquals(attributes.get(key), value));
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void getUserLists_UserNotFound() throws Exception {
		String userLoginId = "unknownUser";

		Response response = kernelUserRestServices.getUserLists(TENANT_ID, userLoginId);
		KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getList, tenantId=" + TENANT_ID + ", resourceId=unknownUser");
	}

	@Test
	public void getUserLists_Success() throws Exception {
		String userLoginId = "getUserLists_Success";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", "user@kobil.com", "0123456789");
		attributes.put("displayName", "Eco Chat");
		String listCategory = "chat";
		String listDataType = "static";

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, attributes);

			ListData listData = new ListData();
			listData.setType(listDataType);
			listData.setCategory(listCategory);
			listData.setAttributes(attributes);
			Response response = kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());

			UserID userID = new UserID(userLoginId, TENANT_ID);
			List<UserID> memberData = new ArrayList<>();
			memberData.add(userID);
			response = kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, memberData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());

			ListID listID = new ListID("KOBIL1", LIST_ID);
			UserAffiliations userAffiliations = new UserAffiliations();
	        List<ListID> testChatGroupMembers = new ArrayList<>();
	        testChatGroupMembers.add(listID);
	        userAffiliations.setChatGroupsMember(testChatGroupMembers);
			response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId, userAffiliations);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());

			response = kernelUserRestServices.getUserLists(TENANT_ID, userLoginId);
	        assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			List<HashMap<String, Object>> checkingResult = new ObjectMapper().readValue((String) response.getEntity(), ArrayList.class);
			assertEquals("The number of user lists is different", 1, checkingResult.size());
			HashMap<String, Object> maps = checkingResult.get(0);
			assertEquals("Wrong numbers of map keys", 4, maps.size());
			HashMap<String, Object> listMap = (HashMap<String, Object>) maps.get("list");
			assertEquals(ASSERT_WRONG_CATEGORY, listCategory, maps.get("category"));
			assertEquals(ASSERT_WRONG_TYPE, listDataType, maps.get("type"));
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, listMap.get("ecoId"));
			assertEquals(ASSERT_WRONG_LISTID, LIST_ID, listMap.get("listId"));
			HashMap<String, Object> attributesOut = (HashMap<String, Object>) maps.get("attributes");
			attributesOut.forEach((key, value) -> assertEquals(attributes.get(key), value));
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addOrOverwriteUser_success_Add_UserDoesNotExist() throws Exception {
		String userLoginId = "addOrOverwriteUser_success_Add_UserDoesNotExist";
		UserData userData = KernelRestServicesHelper.setupUserData();
		Map<String, String> attributes = new HashMap<>();
		attributes.put("firstName", "test");
		attributes.put("lastName", "user");
		userData.setStaticAttributes(attributes);

		validateUserDoesNotExistInSsmsAndABS(userLoginId);

		try {
			Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			validateUserExistsInSsmsAndABS(userLoginId, attributes);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addOrOverwriteUser_success_Add_UserExistsInSsms() throws Exception {
		String userLoginId = "addOrOverwriteUser_success_Add_UserExistsInSsms";
		UserData userData = KernelRestServicesHelper.setupUserData();
		Map<String, String> attributes = new HashMap<>();
		attributes.put("firstName", "test");
		attributes.put("lastName", "user");
		userData.setStaticAttributes(attributes);

		String userId = userManager.addUser(userLoginId);
		assertNotNull("User could not be created in SSMS", userId);

		try {
			Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			validateUserExistsInSsmsAndABS(userLoginId, attributes);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addOrOverwriteUser_success_Add_WithAttributes() throws Exception {
		String userLoginId = "addOrOverwriteUser_success_Add_WithAttributes";

		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test+", "user", "user@kobil.com", "0123456789");
		UserData userData = KernelRestServicesHelper.setupUserDataWithAttributes(attributes);

		try {
			Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			validateUserExistsInSsmsAndABS(userLoginId, attributes);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addOrOverwriteUser_success_Overwrite() throws Exception {
		String userLoginId = "addOrOverwriteUser_success_Overwrite";
 		UserData userData = KernelRestServicesHelper.setupUserData();

		try {
			// add user
			Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			validateUserExistsInSsmsAndABS(userLoginId, null);

			// add user a second time, means Overwrite
			response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			validateUserExistsInSsmsAndABS(userLoginId, null);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addOrOverwriteUser_success_Overwrite_WithAttributes() throws Exception {
		String userLoginId = "addOrOverwriteUser_success_Overwrite_WithAttributes";
 		Map<String, String> attributes1 = KernelRestServicesHelper.setupAttributes("firstName1", "lastName1", "lastName1@kobil.com", "111111");
		Map<String, String> changedAttributes = KernelRestServicesHelper.setupAttributes("firstName1", "lastName1", "lastName2@kobil.com", "22222");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, attributes1);

			// add user a second time, means Overwrite
			// use other attributes
			UserData userData = KernelRestServicesHelper.setupUserDataWithAttributes(changedAttributes);
			Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			validateUserExistsInSsmsAndABS(userLoginId, changedAttributes);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void deleteUserAttributes_UserIdNotFound() {
		Response response = kernelUserRestServices.deleteUserAttributes(TENANT_ID, "userIdNotFound", "static");
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
	}

	@Test
	public void deleteUserAttributes_Success() throws Exception {
		String userLoginId = "deleteUserAttributes_Success";
		Map<String, String> staticAttributes = KernelRestServicesHelper.setupAttributes("test", "user", null, "0123456789");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, staticAttributes);

			Response response = kernelUserRestServices.deleteUserAttributes(TENANT_ID, userLoginId, "static");
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			validateUserExistsInSsmsAndABS(userLoginId, null);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addOrOverwriteUserAttributes_UserDoesNotExist() {
		String userLoginId = "addOrOverwriteUserAttributes_UserDoesNotExist";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", null, "0123456789");

		Response response = kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, userLoginId, "static", attributes);
		KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, User does not exist [userId: " + userLoginId + "].");
	}

	@Test
	public void addOrOverwriteUserAttributes_TenantDoesNotExist() {
		String unknownTenant = "unknownTenant";
		String userLoginId = "addOrOverwriteUserAttributes_TenantDoesNotExist";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", null, "0123456789");
		ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", SYNC_RESPONSE_WAIT_TIME_SHORT);

		try {
			kernelUserRestServices.addOrOverwriteUserAttributes(unknownTenant, userLoginId, "static", attributes);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.REQUEST_TIMEOUT,
        			"Operation timeout, but it might processed successfully at server.");
		}
	}

	@Test
	public void addOrOverwriteUserAttributes_UserSuccess() throws Exception {
		String userLoginId = "user With /Attributes\\";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("firstName", "lastName", null, "telephone");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, userLoginId, "static", attributes);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			validateUserExistsInSsmsAndABS(userLoginId, attributes);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_UserDoesNotExist() throws Exception {
		String userLoginId = "addRemoveOrUpdateUserAttributes_UserDoesNotExist";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test1", "user1", "user1@kobil.com", "012345678");

		try {
			Response response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId, "static", attributes, "add");
			KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR,
        			"SyncTaskProcess error, Internal Server Error.");
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_Success() throws Exception {
		String userLoginId = "post user With /Attributes\\";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", "user@kobil.com", "0123456789");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, attributes);

			// update all attributes for the user
			Map<String, String> attributes1 = KernelRestServicesHelper.setupAttributes("test1", "user1", "user1@kobil.com", "1111");
			Response response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId, "static", attributes1, "add");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			validateUserExistsInSsmsAndABS(userLoginId, attributes1);

			// update FIRST_NAME of the user
			Map<String, String> attributes2 = KernelRestServicesHelper.setupAttributes("test2", null, null, null);
			response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId, "static", attributes2, "add");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			Map<String, String> attributesExpected = KernelRestServicesHelper.setupAttributes("test2", "user1", "user1@kobil.com", "1111");
			validateUserExistsInSsmsAndABS(userLoginId, attributesExpected);

			// remove the attributes FIRST_NAME and TELEPHONE
			Map<String, String> attributesToRemove = KernelRestServicesHelper.setupAttributes("test2", null, null, "1111");
			response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId, "static", attributesToRemove, "remove");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			attributesExpected = KernelRestServicesHelper.setupAttributes(null, "user1", "user1@kobil.com", null);
			validateUserExistsInSsmsAndABS(userLoginId, attributesExpected);

			// remove the other attributes
			attributesToRemove = KernelRestServicesHelper.setupAttributes(null, "user1", "user1@kobil.com", null);
			response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId, "static", attributesToRemove, "remove");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			attributesExpected = KernelRestServicesHelper.setupAttributes(null, null, null, null);
			validateUserExistsInSsmsAndABS(userLoginId, attributesExpected);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_removeNotExistingAttribute() throws Exception {
		String userLoginId = "addRemoveOrUpdateUserAttributes_removeNotExistingAttribute";
		Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", "user@kobil.com", "0123456789");

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, attributes);

			// remove not existing attribute 'address'
			Map<String, String> attributesToRemove = KernelRestServicesHelper.setupAttributes("address", "myAddress");
			Response response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId, "static", attributesToRemove, "remove");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
			validateUserExistsInSsmsAndABS(userLoginId, attributes);
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	/**Note: http-200 is returned, although the user did not exist!
	 * @throws Exception
	 */
	@Test
	public void deleteUser_UserIdNotFound() throws Exception {
		String userLoginId = "unknown";
		validateUserDoesNotExistInSsmsAndABS(userLoginId);

		Response response = kernelUserRestServices.deleteUser(TENANT_ID, userLoginId);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateUserDoesNotExistInSsmsAndABS(userLoginId);
	}

	@Test
	public void deleteUser_TenantDoesNotExist() throws Exception {
		String unknownTenant = "unknownTenant";
		String userLoginId = "deleteUser_TenantDoesNotExist";
		ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", SYNC_RESPONSE_WAIT_TIME_SHORT);

		try {
			kernelUserRestServices.deleteUser(unknownTenant, userLoginId);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.REQUEST_TIMEOUT,
        			"Operation timeout, but it might processed successfully at server.");
		}
	}

	@Test
	public void deleteUser_Success() throws Exception {
		String userLoginId = "user To Be /Deleted\\";
		createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

		Response response = kernelUserRestServices.deleteUser(TENANT_ID, userLoginId);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateUserDoesNotExistInSsmsAndABS(userLoginId);
	}

	@Test
	public void addOrOverwriteUserAffiliations_UserDoesNotExist() {
		String userLoginId = "userAffiliations_userDoesNotExist";

		UserAffiliations affiliationData = new UserAffiliations();

		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);
		affiliationData.setContactListsMember(members);

		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);
		affiliationData.setContactListsAccessor(accessors);

		Response response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId, affiliationData);
		KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, User does not exist [userId: " + userLoginId + "].");
	}

	@Test
	public void addOrOverwriteUserAffiliations_Success() throws Exception {
		String userLoginId = "addOrOverwriteUserAffiliations_Success";
		
		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL1", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);

		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL1", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);

		UserAffiliations affiliationData = new UserAffiliations();
		affiliationData.setContactListsMember(members);
		affiliationData.setContactListsAccessor(accessors);

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId, affiliationData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());

			response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			UserAffiliations checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsMember().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsAccessor().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData.getContactListsMember().get(0).getListId(),
        			checkingResult.getContactListsMember().get(0).getListId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData.getContactListsAccessor().get(0).getListId(),
        			checkingResult.getContactListsAccessor().get(0).getListId());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_UserNotFound() {
		String userLoginId = "unknown";

		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);

		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);

		UserAffiliations affiliationData = new UserAffiliations();
		affiliationData.setContactListsMember(members);
		affiliationData.setContactListsAccessor(accessors);

		Response response = kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, userLoginId, affiliationData, "add");
		KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, User does not exist [userId: " + userLoginId + "].");
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_Success() throws Exception {
		String userLoginId = "user With /Affiliations\\";

		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL1", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);

		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL1", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);

		UserAffiliations affiliationData = new UserAffiliations();
		affiliationData.setContactListsMember(members);
		affiliationData.setContactListsAccessor(accessors);

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId, affiliationData);
			assertEquals(Status.CREATED.getStatusCode(), response.getStatus());
	
			UserAffiliations affiliationData2 = new UserAffiliations();
			List<ListID> members2 = new ArrayList<>();
			ListID contactListsMember2 = new ListID("KOBIL2", "9b197e00-7bbd-4df9-a674-1c90992f15d6");
			members2.add(contactListsMember2);
			affiliationData2.setContactListsMember(members2);
	
			List<ListID> accessors2 = new ArrayList<>();
			ListID contactListsAccessor2 = new ListID("KOBIL2", "9b197e00-7bbd-4df9-a674-1c90992f15d6");
			accessors2.add(contactListsAccessor2);
			affiliationData2.setContactListsAccessor(accessors2);

			// add affiliations
			response = kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, userLoginId, affiliationData2, "add");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			UserAffiliations checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertEquals("Number of contactListsMember is wrong", 2, checkingResult.getContactListsMember().size());
			assertEquals("Number of contactListsAccessor is wrong", 2, checkingResult.getContactListsAccessor().size());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsMember().get(1).getEcoId());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsAccessor().get(1).getEcoId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData.getContactListsMember().get(0).getListId(),
        			checkingResult.getContactListsMember().get(1).getListId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData.getContactListsAccessor().get(0).getListId(),
        			checkingResult.getContactListsAccessor().get(1).getListId());

			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsMember().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsAccessor().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData2.getContactListsMember().get(0).getListId(),
        			checkingResult.getContactListsMember().get(0).getListId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData2.getContactListsAccessor().get(0).getListId(),
        			checkingResult.getContactListsAccessor().get(0).getListId());

			// remove affiliations
			response = kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, userLoginId, affiliationData2, "remove");
			assertEquals(Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertEquals("Number of contactListsMember is wrong", 1, checkingResult.getContactListsMember().size());
			assertEquals("Number of contactListsAccessor is wrong", 1, checkingResult.getContactListsAccessor().size());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsMember().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID,
        			checkingResult.getContactListsAccessor().get(0).getEcoId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData.getContactListsMember().get(0).getListId(),
        			checkingResult.getContactListsMember().get(0).getListId());
			assertEquals(ASSERT_WRONG_LISTID, affiliationData.getContactListsAccessor().get(0).getListId(),
        			checkingResult.getContactListsAccessor().get(0).getListId());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	@Test
	public void deleteUserAffiliations_UserIdNotFound() throws Exception {
		String userLoginId = "unknown";
		validateUserDoesNotExistInSsmsAndABS(userLoginId);

		Response response = kernelUserRestServices.deleteUserAffiliations(TENANT_ID, userLoginId);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateUserDoesNotExistInSsmsAndABS(userLoginId);
	}

	@Test
	public void deleteUserAffiliations_Success() throws Exception {
		String userLoginId = "deleteUserAffiliations_Success";

		List<ListID> members = new ArrayList<>();
		ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		members.add(contactListsMember);

		List<ListID> accessors = new ArrayList<>();
		ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
		accessors.add(contactListsAccessor);

		UserAffiliations affiliationData = new UserAffiliations();
		affiliationData.setContactListsMember(members);
		affiliationData.setContactListsAccessor(accessors);

		try {
			createUserInSsmsAndAbs(TENANT_ID, userLoginId, null);

			Response response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId, affiliationData);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
			response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);
			UserAffiliations affiliations = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertFalse("ContactListsMember is empty", affiliations.getContactListsMember().isEmpty());
			assertFalse("ContactListAccessor is empty", affiliations.getContactListsAccessor().isEmpty());

			response = kernelUserRestServices.deleteUserAffiliations(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

			response = kernelUserRestServices.getUserAffiliations(TENANT_ID, userLoginId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
			affiliations = new ObjectMapper().readValue((String) response.getEntity(), UserAffiliations.class);
			assertTrue("ContactListsMember is not empty", affiliations.getContactListsMember().isEmpty());
			assertTrue("ContactListAccessor is not empty", affiliations.getContactListsAccessor().isEmpty());
		} finally {
			cleanUpSsmsAndABS(userLoginId);
		}
	}

	private void validateUserExistsInSsmsAndABS(String userLoginId, Map<String, String> attributes) throws Exception {
		KernelRestServicesHelper.validateUserExistsInSsmsAndABS(userLoginId, attributes, userSyncTaskHandler, userManager);
	}

	private void validateUserDoesNotExistInSsmsAndABS(String userLoginId) throws Exception {
		KernelRestServicesHelper.validateUserDoesNotExistInSsmsAndABS(userLoginId, userSyncTaskHandler, userManager);
	}

    private void createUserInSsmsAndAbs(String tenantId, String userLoginId, Map<String, String> attributes) throws Exception {
	   KernelRestServicesHelper.createUserInSsmsAndAbs(tenantId, userLoginId, attributes, kernelUserRestServices, userSyncTaskHandler, userManager);
	}

	private void cleanUpSsmsAndABS(String userLoginId) throws Exception {
		KernelRestServicesHelper.cleanUpSsmsAndABS(userLoginId, em, userSyncTaskHandler, userManager);
	}
}
