package com.kobil.ssms.kernel.presentation.rest.tracing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response.Status;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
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
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.syncservice.response.RestServicesErrorCode;
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAffiliationsSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAttributesSyncTaskHandler;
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
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;
import com.kobil.ssms.kernel.presentation.rest.user.UserAffiliations;
import com.kobil.ssms.kernel.presentation.rest.user.UserData;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Annotation;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.export.SpanData;

/**
 * @author Joachim Frank
 */
@RunWith(Arquillian.class)
public abstract class KernelUserRestServicesInvalidInputAbstract {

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
				X509CertificateLogic.class, UserSyncTaskHandler.class, AddressBookClient.class,
				SsmsSyncServiceResponseBuffer.class, SyncServicesMonitor.class, SyncServiceUtils.class,
				RestServicesHelper.class, SyncServiceRegister.class, SsmsSyncServiceBuffer.class, SsmsSyncServiceProviderInterface.class,
				SsmsSyncServiceProvider.class, CalculateConfigValue.class, ThreadedBufferProcessor.class,
				SsmsSyncServiceProcessor.class, UserAttributesSyncTaskHandler.class, UserAffiliationsSyncTaskHandler.class,
				UserAffiliations.class, ListDataSyncTaskHandler.class, ListMembersSyncTaskHandler.class, KernelUserRestServices.class,
				KernelListRestServices.class, TraceTestHandler.class, TestTraceManager.class,
				IamSettingsProducer.class, IamLogin.class, SsmsTasksManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class, SsmsMonitorManager.class,
				EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class,
				KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class,
				TokenVerifier.class };
	}

	@Inject
	private KernelUserRestServices kernelUserRestServices;

	@Inject
	private EntityManager em;

	@Inject
	private TraceTestHandler traceHandler;

	@Inject
	private TraceManager traceManager;

	private static boolean firstTest = true;

	private static UserData userData;

	private static Map<String, String> attributes;

	private static UserAffiliations affiliationData;

	private static final String FIRST_NAME = "firstname";
	private static final String LAST_NAME = "lastname";
	private static final String EMAIL = "user@kobil.com";
	private static final String TELEPHONE = "0123456789";

	private static final String TENANT_ID = KernelRestServicesHelper.TENANT_ID;

	private static final String LIST_ID = "9b197e00-7bbd-4df9-a674-1c90992f15d5";

	private static final String USER_ID = "userKernelUserRestTracing /1\\";

	private static final String SPAN_NAME = "RESTSpanTest";

	public static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setMgtRunning(true);
	}

	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			userData = KernelRestServicesHelper.setupUserData();
			attributes = KernelRestServicesHelper.setupAttributes(FIRST_NAME, LAST_NAME, EMAIL, TELEPHONE);
			affiliationData = KernelRestServicesHelper
					.setupUserAffiliationsWithContactListsMembersAndContactListsAccessors(TENANT_ID, LIST_ID);
			firstTest = false;
		}
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	@Test
	public void getUser_TenantIdIsNull() {
		String tenantId = null;

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUser(tenantId, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID },
				"ERROR: Get User, message=Invalid tenantId");
	}

	@Test
	public void getUser_TenantIdIsEmpty() {
		String tenantId = "";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUser(tenantId, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID },
				"ERROR: Get User, message=Invalid tenantId");
	}

	@Test
	public void getUser_TenantIdIsBlank() {
		String tenantId = " ";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUser(tenantId, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID },
				"ERROR: Get User, message=Invalid tenantId");
	}

	@Test
	public void getUser_UserIdIsNull() {
		String userId = null;

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUser(TENANT_ID, userId);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Get User, message=Invalid userId");
	}

	@Test
	public void getUser_UserIdIsEmpty() {
		String userId = "";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUser(TENANT_ID, userId);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Get User, message=Invalid userId");
	}

	@Test
	public void getUser_UserIdIsBlank() {
		String userId = " ";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUser(TENANT_ID, userId);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Get User, message=Invalid userId");
	}

	@Test
	public void getUserAffiliations_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserAffiliations(null, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID },
				"ERROR: Get Affiliations, message=Invalid tenantId");
	}

	@Test
	public void getUserAffiliations_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserAffiliations(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Get Affiliations, message=Invalid userId");
	}

	@Test
	public void getUserAttributes_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserAttributes(null, USER_ID, "static");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID, 
						RestConstants.ATTRIBUTE_TYPE, "static" }, 
				"ERROR: Get Attributes, message=Invalid tenantId");
	}

	@Test
	public void getUserAttribute_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserAttributes(TENANT_ID, null, "static");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.ATTRIBUTE_TYPE, "static" },
				"ERROR: Get Attributes, message=Invalid userId");
	}

	@Test
	public void getUserAttributes_AttributeTypeIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserAttributes(TENANT_ID, USER_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A },
				"ERROR: Get Attributes, message=Invalid attributeType");
	}

	@Test
	public void getUserLists_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserLists(null, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID },
				"ERROR: Get Lists, message=Invalid tenantId");
	}

	@Test
	public void getUserLists_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.getUserLists(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Get Lists, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUser_TenantIdIsNull() {
		String tenantId = null;

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(tenantId, USER_ID, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID, 
						RestConstants.USER_DATA + ".userType", "person", 
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A }, 
				"ERROR: Put User, message=Invalid tenantId");
	}

	@Test
	public void addOrOverwriteUser_TenantIdIsEmpty() {
		String tenantId = "";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(tenantId, USER_ID, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID, 
						RestConstants.USER_DATA + ".userType", "person", 
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A }, 
				"ERROR: Put User, message=Invalid tenantId");
	}

	@Test
	public void addOrOverwriteUser_TenantIdIsBlank() {
		String tenantId = " ";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(tenantId, USER_ID, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID, 
						RestConstants.USER_DATA + ".userType", "person", 
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A }, 
				"ERROR: Put User, message=Invalid tenantId");
	}

	@Test
	public void addOrOverwriteUser_UserIdIsNull() {
		String userLoginId = null;

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.USER_DATA + ".userType", "person",
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A },
				"ERROR: Put User, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUser_UserIdIsEmpty() {
		String userLoginId = "";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.USER_DATA + ".userType", "person",
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A },
				"ERROR: Put User, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUser_UserIdIsBlank() {
		String userLoginId = " ";

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(TENANT_ID, userLoginId, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.USER_DATA + ".userType", "person",
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A },
				"ERROR: Put User, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUser_UserDataIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(TENANT_ID, USER_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "User data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_DATA, Constants.TRACING_N_A },
				"ERROR: Put User, message=User data missing.");
	}

	@Test
	public void addOrOverwriteUser_UserTypeIsMissing() {
		UserData userData = new UserData();

		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUser(TENANT_ID, USER_ID, userData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "userType missing in User Data.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_DATA + ".userType", Constants.TRACING_N_A,
						RestConstants.USER_DATA + ".staticAttributes", Constants.TRACING_N_A },
				"ERROR: Put User, message=userType missing in User Data.");
	}

	@Test
	public void deleteUserAttributes_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUserAttributes(null, USER_ID, "static");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A },
				"ERROR: Delete Attributes, message=Invalid tenantId");
	}

	@Test
	public void deleteUserAttributes_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUserAttributes(TENANT_ID, null, "static");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A },
				"ERROR: Delete Attributes, message=Invalid userId");
	}

	@Test
	public void deleteUserAttributes_AttributeTypeIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUserAttributes(TENANT_ID, USER_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A },
				"ERROR: Delete Attributes, message=Invalid attributeType");
	}

	@Test
	public void deleteUserAttributes_AttributeTypeIsUnknown() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUserAttributes(TENANT_ID, USER_ID, "notstatic");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Unknown attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "notstatic" },
				"ERROR: Delete Attributes, message=Unknown attributeType");
	}

	@Test
	public void addOrOverwriteUserAttributes_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAttributes(null, USER_ID, "static", attributes);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE },
				"ERROR: Put Attributes, message=Invalid tenantId");
	}

	@Test
	public void addOrOverwriteUserAttributes_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, null, "static", attributes);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE },
				"ERROR: Put Attributes, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUserAttributes_AttributeTypeIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, USER_ID, null, attributes);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE },
				"ERROR: Put Attributes, message=Invalid attributeType");
	}

	@Test
	public void addOrOverwriteUserAttributes_AttributeTypeIsUnknown() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, USER_ID, "abc", attributes);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Unknown attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "abc",
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE },
				"ERROR: Put Attributes, message=Unknown attributeType");
	}

	@Test
	public void addOrOverwriteUserAttributes_AttributeDataIsMissing() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, USER_ID, "static", null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Attributes data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static", 
						RestConstants.ATTRIBUTES, Constants.TRACING_N_A },
				"ERROR: Put Attributes, message=Attributes data missing."		);
	}

	@Test
	public void addOrOverwriteUserAttributes_AttributeDataIsEmpty() {
		Map<String, String> attributes = new HashMap<String, String>();
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, USER_ID, "static", attributes);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Attributes data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static", 
						RestConstants.ATTRIBUTES, Constants.TRACING_N_A },
				"ERROR: Put Attributes, message=Attributes data missing.");
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(null, USER_ID, "static", attributes, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE, 
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Attributes, message=Invalid tenantId");
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, null, "static", attributes, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE,
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Attributes, message=Invalid userId");
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_AttributeTypeIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, null, attributes, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, Constants.TRACING_N_A,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE, 
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Attributes, message=Invalid attributeType");
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_AttributeTypeIsUnknown() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, "abc", attributes, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Unknown attributeType");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "abc",
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE, 
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Attributes, message=Unknown attributeType");
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_AttributeDataIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, "static", null, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Attributes data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static", 
						RestConstants.ATTRIBUTES, Constants.TRACING_N_A,
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Attributes, message=Attributes data missing.");
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_OperationIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, "static", attributes, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static",
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Attributes, message=" + RestConstants.ERROR_INVALID_OPERATION);
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_OperationIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, "static", attributes, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static",
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Attributes, message=" + RestConstants.ERROR_INVALID_OPERATION);
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_WrongOperation() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, "static", attributes, "adddfd");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static",
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.FIRST_NAME, FIRST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.LAST_NAME, LAST_NAME,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.EMAIL, EMAIL,
						RestConstants.ATTRIBUTES + "." + KernelRestServicesHelper.TELEPHONE, TELEPHONE,
						RestConstants.OPERATION, "adddfd" },
				"ERROR: Post Attributes, message=" + RestConstants.ERROR_UNKNOWN_OPERATION);
	}

	@Test
	public void addRemoveOrUpdateUserAttributes_AttributeDataIsEmpty() {
		Map<String, String> attributes = new HashMap<String, String>();
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_ID, "static", attributes, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Attributes data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.ATTRIBUTE_TYPE, "static", 
						RestConstants.ATTRIBUTES, Constants.TRACING_N_A,
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Attributes, message=Attributes data missing.");
	}

	@Test
	public void deleteUser_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUser(null, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Delete User, message=Invalid tenantId");
	}

	@Test
	public void deleteUser_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUser(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Delete User, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUserAffiliations_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAffiliations(null, USER_ID, affiliationData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID, 
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A },
				"ERROR: Put Affiliations, message=Invalid tenantId");
	}

	@Test
	public void addOrOverwriteUserAffiliations_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, null, affiliationData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A },
				"ERROR: Put Affiliations, message=Invalid userId");
	}

	@Test
	public void addOrOverwriteUserAffiliations_AffiliationsIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, USER_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Affiliation data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS, Constants.TRACING_N_A },
				"ERROR: Put Affiliations, message=Affiliation data missing.");
	}

	@Test
	public void addOrOverwriteUserAffiliations_AffiliationsIsEmpty() {
		UserAffiliations affiliationData = new UserAffiliations();
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, USER_ID, affiliationData);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Affiliation data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A },
				"ERROR: Put Affiliations, message=Affiliation data missing.");
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(null, USER_ID, affiliationData, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A,
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Affiliations, message=Invalid tenantId");
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, null, affiliationData, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A, 
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A,
						RestConstants.OPERATION, "add" }, 
				"ERROR: Post Affiliations, message=Invalid userId");
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_AffiliationsIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, USER_ID, null, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Affiliation data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS, Constants.TRACING_N_A, 
						RestConstants.OPERATION, "add" },
				"ERROR: Post Affiliations, message=Affiliation data missing.");
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_AffiliationsIsEmpty() {
		UserAffiliations affiliationData = new UserAffiliations();
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, USER_ID, affiliationData, "add");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Affiliation data missing.");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A,
						RestConstants.OPERATION, "add" },
				"ERROR: Post Affiliations, message=Affiliation data missing.");
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_OperationIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, USER_ID, affiliationData, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Affiliations, message=" + RestConstants.ERROR_INVALID_OPERATION);
	}


	@Test
	public void addRemoveOrUpdateUserAffiliations_OperationIsEmpty() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, USER_ID, affiliationData, "");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_INVALID_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID,
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A,
						RestConstants.OPERATION, Constants.TRACING_N_A },
				"ERROR: Post Affiliations, message=" + RestConstants.ERROR_INVALID_OPERATION);
	}

	@Test
	public void addRemoveOrUpdateUserAffiliations_OperationIsWrong() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, USER_ID, affiliationData, "sdfgsdf");
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, RestConstants.ERROR_UNKNOWN_OPERATION);
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, USER_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsMember0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.tenantId", TENANT_ID,
						RestConstants.USER_AFFILIATIONS + ".contactListsAccessor0.listId", LIST_ID,
						RestConstants.USER_AFFILIATIONS + ".chatGroupsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsMember", Constants.TRACING_N_A,
						RestConstants.USER_AFFILIATIONS + ".broadcastListsSender", Constants.TRACING_N_A,
						RestConstants.OPERATION, "sdfgsdf" },
				"ERROR: Post Affiliations, message=" + RestConstants.ERROR_UNKNOWN_OPERATION);
	}

	@Test
	public void deleteUserAffiliations_TenantIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUserAffiliations(null, USER_ID);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid tenantId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, Constants.TRACING_N_A, 
						RestConstants.USER_ID, USER_ID },
				"ERROR: Delete Affiliations, message=Invalid tenantId");
	}

	@Test
	public void deleteUserAffiliations_UserIdIsNull() {
		try (Scope scope = traceManager.startScopedSpan(SPAN_NAME)) {
			kernelUserRestServices.deleteUserAffiliations(TENANT_ID, null);
			fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.BAD_REQUEST, RestServicesErrorCode.INVALID_DATA, "Invalid userId");
		}

		validateSpanAttributes(
				new String[] { RestConstants.TENANT_ID, TENANT_ID, 
						RestConstants.USER_ID, Constants.TRACING_N_A },
				"ERROR: Delete Affiliations, message=Invalid userId");
	}

	private void validateSpanAttributes(String[] requestAttr, String responseDescription) {
		validateSpanAttributes(requestAttr, responseDescription, null, null);
	}

	private void validateSpanAttributes(String[] requestAttr, String responseDescription, String[] responseAttr,
			io.opencensus.trace.Status status) {

		SpanContainer spanContainer = traceHandler.waitForExportContainer(SPAN_NAME);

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
				assertTrue("The key \"" + key + "\" not found", requestAttributes.containsKey(key));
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