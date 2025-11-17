package com.kobil.ssms.kernel.presentation.rest;

import static org.junit.Assert.assertEquals;


import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.ws.rs.core.Response;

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
import com.kobil.ssms.kernel.logic.rest.HealtyRest;
import com.kobil.ssms.kernel.logic.rest.HealtyUtil;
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
import com.kobil.ssms.kernel.logic.syncservice.response.SsmsSyncServiceResponseBuffer;
import com.kobil.ssms.kernel.logic.syncservice.response.SyncServiceRegister;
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
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.rest.list.KernelListRestServices;
import com.kobil.ssms.kernel.presentation.rest.user.KernelUserRestServices;
import com.kobil.ssms.kernel.presentation.rest.user.UserAffiliations;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

@RunWith(Arquillian.class)
public abstract class KernelHealtyRestServicesAbstract {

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
				HealtyRest.class, HealtyUtil.class, EventRequestLogic.class, KernelGroupLogic.class,
				KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

    @Inject
    EntityManager em;

    @Inject
    TenantContext tenantCtx;


    private static boolean firstTest = true;


    @Inject
    HealtyRest healtyRest;

    private static final String TENANT_ID = "MASTER";


    public static void setupBeforeDatabaseInitialization() throws Exception {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
        SettingsProducer.setSvcRunning(true);
    }

    @Before
    public void setUp() throws Exception {
        if (firstTest == true) {
            tenantCtx.initTenantByTenantLoginId(TENANT_ID);
            firstTest = false;
        }

    }

    @After
    public void tearDown() throws Exception {
        EntityManagerHelper.close(em);
    }

    @Test
    public void livenessCallSuccess() {
        Response response = healtyRest.livenessCheck();
        assertEquals(response.getStatus(), 200);
    }

    @Test
    public void redinessCallSuccess() {
        Response response = healtyRest.readinessCheck();
        assertEquals(response.getStatus(), 200);

    }


}
