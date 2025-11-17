package com.kobil.ssms.kernel.presentation.rest.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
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

import com.kobil.ssms.kernel.Constants;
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
import com.kobil.ssms.kernel.logic.tracing.SpanContainer;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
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
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.list.ListData;
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Annotation;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.export.SpanData;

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
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				IamDataManager.class, KernelGroupLogic.class, KernelUserGroupLogic.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private KernelListRestServices kernelListRestServices;

	@Inject
	private TraceManager traceManager;

	@Inject
	private TraceTestHandler traceHandler;

	private static boolean firstTest = true;

	private static ListData listData;

	private static List<UserID> members;

	private static List<UserID> senders;

	private static List<UserID> accessors;

	private static final String LIST_ID = "listKernelListRestTracing1";

	private static final String TENANT_ID = KernelRestServicesHelper.TENANT_ID;

	private static final String USER_ID = "testuser";

	private static final String OPERATION_ADD = "add";

	private static final String SPAN_NAME = "RESTSpanTest";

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
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelListRestServices.getList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Get List, message=Invalid tenantId");
	}

	@Test
	public void getList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelListRestServices.getList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Get List, message=Invalid listId");
	}

	@Test
	public void getSenders_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.getSenders(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Get Senders, message=Invalid tenantId");
	}

	@Test
	public void getSenders_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.getSenders(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Get Senders, message=Invalid listId");
	}

	@Test
	public void getMembers_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.getMembers(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Get Members, message=Invalid tenantId");
	}

	@Test
	public void getMembers_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.getMembers(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Get Members, message=Invalid listId");
	}

	@Test
	public void getAccessors_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.getAccessors(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Get Accessors, message=Invalid tenantId");
	}

	@Test
	public void getAccessors_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.getAccessors(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Get Accessors, message=Invalid listId");
	}

	@Test
	public void addOrOverwriteList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(null, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A,
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", LIST_DATA_TYPE, 
						RestConstants.LIST_DATA + ".category", LIST_DATA_CATEGORY, 
						RestConstants.LIST_DATA + ".attributes.displayName", ATTRIBUTE_VALUE },
				"ERROR: Put List, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, null, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID,
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.LIST_DATA + ".type", LIST_DATA_TYPE, 
						RestConstants.LIST_DATA + ".category", LIST_DATA_CATEGORY, 
						RestConstants.LIST_DATA + ".attributes.displayName", ATTRIBUTE_VALUE },
				"ERROR: Put List, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_ListDataIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA, Constants.TRACING_N_A },
				"ERROR: Put List, message=List data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_ListDataIsEmpty() {
		ListData listData = new ListData();
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List category must be 'contact', 'chat' or 'broadcast'.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", Constants.TRACING_N_A, 
						RestConstants.LIST_DATA + ".category", Constants.TRACING_N_A, 
						RestConstants.LIST_DATA + ".attributes", Constants.TRACING_N_A },
				"ERROR: Put List, message=List category must be 'contact', 'chat' or 'broadcast'.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_IncorrectListType() {
		ListData listData = new ListData();
		listData.setType("personal");
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List type must be 'static'.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", "personal", 
						RestConstants.LIST_DATA + ".category", Constants.TRACING_N_A, 
						RestConstants.LIST_DATA + ".attributes", Constants.TRACING_N_A },
				"ERROR: Put List, message=List type must be 'static'.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_IncorrectListCategory() {
		ListData listData = new ListData();
		listData.setType(LIST_DATA_TYPE);
		listData.setCategory("ABC");
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "List category must be 'contact', 'chat' or 'broadcast'.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", LIST_DATA_TYPE, 
						RestConstants.LIST_DATA + ".category", "ABC",
						RestConstants.LIST_DATA + ".attributes", Constants.TRACING_N_A },
				"ERROR: Put List, message=List category must be 'contact', 'chat' or 'broadcast'.",	traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_ListAttributesNotSet() {
		ListData listData = new ListData();
		listData.setType(LIST_DATA_TYPE);
		listData.setCategory(LIST_DATA_CATEGORY);
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "At least one List attribute must be specified.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", LIST_DATA_TYPE, 
						RestConstants.LIST_DATA + ".category", LIST_DATA_CATEGORY, 
						RestConstants.LIST_DATA + ".attributes", Constants.TRACING_N_A },
				"ERROR: Put List, message=At least one List attribute must be specified.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteList_ListAttributesEmpty() {
		ListData listData = new ListData();
		listData.setType(LIST_DATA_TYPE);
		listData.setCategory(LIST_DATA_CATEGORY);
		Map<String, String> attributes = new HashMap<>();
		listData.setAttributes(attributes);
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteList(TENANT_ID, LIST_ID, listData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "At least one List attribute must be specified.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.LIST_DATA + ".type", LIST_DATA_TYPE, 
						RestConstants.LIST_DATA + ".category", LIST_DATA_CATEGORY, 
						RestConstants.LIST_DATA + ".attributes", Constants.TRACING_N_A },
				"ERROR: Put List, message=At least one List attribute must be specified.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Delete List, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Delete List, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteMembersToList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteMembersToList(null, LIST_ID, members);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID, 
						RestConstants.MEMBERS + "0.userId", USER_ID },
				"ERROR: Put Members, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteMembersToList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, null, members);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID,
						RestConstants.MEMBERS + "0.userId", USER_ID },
				"ERROR: Put Members, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteMembersToList_MemberIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS, Constants.TRACING_N_A },
				"ERROR: Put Members, message=Members data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteMembersToList_MemberIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteMembersToList(TENANT_ID, LIST_ID, new ArrayList<>());
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS, Constants.TRACING_N_A },
				"ERROR: Put Members, message=Members data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(null, LIST_ID, members, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID, 
						RestConstants.MEMBERS + "0.userId", USER_ID,
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Members, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, null, members, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID, 
						RestConstants.MEMBERS + "0.userId", USER_ID,
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Members, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_OperationIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, members, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID, 
						RestConstants.MEMBERS + "0.userId", USER_ID,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Members, message=" + RestConstants.ERROR_INVALID_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_OperationIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, members, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID, 
						RestConstants.MEMBERS + "0.userId", USER_ID,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Members, message=" + RestConstants.ERROR_INVALID_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_OperationIsUnknown() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, members, "test");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS + "0.tenantId", TENANT_ID, 
						RestConstants.MEMBERS + "0.userId", USER_ID,
						RestConstants.OPERATION, "test" },
				"ERROR: Post Members, message=" + RestConstants.ERROR_UNKNOWN_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_MemberIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, null, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Members, message=Members data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateMembersToList_MemberIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateMembersToList(TENANT_ID, LIST_ID, new ArrayList<>(), OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Members data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.MEMBERS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Members, message=Members data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteMembersFromList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteMembersFromList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Delete Members, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteMembersFromList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteMembersFromList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Delete Members, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteSendersForList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteSendersForList(null, LIST_ID, senders);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID, 
						RestConstants.SENDERS + "0.userId", USER_ID },
				"ERROR: Put Senders, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteSendersForList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, null, senders);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID, 
						RestConstants.SENDERS + "0.userId", USER_ID },
				"ERROR: Put Senders, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteSendersForList_SendersIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS, Constants.TRACING_N_A },
				"ERROR: Put Senders, message=Senders data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteSendersForList_SendersIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteSendersForList(TENANT_ID, LIST_ID, new ArrayList<>());
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS, Constants.TRACING_N_A },
				"ERROR: Put Senders, message=Senders data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(null, LIST_ID, senders, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID, 
						RestConstants.SENDERS + "0.userId", USER_ID,
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Senders, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, null, senders, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID, 
						RestConstants.SENDERS + "0.userId", USER_ID,
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Senders, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_OperationIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, senders, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID, 
						RestConstants.SENDERS + "0.userId", USER_ID,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Senders, message=" + RestConstants.ERROR_INVALID_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_OperationIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, senders, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID, 
						RestConstants.SENDERS + "0.userId", USER_ID,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Senders, message=" + RestConstants.ERROR_INVALID_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_OperationIsUnknown() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, senders, "test");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID,
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS + "0.tenantId", TENANT_ID,
						RestConstants.SENDERS + "0.userId", USER_ID,
						RestConstants.OPERATION, "test" },
				"ERROR: Post Senders, message=" + RestConstants.ERROR_UNKNOWN_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_SendersIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, null, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Senders, message=Senders data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateSendersToList_SendersIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateSendersForList(TENANT_ID, LIST_ID, new ArrayList<>(), OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Senders data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.SENDERS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Senders, message=Senders data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteSendersFromList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteSendersFromList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Delete Senders, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteSendersFromList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteSendersFromList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Delete Senders, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteAccessorsForList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteAccessorsForList(null, LIST_ID, accessors);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId",	TENANT_ID },
				"ERROR: Put Accessors, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteAccessorsForList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, null, accessors);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId",	TENANT_ID },
				"ERROR: Put Accessors, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteAccessorsForList_AccessorsIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS, Constants.TRACING_N_A },
				"ERROR: Put Accessors, message=Accessors data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addOrOverwriteAccessorsForList_AccessorsIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addOrOverwriteAccessorsForList(TENANT_ID, LIST_ID, new ArrayList<>());
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS, Constants.TRACING_N_A },
				"ERROR: Put Accessors, message=Accessors data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(null, LIST_ID, accessors, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId", TENANT_ID, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Accessors, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, null, accessors, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId", TENANT_ID, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Accessors, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_OperationIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, accessors, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId",	TENANT_ID, 
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Accessors, message=" + RestConstants.ERROR_INVALID_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_OperationIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, accessors, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId", TENANT_ID, 
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Accessors, message=" + RestConstants.ERROR_INVALID_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_OperationIsUnknown() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, accessors, "test");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS + "0.userId", USER_ID, 
						RestConstants.ACCESSORS + "0.tenantId", TENANT_ID, 
						RestConstants.OPERATION, "test" },
				"ERROR: Post Accessors, message=" + RestConstants.ERROR_UNKNOWN_OPERATION, traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_AccessorsIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, null, OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Accessors, message=Accessors data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void addRemoveOrUpdateAccessorsForList_AccessorsIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.addRemoveOrUpdateAccessorsForList(TENANT_ID, LIST_ID, new ArrayList<>(), OPERATION_ADD);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Accessors data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, LIST_ID,
						RestConstants.ACCESSORS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, OPERATION_ADD },
				"ERROR: Post Accessors, message=Accessors data missing.", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteAccessorsFromList_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteAccessorsFromList(null, LIST_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.LIST_ID, LIST_ID },
				"ERROR: Delete Accessors, message=Invalid tenantId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	@Test
	public void deleteAccessorsFromList_ListIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)){
			kernelListRestServices.deleteAccessorsFromList(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid listId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.LIST_ID, Constants.TRACING_N_A },
				"ERROR: Delete Accessors, message=Invalid listId", traceHandler.getSpanContainerBySpanName(SPAN_NAME));
	}

	private void validateSpanAttributes(String[] requestAttr, String responseDescription) {
		validateSpanAttributes( requestAttr, responseDescription, null, null, null);
	}

	private void validateSpanAttributes(String[] requestAttr, String responseDescription, SpanContainer spanContainer) {
		validateSpanAttributes(requestAttr, responseDescription, null, null, spanContainer);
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