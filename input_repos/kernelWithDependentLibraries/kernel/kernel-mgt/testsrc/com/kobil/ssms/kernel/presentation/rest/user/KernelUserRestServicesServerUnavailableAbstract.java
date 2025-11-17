package com.kobil.ssms.kernel.presentation.rest.user;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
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
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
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
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;
import com.kobil.ssms.test.ABSSyncUnitTestUtils;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**We use a wrong URL-path for the ABS-server. The request to ABS will run into timeout and SSMS receives a http-503 (Server unavailable) from the underlying Rest client.
 * This detailed error number is swallowed by SSMS, when it tries to contact a fallback server (which is not configured).
 * <br>Note: In this scenario no WebApplicationException is thrown, instead response contains http-404 or http-500.
 * <br>Note: These tests can only be run as separate test class. JF was not able to initialize the SsmsDataSyncTaskHandler.servers to the required wrong URL, when tests, that shall reach ABS, are also run.
 * @author Joachim Frank
 */
@RunWith(Arquillian.class)
public abstract class KernelUserRestServicesServerUnavailableAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
        return new Class<?>[]{producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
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
    private TenantContext tenantCtx;

    @Inject
    private UserManager userManager;

    private static boolean firstTest = true;
    
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	private static String urlAddressBookServer;

	private static final String USER_LOGIN_ID = "doesNotMatter";

    private static final String TENANT_ID = KernelRestServicesHelper.TENANT_ID;

	private static final String ERR_MSG = "SyncTaskProcess error, Internal Server Error.";
	
    public static void setupBeforeDatabaseInitialization() throws Exception {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
        SettingsProducer.setMgtRunning(true);
    }
    
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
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
			urlAddressBookServer = "https://not.existing.host.com/addressbook";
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
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

    @Test
    public void getUser() throws Exception {
    	Response response = kernelUserRestServices.getUser(TENANT_ID, USER_LOGIN_ID);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }


    @Test
    public void getUserAffiliations() {
    	Response response = kernelUserRestServices.getUserAffiliations(TENANT_ID, USER_LOGIN_ID);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void getUserAttributes() throws Exception {
     	Response response = kernelUserRestServices.getUserAttributes(TENANT_ID, USER_LOGIN_ID, "static");
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void getUserLists() throws Exception {
    	Response response = kernelUserRestServices.getUserLists(TENANT_ID, USER_LOGIN_ID);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void addOrOverwriteUser() throws Exception {
	    Response response = kernelUserRestServices.addOrOverwriteUser(TENANT_ID, USER_LOGIN_ID, KernelRestServicesHelper.setupUserData());
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void deleteUserAttributes() throws Exception {
   		Response response = kernelUserRestServices.deleteUserAttributes(TENANT_ID, USER_LOGIN_ID, "static");
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void addOrOverwriteUserAttributes() throws Exception {
    	String userLoginId1 = "addOrOverwriteUserAttributes";
    	userManager.addUser(userLoginId1);
    	Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", null, "0123456789");

        Response response = kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, userLoginId1, "static", attributes);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void addRemoveOrUpdateUserAttributes() throws Exception {
    	String userLoginId1 = "addRemoveOrUpdateUserAttributes";
    	userManager.addUser(userLoginId1);
        Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test1", "user1", "user1@kobil.com", "012345678");

        Response response = kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, userLoginId1, "static", attributes, "add");
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);	
    }

    @Test
    public void deleteUser() throws Exception {
        Response response = kernelUserRestServices.deleteUser(TENANT_ID, USER_LOGIN_ID);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void addOrOverwriteUserAffiliations() throws Exception {
    	String userLoginId1 = "addOrOverwriteUserAffiliations";
    	userManager.addUser(userLoginId1);

        UserAffiliations affiliationData = new UserAffiliations();

        List<ListID> members = new ArrayList<>();
        ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
        members.add(contactListsMember);
        affiliationData.setContactListsMember(members);

        List<ListID> accessors = new ArrayList<>();
        ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
        accessors.add(contactListsAccessor);
        affiliationData.setContactListsAccessor(accessors);

        Response response = kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, userLoginId1, affiliationData);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void addRemoveOrUpdateUserAffiliations() throws Exception {
    	String userLoginId1 = "addRemoveOrUpdateUserAffiliations";
    	userManager.addUser(userLoginId1);

        List<ListID> members = new ArrayList<>();
        ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
        members.add(contactListsMember);

        List<ListID> accessors = new ArrayList<>();
        ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
        accessors.add(contactListsAccessor);

        UserAffiliations affiliationData = new UserAffiliations();
        affiliationData.setContactListsMember(members);
        affiliationData.setContactListsAccessor(accessors);

        Response response = kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, userLoginId1, affiliationData, "add");
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }

    @Test
    public void deleteUserAffiliations() throws Exception {
        Response response = kernelUserRestServices.deleteUserAffiliations(TENANT_ID, USER_LOGIN_ID);
        KernelRestServicesHelper.validateErrorResponse(response, Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
    }
}
