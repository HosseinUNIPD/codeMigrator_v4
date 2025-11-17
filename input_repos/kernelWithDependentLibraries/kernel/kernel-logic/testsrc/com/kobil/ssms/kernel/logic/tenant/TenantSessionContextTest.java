package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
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
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.utils.ReflectionUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

@RunWith(Arquillian.class)
public class TenantSessionContextTest {

    public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
        return new Class<?>[] { producerClass, CommunicationManager.class, EntityTransactionInterceptor.class,
                InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
                KernelCommunicationLogic.class, KernelConfigLogic.class, KernelJunitTestAuditingLogic.class,
                KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
                LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
                MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
                RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
                TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
                X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class,
                TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
                KernelCVCertificateLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

    @Deployment
    public static JavaArchive createTestArchive() {
        return ShrinkWrap
                .create(JavaArchive.class, "test.jar")
                .addClasses(addDependencies(EntityManagerHSQLProducer.class))
                .addAsManifestResource(
                        new ByteArrayAsset(
                                ("<beans><interceptors><class>"
                                        + EntityTransactionInterceptor.class.getName()
                                        + "</class></interceptors></beans>")
                                        .getBytes()),
                        ArchivePaths.create("beans.xml"));
    }

    TenantSessionContext tenantContext;

    DefaultTenant defaultTenant;

    @Before
    public void setupMock() {
    	defaultTenant = mock(DefaultTenant.class);
    }

    @Test(expected = RuntimeException.class)
    public void getCurrentKsTenantID_Exception() throws KernelTenantException {
        Mockito.when(defaultTenant.get()).thenReturn(null);

        tenantContext = new TenantSessionContext();
        ReflectionUtils.setPrivateField(tenantContext, "defaultTenant", defaultTenant);

        tenantContext.getCurrentTenant().getId();
    }

    @Test
    public void getCurrentKsTenantID() throws KernelTenantException {
        KernelTenant kernelTenant = new KernelTenant();
        UUID ksTenantId = UUID.randomUUID();
        kernelTenant.setId(ksTenantId);

        tenantContext = new TenantSessionContext();
        ReflectionUtils.setPrivateField(tenantContext, "currentTenant", kernelTenant);

        UUID actualKsTenantID = tenantContext.getCurrentTenant().getId();
        assertEquals(ksTenantId, actualKsTenantID);
    }

    @Test(expected = RuntimeException.class)
    public void getCurrentTenantLoginId_Exception() throws KernelTenantException {
        tenantContext = new TenantSessionContext();
        ReflectionUtils.setPrivateField(tenantContext, "currentTenant", null);

        tenantContext.getCurrentTenant().getTenantId();
    }

    @Test
    public void getCurrentTenantLoginId() throws KernelTenantException {
        KernelTenant kernelTenant = new KernelTenant();
        String tenantId = "MASTER TENANT";
        kernelTenant.setTenantId(tenantId);

        tenantContext = new TenantSessionContext();
        ReflectionUtils.setPrivateField(tenantContext, "currentTenant", kernelTenant);

        String actualTenantID = tenantContext.getCurrentTenant().getTenantId();
        assertEquals(tenantId, actualTenantID);
    }
}
