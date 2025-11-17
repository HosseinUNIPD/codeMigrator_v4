package com.kobil.ssms.kernel.presentation.rest.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Stream;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.servlet.http.HttpServletResponse;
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
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProviderInterface;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookClient;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.consumer.SsmsSyncServiceProcessor;
import com.kobil.ssms.kernel.logic.syncservice.consumer.ThreadedBufferProcessor;
import com.kobil.ssms.kernel.logic.syncservice.list.ListAccessorsSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListMembersSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListSendersSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.RestErrorResponse;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
import com.kobil.ssms.kernel.logic.syncservice.user.SyncServiceTestUtils;
import com.kobil.ssms.kernel.logic.syncservice.user.UserDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSyncTaskHandler;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanContainer;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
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
import com.kobil.ssms.kernel.presentation.rest.ListResponse;
import com.kobil.ssms.kernel.presentation.rest.RestConstants;
import com.kobil.ssms.kernel.presentation.rest.RestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.UserResponse;
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.list.ListData;
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;
import com.kobil.ssms.kernel.presentation.rest.user.UserBaseModel;
import com.kobil.ssms.kernel.presentation.rest.user.UserData;
import com.kobil.ssms.test.ABSSyncUnitTestUtils;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Annotation;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.export.SpanData;

