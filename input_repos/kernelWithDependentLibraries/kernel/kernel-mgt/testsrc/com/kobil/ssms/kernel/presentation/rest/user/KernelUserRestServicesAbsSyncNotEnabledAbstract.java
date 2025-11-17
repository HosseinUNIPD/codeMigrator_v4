package com.kobil.ssms.kernel.presentation.rest.user;

import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.ws.rs.WebApplicationException;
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
import com.kobil.ssms.kernel.logic.syncservice.user.UserAffiliationsSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.user.UserAttributesSyncTaskHandler;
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
import com.kobil.ssms.kernel.presentation.rest.RestServicesHelper;
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**We configure ABS-server's URL as null. So we disable ABS-communication.
 * <br>Note: In this scenario no WebApplicationException is thrown, instead response contains http-404 or http-500. TODO
 * @author Joachim Frank
 */
@RunWith(Arquillian.class)
public abstract class KernelUserRestServicesAbsSyncNotEnabledAbstract {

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

	private static boolean firstTest = true;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	private static final String USER_LOGIN_ID = "doesNotMatter";

    private static final String TENANT_ID = "MASTER";

	private static final String ERR_MSG = "AddressBook Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab.";
	
    public static void setupBeforeDatabaseInitialization() throws Exception {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
        SettingsProducer.setMgtRunning(true);
	}

	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			kernelSettings.setUrlsAddressBookServers(null);
			firstTest = false;
		}
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

    @Test
    public void getUser() throws Exception {
        try {
            kernelUserRestServices.getUser(TENANT_ID, USER_LOGIN_ID);
            fail("Exception expected");
        } catch (WebApplicationException e) {
        	KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
        }
    }


    @Test
    public void getUserAffiliations() {
    	try {
			kernelUserRestServices.getUserAffiliations(TENANT_ID, USER_LOGIN_ID);
            fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void getUserAttributes() throws Exception {
    	try {
			kernelUserRestServices.getUserAttributes(TENANT_ID, USER_LOGIN_ID, "static");
            fail("Exception expected");
        } catch (WebApplicationException e) {
        	KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void getUserLists() throws Exception {
    	try {
			kernelUserRestServices.getUserLists(TENANT_ID, USER_LOGIN_ID);
            fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void addOrOverwriteUser() throws Exception {
    	try {
			kernelUserRestServices.addOrOverwriteUser(TENANT_ID, USER_LOGIN_ID, KernelRestServicesHelper.setupUserData());
            fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void deleteUserAttributes() throws Exception {
    	try {
			kernelUserRestServices.deleteUserAttributes(TENANT_ID, USER_LOGIN_ID, "static");
            fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void addOrOverwriteUserAttributes() {
    	Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test", "user", null, "0123456789");
    	try {
			kernelUserRestServices.addOrOverwriteUserAttributes(TENANT_ID, USER_LOGIN_ID, "static", attributes);
            fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void addRemoveOrUpdateUserAttributes() throws Exception {
        Map<String, String> attributes = KernelRestServicesHelper.setupAttributes("test1", "user1", "user1@kobil.com", "012345678");
        try {
			kernelUserRestServices.addRemoveOrUpdateUserAttributes(TENANT_ID, USER_LOGIN_ID, "static", attributes, "add");
            fail("Exception expected");
		} catch (WebApplicationException e) {
			KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
		}
    }

    @Test
    public void deleteUser() throws Exception {
        try {
            kernelUserRestServices.deleteUser(TENANT_ID, USER_LOGIN_ID);
            fail("Exception expected");
        } catch (WebApplicationException e) {
        	KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
        }
    }

    @Test
    public void addOrOverwriteUserAffiliations() {
        UserAffiliations affiliationData = new UserAffiliations();

        List<ListID> members = new ArrayList<>();
        ListID contactListsMember = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
        members.add(contactListsMember);
        affiliationData.setContactListsMember(members);

        List<ListID> accessors = new ArrayList<>();
        ListID contactListsAccessor = new ListID("KOBIL", "9b197e00-7bbd-4df9-a674-1c90992f15d5");
        accessors.add(contactListsAccessor);
        affiliationData.setContactListsAccessor(accessors);

        try {
            kernelUserRestServices.addOrOverwriteUserAffiliations(TENANT_ID, USER_LOGIN_ID, affiliationData);
            fail("Exception expected");
        } catch (WebApplicationException e) {
        	KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
        }
    }

    @Test
    public void addRemoveOrUpdateUserAffiliations() {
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
            kernelUserRestServices.addRemoveOrUpdateUserAffiliations(TENANT_ID, USER_LOGIN_ID, affiliationData, "add");
            fail("Exception expected");
        } catch (WebApplicationException e) {
        	KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
        }
    }

    @Test
    public void deleteUserAffiliations() throws Exception {
    	try {
            kernelUserRestServices.deleteUserAffiliations(TENANT_ID, USER_LOGIN_ID);
            fail("Exception expected");
        } catch (WebApplicationException e) {
        	KernelRestServicesHelper.validateErrorResponse(e.getResponse(), Status.INTERNAL_SERVER_ERROR, RestServicesErrorCode.GENERAL_ERROR, ERR_MSG);
        }
    }
}
