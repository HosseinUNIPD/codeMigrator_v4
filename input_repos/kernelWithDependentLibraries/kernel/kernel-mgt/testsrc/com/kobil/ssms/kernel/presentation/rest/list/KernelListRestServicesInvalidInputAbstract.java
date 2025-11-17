package com.kobil.ssms.kernel.presentation.rest.list;

import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response.Status;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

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
import com.kobil.ssms.kernel.logic.syncservice.list.ListAccessorsSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListMembersSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.ListSendersSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSyncTaskHandler;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.rest.KernelRestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.RestConstants;
import com.kobil.ssms.kernel.presentation.rest.RestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 *
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelListRestServicesInvalidInputAbstract {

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
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class, IamDataManager.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private KernelListRestServices kernelListRestServices;

	private static boolean firstTest = true;

	private static ListData listData;

	private static List<UserID> members;

	private static List<UserID> senders;

	private static List<UserID> accessors;

	private static final String LIST_ID = "listKernelListRest1";

	private static final String TENANT_ID = KernelRestServicesHelper.TENANT_ID;

	private static final String USER_ID = "testuser";

	private static final String OPERATION_ADD = "add";

	private static final String ATTRIBUTE_KEY = "displayName";
	private static final String ATTRIBUTE_VALUE = "ecoChat";
	private static final String LIST_DATA_TYPE = "static";
	private static final String LIST_DATA_CATEGORY = "chat";

	public static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setMgtRunning(true);
	}

	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			firstTest = false;

			HashMap<String, String> attributes = new HashMap<>();
			attributes.put(ATTRIBUTE_KEY, ATTRIBUTE_VALUE);

			listData = new ListData();
			listData.setType(LIST_DATA_TYPE);
			listData.setCategory(LIST_DATA_CATEGORY);
			listData.setAttributes(attributes);

			members = new ArrayList<>();
			members.add(new UserID(USER_ID, TENANT_ID));

			senders = new ArrayList<>();
			senders.add(new UserID(USER_ID, TENANT_ID));

			accessors = new ArrayList<>();
			accessors.add(new UserID(USER_ID, TENANT_ID));
		}
	}

	@Test
	public void getList_TenantIdIsNull() {
		try {
			kernelListRestServices.getList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void getList_ListIdIsNull() {
		try {
			kernelListRestServices.getList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void getSenders_TenantIdIsNull() {
		try {
			kernelListRestServices.getSenders(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void getSenders_ListIdIsNull() {
		try {
			kernelListRestServices.getSenders(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void getMembers_TenantIdIsNull() {
		try {
			kernelListRestServices.getMembers(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void getMembers_ListIdIsNull() {
		try {
			kernelListRestServices.getMembers(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void getAccessors_TenantIdIsNull() {
		try {
			kernelListRestServices.getAccessors(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void getAccessors_ListIdIsNull() {
		try {
			kernelListRestServices.getAccessors(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteList_TenantIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteList(null, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addOrOverwriteList_ListIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, null, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteList_ListDataIsNull() {
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List data missing.");
		}
	}

	@Test
	public void addOrOverwriteList_ListDataIsEmpty() {
		ListData listData = new ListData();
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List category must be 'contact', 'chat' or 'broadcast'.");
		}
	}

	@Test
	public void addOrOverwriteList_IncorrectListType() {
		ListData listData = new ListData();
		listData.setType("personal");
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List type must be 'static'.");
		}
	}

	@Test
	public void addOrOverwriteList_IncorrectListCategory() {
		ListData listData = new ListData();
		listData.setType(LIST_DATA_TYPE);
		listData.setCategory("ABC");
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List category must be 'contact', 'chat' or 'broadcast'.");
		}
	}

	@Test
	public void addOrOverwriteList_ListAttributesNotSet() {
		ListData listData = new ListData();
		listData.setType(LIST_DATA_TYPE);
		listData.setCategory(LIST_DATA_CATEGORY);
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "At least one List attribute must be specified.");
		}
	}

	@Test
	public void addOrOverwriteList_ListAttributesEmpty() {
		ListData listData = new ListData();
		listData.setType(LIST_DATA_TYPE);
		listData.setCategory(LIST_DATA_CATEGORY);
		Map<String, String> attributes = new HashMap<>();
		listData.setAttributes(attributes);
		try {
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "At least one List attribute must be specified.");
		}
	}

	@Test
	public void deleteList_TenantIdIsNull() {
		try {
			kernelListRestServices.deleteList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void deleteList_ListIdIsNull() {
		try {
			kernelListRestServices.deleteList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteMembersToList_TenantIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteMembersToList(null, LIST_ID, members);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addOrOverwriteMembersToList_ListIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, null, members);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteMembersToList_MemberIsNull() {
		try {
			kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}
	}

	@Test
	public void addOrOverwriteMembersToList_MemberIsEmpty() {
		try {
			kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, new ArrayList<>());
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_TenantIdIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(null, LIST_ID, members, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_ListIdIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, null, members, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_OperationIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, members, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_OperationIsEmpty() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, members, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_OperationIsUnknown() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, members, "test");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_MemberIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, null, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}
	}

	@Test
	public void addRemoveOrUpdateMembersToList_MemberIsEmpty() {
		try {
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, new ArrayList<>(), OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}
	}

	@Test
	public void deleteMembersFromList_TenantIdIsNull() {
		try {
			kernelListRestServices.deleteMembersFromList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void deleteMembersFromList_ListIdIsNull() {
		try {
			kernelListRestServices.deleteMembersFromList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

	}

	@Test
	public void addOrOverwriteSendersForList_TenantIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteSendersForList(null, LIST_ID, senders);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addOrOverwriteSendersForList_ListIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, null, senders);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteSendersForList_SendersIsNull() {
		try {
			kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}
	}

	@Test
	public void addOrOverwriteSendersForList_SendersIsEmpty() {
		try {
			kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, new ArrayList<>());
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_TenantIdIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(null, LIST_ID, senders, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_ListIdIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, null, senders, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_OperationIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, senders, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_OperationIsEmpty() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, senders, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_OperationIsUnknown() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, senders, "test");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_SendersIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, null, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}
	}

	@Test
	public void addRemoveOrUpdateSendersToList_SendersIsEmpty() {
		try {
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, new ArrayList<>(), OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}
	}

	@Test
	public void deleteSendersFromList_TenantIdIsNull() {
		try {
			kernelListRestServices.deleteSendersFromList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void deleteSendersFromList_ListIdIsNull() {
		try {
			kernelListRestServices.deleteSendersFromList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteAccessorsForList_TenantIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteAccessorsForList(null, LIST_ID, accessors);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addOrOverwriteAccessorsForList_ListIdIsNull() {
		try {
			kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, null, accessors);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addOrOverwriteAccessorsForList_AccessorsIsNull() {
		try {
			kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}
	}

	@Test
	public void addOrOverwriteAccessorsForList_AccessorsIsEmpty() {
		try {
			kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, new ArrayList<>());
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_TenantIdIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(null, LIST_ID, accessors, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_ListIdIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, null, accessors, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_OperationIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, accessors, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_OperationIsEmpty() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, accessors, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_OperationIsUnknown() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, accessors, "test");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_AccessorsIsNull() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, null, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_AccessorsIsEmpty() {
		try {
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, new ArrayList<>(), OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}
	}

	@Test
	public void deleteAccessorsFromList_TenantIdIsNull() {
		try {
			kernelListRestServices.deleteAccessorsFromList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}
	}

	@Test
	public void deleteAccessorsFromList_ListIdIsNull() {
		try {
			kernelListRestServices.deleteAccessorsFromList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}
	}
}