/** Note: deleting of a list (which is often processed after a test-method) lasts more than 5 seconds !!!!
 *
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelListRestServicesAbstract {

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
				AddressBookClient.class, SsmsSyncServiceResponseBuffer.class, SsmsTasksManager.class,
				SyncServicesMonitor.class, SyncServiceUtils.class, RestServicesHelper.class, SyncServiceRegister.class,
				SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, ThreadedBufferProcessor.class,
				SsmsSyncServiceProcessor.class, UserSyncTaskHandler.class, ListSendersSyncTaskHandler.class,
				ListAccessorsSyncTaskHandler.class, TraceTestHandler.class, TestTraceManager.class,
				KernelListRestServices.class, KernelUserRestServices.class, ListDataSyncTaskHandler.class,
				ListSendersSyncTaskHandler.class, ListMembersSyncTaskHandler.class, TenantSessionContext.class,
				MasterTenant.class, KernelTenantLogic.class, ReadonlyEntityManager.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class,
				EventRequestLogic.class, IamDataManager.class, KernelGroupLogic.class, KernelUserGroupLogic.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class,
				TokenVerifier.class };
	}

	@Inject
	private KernelUserRestServices kernelUserRestServices;

	@Inject
	private KernelListRestServices kernelListRestServices;

	@Inject
	private UserSyncTaskHandler userSyncTaskHandler;

	@Inject
	private EntityManager em;

	@Inject
	private TraceManager traceManager;

	@Inject
	private TraceTestHandler traceHandler;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

    private static boolean firstTest = true;

	private static final int TIMEOUT = 20;
	private static final int TIMEOUT_EXTENDED = 60;

	private static final String LIST_ID = KernelRestServicesHelper.LIST_ID;
	private static final String USER_ID = "userKernelListRestTracing1";
	private static final String USER_ID_2 = "userKernelListRestTracing2";

	private static final String TENANT_ID = KernelRestServicesHelper.TENANT_ID;

	private static final String _0_ECO_TENANT_ID = "0.tenantId"; // This name can be used in SSMS-2 and SSMS-3. So the code can be kept similar as possible.

	private static final String ASSERT_INCORRECT_STATUS = "Incorrect response status";
	private static final String ASSERT_USERS_NUM_DIFF = "The number of received users is different";
	private static final String ASSERT_TENANT_ID_DIFF = "TenantId is different";
	private static final String ASSERT_USERDATA_IS_NULL = "User data result is null";
	private static final String ASSERT_USER_ID_DIFF = "UserId(s) is/are different";
	private static final String ASSERT_WRONG_TENANT_LOGIN_ID = "Wrong tenantId";
	private static final String ASSERT_WRONG_USERID = "Wrong userId";
	private static final String ASSERT_WRONG_USERTYPE = "Wrong userType";

	private static final String SPAN_NAME = "RESTSpanTest";

	private static final String TRACE_SUCCESS = "SyncTaskProcess success ";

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

			Properties absV3Properties = ABSSyncUnitTestUtils.getABSv3Properties();
			kernelSettings.setAddressBookUserName(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_USER_NAME));
			kernelSettings.setAddressBookPassword(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_PASSWORD));
			kernelSettings.setUrlsAddressBookServers(absV3Properties.getProperty(ABSSyncUnitTestUtils.ABSv3_URLS));
			kernelSettings.setAddressBookTaskAcceptCount(3);
			kernelSettings.setAddressBookCertificateIgnore(true);
			kernelSettings.setAddressBookTimeoutConnect(TIMEOUT_EXTENDED);
			kernelSettings.setAddressBookTimeoutRead(TIMEOUT_EXTENDED);
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 30000);

			SsmsSyncServiceProviderInterface syncServiceProvider = CDIUtils.getReference(SsmsSyncServiceProviderInterface.class);
			syncServiceProvider.onModuleStart();
		}
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	private void cleanUp(final String listId, final String userId, final String userId2) {
		if (listId != null) {
			// Deleting lists lasts very long on KOBIL's test system. To avoid errors we must increase the allowed timeout.
			long backup = SyncServiceUtils.SYNC_RESPONSE_WAIT_TIME;
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 60000);
			try {
				kernelListRestServices.deleteList(TENANT_ID, listId);
			} finally {
				ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", backup);
			}
		}

		if (userId != null) {
			Response response = kernelUserRestServices.deleteUser(TENANT_ID, userId);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		}

		if (userId2 != null) {
			Response response = kernelUserRestServices.deleteUser(TENANT_ID, userId2);
			assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		}
	}

	@Test
	public void getList_ListNotFound() {
		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getList(TENANT_ID, "unknownList");
		scope.close();
        KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getList, tenantId=" + TENANT_ID + ", resourceId=unknownList");

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, "unknownList"},
				new String[] { "resultCode", "NOT_FOUND", "details",
						"SyncTaskProcess error, ABSv3 data not found: method=getList, tenantId=" + TENANT_ID + ", resourceId=unknownList",
						"responseBody",
						"ABSv3 data not found: method=getList, tenantId=" + TENANT_ID + ", resourceId=unknownList" });
	}

	@Test
	public void getList_Success() throws Exception {
		cleanUp(LIST_ID, null, null);

		HashMap<String, String> attributes = new HashMap<>();
		attributes.put("displayName", "ecoChat");

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("chat");
		listData.setAttributes(attributes);

		addOrOverwriteList(listData, false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		ListResponse checkingResult = new ObjectMapper().readValue((String) response.getEntity(), ListResponse.class);
		assertNotNull("ListData result is null", checkingResult);
		assertEquals("Type is different", listData.getType(), checkingResult.getType());
		assertEquals("Category is different", listData.getCategory(), checkingResult.getCategory());
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult.getList().getEcoId());
		assertEquals("ListId is different", LIST_ID, checkingResult.getList().getListId());
		assertEquals("Attributes is different", listData.getAttributes(), checkingResult.getAttributes());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS, "responseBody",
						"{\"attributes\":{\"displayName\":\"ecoChat\"},\"category\":\"chat\",\"list\":"
								+ "{\"ecoId\":\"" + TENANT_ID + "\",\"listId\":\"" + LIST_ID + "\"},\"type\":\"static\"}" });
	}

	@Test
	public void getSenders_ListNotFound() {
		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getSenders(TENANT_ID, "unknownList");
		scope.close();
        KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getList Senders, tenantId=" + TENANT_ID + ", resourceId=unknownList");

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, "unknownList"},
				new String[] { "resultCode", "NOT_FOUND", "details",
						"SyncTaskProcess error, ABSv3 data not found: method=getList Senders, tenantId=" + TENANT_ID + ", resourceId=unknownList",
						"responseBody",	"ABSv3 data not found: method=getList Senders, tenantId=" + TENANT_ID + ", resourceId=unknownList" });
	}

	@Test
	public void getSenders_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		Map<String, String> userAttributes = KernelRestServicesHelper.setupAttributes("testFirstName", "testLastName", "user@kobil.com", "0123456789");
		UserData userData = KernelRestServicesHelper.setupUserDataWithAttributes(userAttributes);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		HashMap<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "ecoChat");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteList(listData, false, false);

		addOrOverwriteSendersForList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS, "responseBody",
						"[{\"ecoId\":\"" + TENANT_ID + "\",\"userId\":\"" + USER_ID +"\"}]" });
	}

	@Test
	public void getMembers_ListNotFound() {
		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getMembers(TENANT_ID, "unknownList");
		scope.close();
        KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getList Members, tenantId=" + TENANT_ID + ", resourceId=unknownList");

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, "unknownList"},
				new String[] { "resultCode", "NOT_FOUND", "details",
						"SyncTaskProcess error, ABSv3 data not found: method=getList Members, tenantId=" + TENANT_ID + ", resourceId=unknownList",
						"responseBody",	"ABSv3 data not found: method=getList Members, tenantId=" + TENANT_ID + ", resourceId=unknownList" });
	}

	@Test
	public void getMembers_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		Map<String, String> userAttributes = KernelRestServicesHelper.setupAttributes("testFirstName", "testLastName", "user@kobil.com", "0123456789");
		UserData userData = KernelRestServicesHelper.setupUserDataWithAttributes(userAttributes);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		HashMap<String, String> attributes = new HashMap<>();
		attributes.put("displayName", "ecoChat");

		listData.setAttributes(attributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteList(listData, false, false);

		addOrOverwriteMembersToList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
	    assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
	    assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS, "responseBody",
						"[{\"ecoId\":\"" + TENANT_ID + "\",\"userId\":\"" + USER_ID + "\"}]" });
	}

	@Test
	public void getAccessors_ListNotFound() {
		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getAccessors(TENANT_ID, "unknownList");
		scope.close();
        KernelRestServicesHelper.validateErrorResponse(response, Status.NOT_FOUND, RestServicesErrorCode.NOT_FOUND,
        		"SyncTaskProcess error, ABSv3 data not found: method=getList Accessors, tenantId=" + TENANT_ID + ", resourceId=unknownList");

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, "unknownList"},
				new String[] { "resultCode", "NOT_FOUND", "details",
						"SyncTaskProcess error, ABSv3 data not found: method=getList Accessors, tenantId=" + TENANT_ID + ", resourceId=unknownList",
						"responseBody",	"ABSv3 data not found: method=getList Accessors, tenantId=" + TENANT_ID + ", resourceId=unknownList" });
	}

	@Test
	public void getAccessors_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		Map<String, String> userAttributes = KernelRestServicesHelper.setupAttributes("testFirstName", "testLastName", "user@kobil.com", "0123456789");
		UserData userData = KernelRestServicesHelper.setupUserDataWithAttributes(userAttributes);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("contact");

		HashMap<String, String> attributes = new HashMap<>();
		attributes.put("displayName", "ecoChat");
		listData.setAttributes(attributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteList(listData, false, false);

		addOrOverwriteAccessorsForList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS, "responseBody",
						"[{\"ecoId\":\"" + TENANT_ID + "\",\"userId\":\"" + USER_ID + "\"}]" });
	}

	@Test
	public void addOrOverwriteList_Success() throws Exception {
		cleanUp(LIST_ID, null, null);

		Map<String, String> attributes = new HashMap<>();
		attributes.put("displayName", "Eco Chat");

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("chat");
		listData.setAttributes(attributes);

		addOrOverwriteList(listData, true, true);

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", "static",
						RestConstants.LIST_DATA + ".category", "chat",
						RestConstants.LIST_DATA + ".attributes.displayName", "Eco Chat"},
				new String[] { "resultCode", "CREATED", "details", TRACE_SUCCESS });
	}

	@Test
	public void deleteList_ListIdNotFound() {
		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS });
	}

	@Test
	public void deleteList_Success() throws Exception {
		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("contact");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
		listData.setAttributes(listAttributes);

		addOrOverwriteList(listData, false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		// Deleting lists lasts very long on KOBIL's test system. To avoid errors we must increase the allowed timeout.
		long backup = SyncServiceUtils.SYNC_RESPONSE_WAIT_TIME;
		ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", 120000);

		Response response = null;
		try {
			response = kernelListRestServices.deleteList(TENANT_ID, LIST_ID);
		} finally {
			ReflectionUtils.setPrivateStaticFinalField(SyncServiceUtils.class, "SYNC_RESPONSE_WAIT_TIME", backup);
		}
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID },
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS });

		response = kernelListRestServices.getList(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	@Test
	public void addOrOverwriteMembersToList_UserNotFound() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		// Do intentionally NOT create user and list
//		UserData userData = new UserData();
//		userData.setUserType("person");
//
//		ListData listData = new ListData();
//		listData.setType("static");
//		listData.setCategory("broadcast");
//
//		Map<String, String> listAttributes = new HashMap<>();
//		listAttributes.put("displayName", "Eco Chat");
//		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
//		listData.setAttributes(listAttributes);
//
//		addOrOverwriteUser(USER_ID, userData);
//		addOrOverwriteList(listData);

		addOrOverwriteMembersForList_UserDoesNotExist();

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.MEMBERS + _0_ECO_TENANT_ID, TENANT_ID, RestConstants.MEMBERS + "0.userId", USER_ID},
				"REST-Service response", new String[] {"resultCode", "INTERNAL_SERVER_ERROR", "details", "SyncTaskProcess error, Internal Server Error."},
				io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteMembersToList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		UserData userData = new UserData();
		userData.setUserType("person");

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteList(listData, false, false);
		
		List<UserID> members =  new ArrayList<>();
		members.add(new UserID(USER_ID, TENANT_ID));
 	        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
 	    Response response = kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, members);
	        scope.close();
        assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.MEMBERS + _0_ECO_TENANT_ID, TENANT_ID, RestConstants.MEMBERS + "0.userId", USER_ID},
				"REST-Service response", new String[] { "resultCode", "CREATED", "details", TRACE_SUCCESS }, io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

		// validate MembersList is correctly filled
		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());
	}

	@Test
	public void addRemoveOrUpdateMembersToList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, USER_ID_2);

		UserData userData = new UserData();
		userData.setUserType("person");

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteUser(USER_ID_2, userData);

		addOrOverwriteList(listData, false, false);

		addOrOverwriteMembersToList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID_2, TENANT_ID)), "add");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.MEMBERS+"0.userId", USER_ID_2,
				RestConstants.MEMBERS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "add"}, new String[] { "resultCode", "OK", "details", TRACE_SUCCESS });

		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 2, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[1].getEcoId());
		assertTrue(ASSERT_USER_ID_DIFF, Stream.of(checkingResult).anyMatch(user -> USER_ID.equals(user.getUserId())));
		assertTrue(ASSERT_USER_ID_DIFF, Stream.of(checkingResult).anyMatch(user -> USER_ID_2.equals(user.getUserId())));

		scope = traceManager.startScopedSpan(SPAN_NAME + 1);
		response = kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID_2, TENANT_ID)), "remove");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.MEMBERS+"0.userId", USER_ID_2,
				RestConstants.MEMBERS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "remove"},"REST-Service response", new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS }, io.opencensus.trace.Status.OK,
				traceHandler.waitForExportContainer(SPAN_NAME + 1));

		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		scope = traceManager.startScopedSpan(SPAN_NAME + 2);
		response = kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID, TENANT_ID)), "remove");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.MEMBERS+"0.userId", USER_ID,
				RestConstants.MEMBERS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "remove"},"REST-Service response", new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS }, io.opencensus.trace.Status.OK,
				traceHandler.waitForExportContainer(SPAN_NAME + 2));

		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 0, checkingResult.length);
	}

	@Test
	public void deleteMembersFromList_UserNotFound() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		// Do intentionally NOT create user and list
//		ListData listData = new ListData();
//		listData.setType("static");
//		listData.setCategory("broadcast");
//
//		Map<String, String> listAttributes = new HashMap<>();
//		listAttributes.put("displayName", "Eco Chat");
//		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
//
//		listData.setAttributes(listAttributes);
//		
//		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());
//		addOrOverwriteList(listData);
//		addOrOverwriteMembersForList();

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteMembersFromList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},"REST-Service response",
				new String[] { "resultCode", "OK", "details", TRACE_SUCCESS }, io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	@Test
	public void deleteMembersFromList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());

		addOrOverwriteList(listData, false, false);

		addOrOverwriteMembersToList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteMembersFromList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},"REST-Service response",
				new String[] {"resultCode", "OK", "details", TRACE_SUCCESS}, io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

		validateMembersListIsEmpty();
	}

	@Test
	public void addOrOverwriteSendersForList_UserNotFound() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		// Do intentionally NOT create user and list
//		ListData listData = new ListData();
//		listData.setType("static");
//		listData.setCategory("broadcast");
//
//		Map<String, String> listAttributes = new HashMap<>();
//		listAttributes.put("displayName", "Eco Chat");
//		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
//
//		listData.setAttributes(listAttributes);
//
//		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());
//		addOrOverwriteList(listData);

		addOrOverwriteSendersForList_UserDoesNotExist();

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.SENDERS + _0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.SENDERS + "0.userId", USER_ID},
				"REST-Service response",
				new String[] {"resultCode", "INTERNAL_SERVER_ERROR", "details", "SyncTaskProcess error, Internal Server Error."}, io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteSendersForList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());

		addOrOverwriteList(listData, false, false);

		List<UserID> senders =  new ArrayList<>();
		senders.add(new UserID(USER_ID, TENANT_ID));
        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
        Response response = kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, senders);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
		assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());
		
		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.SENDERS + _0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.SENDERS + "0.userId", USER_ID},
				new String[] { "resultCode", "CREATED", "details", TRACE_SUCCESS });

		// validate SendersList is correctly filled
		response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());
	}

	@Test
	public void addRemoveOrUpdateSendersForList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, USER_ID_2);

		UserData userData = KernelRestServicesHelper.setupUserData();

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteUser(USER_ID_2, userData);

		addOrOverwriteList(listData, false, false);

		addOrOverwriteSendersForList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID_2, TENANT_ID)), "add");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.SENDERS+"0.userId", USER_ID_2,
				RestConstants.SENDERS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "add"}, new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS });

		response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 2, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[1].getEcoId());
		assertTrue(ASSERT_USER_ID_DIFF, Stream.of(checkingResult).anyMatch(user -> USER_ID.equals(user.getUserId())));
		assertTrue(ASSERT_USER_ID_DIFF, Stream.of(checkingResult).anyMatch(user -> USER_ID_2.equals(user.getUserId())));

		scope = traceManager.startScopedSpan(SPAN_NAME + 1);
		response = kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID_2, TENANT_ID)), "remove");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.SENDERS+"0.userId", USER_ID_2,
				RestConstants.SENDERS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "remove"},"REST-Service response", new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS }, io.opencensus.trace.Status.OK,
				traceHandler.waitForExportContainer(SPAN_NAME + 1));

		response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		scope = traceManager.startScopedSpan(SPAN_NAME + 2);
		response = kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID, TENANT_ID)), "remove");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.SENDERS+"0.userId", USER_ID,
				RestConstants.SENDERS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "remove"},"REST-Service response", new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS }, io.opencensus.trace.Status.OK,
				traceHandler.waitForExportContainer(SPAN_NAME + 2));

		response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 0, checkingResult.length);
	}

	@Test
	public void deleteSendersFromList_UserNotFound() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		// Do intentionally NOT create user and list
//		ListData listData = new ListData();
//		listData.setType("static");
//		listData.setCategory("broadcast");
//
//		Map<String, String> listAttributes = new HashMap<>();
//		listAttributes.put("displayName", "Eco Chat");
//		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
//
//		listData.setAttributes(listAttributes);
//
//		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());
//		addOrOverwriteList(listData);
//		addOrOverwriteSendersForList();

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteSendersFromList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				"REST-Service response",
				new String[] {"resultCode", "OK", "details", TRACE_SUCCESS}, io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

        response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	@Test
	public void deleteSendersFromList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("broadcast");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());

		addOrOverwriteList(listData, false, false);

		addOrOverwriteSendersForList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteSendersFromList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				"REST-Service response", new String[] {"resultCode", "OK", "details", TRACE_SUCCESS},
				io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

		validateSendersListIsEmpty();
	}

	@Test
	public void addOrOverwriteAccessorsForList_UserNotFound() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		// Do intentionally NOT create user and list
//		ListData listData = new ListData();
//		listData.setType("static");
//		listData.setCategory("contact");
//
//		Map<String, String> listAttributes = new HashMap<>();
//		listAttributes.put("displayName", "Eco Chat");
//		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
//
//		listData.setAttributes(listAttributes);
//		
//		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());
//		addOrOverwriteList(listData);

		addOrOverwriteAccessorsForList_UserDoesNotExist();

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.ACCESSORS + _0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.ACCESSORS + "0.userId", "unknown"},
				"REST-Service response", new String[] {"resultCode", "INTERNAL_SERVER_ERROR", "details", "SyncTaskProcess error, Internal Server Error."},
				io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteAccessorsForList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("contact");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());

		addOrOverwriteList(listData, false, false);

		List<UserID> accessors =  new ArrayList<>();
		accessors.add(new UserID(USER_ID, TENANT_ID));
	        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
	        Response response = kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, accessors);
	        scope.close();
        assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.ACCESSORS + _0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.ACCESSORS + "0.userId", USER_ID}, new String[] { "resultCode", "CREATED", "details", TRACE_SUCCESS });

		// validate AccessorsList is correctly filled
		response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, USER_ID_2);

		UserData userData = KernelRestServicesHelper.setupUserData();

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("contact");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, userData);

		addOrOverwriteUser(USER_ID_2, userData);

		addOrOverwriteList(listData, false, false);

		addOrOverwriteAccessorsForList(false, false);

		Response response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		response = kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID_2, TENANT_ID)), "add");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.ACCESSORS+"0.userId", USER_ID_2,
				RestConstants.ACCESSORS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "add"}, new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS });

		response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 2, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[1].getEcoId());
		assertTrue(ASSERT_USER_ID_DIFF, Stream.of(checkingResult).anyMatch(user -> USER_ID.equals(user.getUserId())));
		assertTrue(ASSERT_USER_ID_DIFF, Stream.of(checkingResult).anyMatch(user -> USER_ID_2.equals(user.getUserId())));

		scope = traceManager.startScopedSpan(SPAN_NAME + 1);
		response = kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID_2, TENANT_ID)), "remove");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.ACCESSORS+"0.userId", USER_ID_2,
				RestConstants.ACCESSORS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "remove"},"REST-Service response", new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS }, io.opencensus.trace.Status.OK,
				traceHandler.waitForExportContainer(SPAN_NAME + 1));

		response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
		assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());

		scope = traceManager.startScopedSpan(SPAN_NAME + 2);
		response = kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, Arrays.asList(new UserID(USER_ID, TENANT_ID)), "remove");
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID,
				RestConstants.ACCESSORS+"0.userId", USER_ID,
				RestConstants.ACCESSORS+_0_ECO_TENANT_ID, TENANT_ID,
				RestConstants.OPERATION, "remove"},"REST-Service response", new String[] { "resultCode", "OK", "details",
				TRACE_SUCCESS }, io.opencensus.trace.Status.OK,
				traceHandler.waitForExportContainer(SPAN_NAME + 2));

		validateAccessorsListIsEmpty();
	}

	@Test
	public void deleteAccessorsFromList_UserNotFound() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		// Do intentionally NOT create user and list
//		ListData listData = new ListData();
//		listData.setType("static");
//		listData.setCategory("contact");
//
//		Map<String, String> listAttributes = new HashMap<>();
//		listAttributes.put("displayName", "Eco Chat");
//		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");
//
//		listData.setAttributes(listAttributes);
//
//		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());
//		addOrOverwriteList(listData);
//		addOrOverwriteAccessorsForList();

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteAccessorsFromList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				"REST-Service response", new String[] {"resultCode", "OK", "details", TRACE_SUCCESS},
				io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

		response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	@Test
	public void deleteAccessorsFromList_Success() throws Exception {
		cleanUp(LIST_ID, USER_ID, null);

		ListData listData = new ListData();
		listData.setType("static");
		listData.setCategory("contact");

		Map<String, String> listAttributes = new HashMap<>();
		listAttributes.put("displayName", "Eco Chat");
		listAttributes.put("logo", "dGhpcyBpcyBhbiBpbWFnZQ==");

		listData.setAttributes(listAttributes);

		addOrOverwriteUser(USER_ID, KernelRestServicesHelper.setupUserData());

		addOrOverwriteList(listData, false, false);

		addOrOverwriteAccessorsForList(false, false);

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.deleteAccessorsFromList(TENANT_ID, LIST_ID);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

		validateSpanAttributes(new String[] {RestConstants.TENANT_ID, TENANT_ID, RestConstants.LIST_ID, LIST_ID},
				"REST-Service response", new String[] {"resultCode", "OK", "details",
				TRACE_SUCCESS}, io.opencensus.trace.Status.OK, traceHandler.waitForExportContainer(SPAN_NAME));

		validateAccessorsListIsEmpty();
	}

	private void validateSendersListIsEmpty() throws Exception {
		Response response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());

		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 0, checkingResult.length);
	}

	private void validateMembersListIsEmpty() throws Exception {
		Response response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());

		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 0, checkingResult.length);
	}

	private void validateAccessorsListIsEmpty() throws Exception {
		Response response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());

		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 0, checkingResult.length);
	}

	private void addOrOverwriteSendersForList(boolean withScope, boolean validateCreation) throws Exception {
		List<UserID> senders =  new ArrayList<>();
		senders.add(new UserID(USER_ID, TENANT_ID));

		Response response = null;
        if (withScope) {
	        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
	        response = kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, senders);
			scope.close();
        } else {
        	response = kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, senders);
        }
		assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

        if (validateCreation == false) {
        	return;
        }

		// validate SendersList is correctly filled
		response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());
	}

	private void addOrOverwriteSendersForList_UserDoesNotExist() throws Exception {
		List<UserID> senders =  new ArrayList<>();
		senders.add(new UserID(USER_ID, TENANT_ID));

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, senders);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
		KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR,
				"SyncTaskProcess error, Internal Server Error.");

		response = kernelListRestServices.getSenders(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	private void addOrOverwriteMembersForList_UserDoesNotExist() throws Exception {
		List<UserID> members =  new ArrayList<>();
		members.add(new UserID(USER_ID, TENANT_ID));

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, members);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
		KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR,
				"SyncTaskProcess error, Internal Server Error.");

		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	private void addOrOverwriteMembersToList(boolean withScope, boolean validateCreation) throws Exception {
		Response response = null;
		List<UserID> members =  new ArrayList<>();
		members.add(new UserID(USER_ID, TENANT_ID));
        if (withScope) {
	        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
	        response = kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, members);
	        scope.close();
        } else {
        	response = kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, members);
        }
        assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

        if (validateCreation == false) {
        	return;
        }

		// validate MembersList is correctly filled
		response = kernelListRestServices.getMembers(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());
	}

	private void addOrOverwriteAccessorsForList_UserDoesNotExist() throws Exception {
		List<UserID> accessors =  new ArrayList<>();
		accessors.add(new UserID("unknown", TENANT_ID));

		Scope scope = traceManager.startScopedSpan(SPAN_NAME);
		Response response = kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, accessors);
		scope.close();
		assertEquals(ASSERT_INCORRECT_STATUS, Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
		KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR,
				"SyncTaskProcess error, Internal Server Error.");

		response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.NOT_FOUND.getStatusCode(), response.getStatus());
	}

	private void addOrOverwriteAccessorsForList(boolean withScope, boolean validateCreation) throws Exception {
		Response response = null;
		List<UserID> accessors =  new ArrayList<>();
		accessors.add(new UserID(USER_ID, TENANT_ID));
        if (withScope) {
	        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
	        response = kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, accessors);
	        scope.close();
        } else {
        	response = kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, accessors);
        }
        assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

        if (validateCreation == false) {
        	return;
        }

		// validate AccessorsList is correctly filled
		response = kernelListRestServices.getAccessors(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		UserBaseModel[] checkingResult = new ObjectMapper().readValue((String) response.getEntity(), UserBaseModel[].class);
		assertNotNull(ASSERT_USERDATA_IS_NULL, checkingResult);
		assertEquals(ASSERT_USERS_NUM_DIFF, 1, checkingResult.length);
        assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult[0].getEcoId());
        assertEquals(ASSERT_USER_ID_DIFF, USER_ID, checkingResult[0].getUserId());
	}

	private void addOrOverwriteUser(String userId, UserData userData) throws Exception {
		Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userId, userData);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

        UserDataSyncTask userTask = new UserDataSyncTask(SsmsDataSyncAction.GET, SyncServiceUtils.getUniqueId(), TENANT_ID, userId);
		AddressBookResponse absResponse = userSyncTaskHandler.getFromABS(userTask);
		assertNotNull("Response is null", absResponse);
		assertEquals("User does not exist in ABS.", HttpServletResponse.SC_OK, absResponse.getResponseStatus());
		UserResponse checkingResult = new ObjectMapper().readValue(absResponse.getMessage(), UserResponse.class);
		assertEquals(ASSERT_WRONG_TENANT_LOGIN_ID, TENANT_ID, checkingResult.getUser().getEcoId());
		assertEquals(ASSERT_WRONG_USERID, userId, checkingResult.getUser().getUserId());
		assertEquals(ASSERT_WRONG_USERTYPE, userData.getUserType(), checkingResult.getUserType());
		assertEquals("Attributes is different", userData.getStaticAttributes(), checkingResult.getStaticAttributes());
	}

	private void addOrOverwriteList(ListData listData, boolean withScope, boolean validateCreation) throws Exception {
		Response response = null;
		if (withScope) {
	        Scope scope = traceManager.startScopedSpan(SPAN_NAME);
	        response = kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
	        scope.close();
        } else {
        	response = kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
        }
		assertEquals(ASSERT_INCORRECT_STATUS, Status.CREATED.getStatusCode(), response.getStatus());
        assertNull("errorResponse must be null", (RestErrorResponse) response.getEntity());

        if (validateCreation == false) {
	        return;
        }

		response = kernelListRestServices.getList(TENANT_ID, LIST_ID);
		assertEquals(ASSERT_INCORRECT_STATUS, Status.OK.getStatusCode(), response.getStatus());
		ListResponse checkingResult = new ObjectMapper().readValue((String) response.getEntity(), ListResponse.class);
		assertNotNull("ListData result is null", checkingResult);
		assertEquals("Type is different", listData.getType(), checkingResult.getType());
		assertEquals("Category is different", listData.getCategory(), checkingResult.getCategory());
		assertEquals(ASSERT_TENANT_ID_DIFF, TENANT_ID, checkingResult.getList().getEcoId());
		assertEquals("ListId is different", LIST_ID, checkingResult.getList().getListId());
		assertEquals("Attributes is different", listData.getAttributes(), checkingResult.getAttributes());
	}

	private void validateSpanAttributes(String[] requestAttr, String[] responseAttr) {
		validateSpanAttributes( requestAttr, "REST-Service response", responseAttr, io.opencensus.trace.Status.OK, null);
	}

	private void validateSpanAttributes(String[] requestAttr, String responseDescription, String[] responseAttr,
			io.opencensus.trace.Status status, SpanContainer spanContainer) {
		if (spanContainer == null) {
			spanContainer = traceHandler.waitForExportContainer(SPAN_NAME);
		}

		assertNotNull("Span not found", spanContainer);

		SpanData span = spanContainer.getSpan();

		if (status != null) {
			assertEquals("The status of span is wrong", status,
					spanContainer.getSpan().getStatus());
		}

		List<SpanData.TimedEvent<Annotation>> timedEvents = span.getAnnotations().getEvents();

		assertEquals("The number of timed events incorrect", 2, timedEvents.size());

		Annotation requestEvent = timedEvents.get(0).getEvent();

		assertEquals("Description of request event is wrong", "REST-Service request", requestEvent.getDescription());

		Map<String, AttributeValue> requestAttributes = requestEvent.getAttributes();
		if (requestAttr != null) {
			assertEquals("The number of request arguments must be even", 0, requestAttr.length % 2);

			assertEquals("The number of request arguments is incorrect", requestAttr.length / 2,
					requestAttributes.size());
			for (int i = 0; requestAttr.length > i; i += 2) {
				String key = RestConstants.TRACING_INPUT_PREFIX + requestAttr[i];
				String value = requestAttr[i + 1];
				assertTrue("The key \"" + key + "\" not found", requestAttributes.containsKey(key));
				assertEquals("Value is incorrect", AttributeValue.stringAttributeValue(value),
						requestAttributes.get(key));
			}
		} else {
			assertEquals("The number of request arguments not zero", 0, requestAttributes.size());
		}

		Annotation responseEvent = timedEvents.get(1).getEvent();

		assertEquals("Description of response event is wrong", responseDescription, responseEvent.getDescription());
		Map<String, AttributeValue> responseAttributes = responseEvent.getAttributes();

		if (responseAttr != null) {
			assertEquals("The number of response arguments must be even", 0, responseAttr.length % 2);

			assertEquals("The number of response arguments is incorrect", responseAttr.length / 2,
					responseAttributes.size());
			for (int i = 0; responseAttr.length > i; i += 2) {
				String key = RestConstants.TRACING_RESPONSE_PREFIX + responseAttr[i];
				String value = responseAttr[i + 1];
				assertTrue("The key \"" + key + "\" not found", responseAttributes.containsKey(key));
				assertEquals("Value is incorrect", AttributeValue.stringAttributeValue(value),
						responseAttributes.get(key));
			}
		} else {
			assertEquals("The number of response arguments not zero", 0, responseAttributes.size());
		}
	}
}