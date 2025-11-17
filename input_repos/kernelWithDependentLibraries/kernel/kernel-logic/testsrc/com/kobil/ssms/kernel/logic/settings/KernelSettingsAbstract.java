package com.kobil.ssms.kernel.logic.settings;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.*;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.group.GroupDeletionVeto;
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
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

/**
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelSettingsAbstract {
	
	public interface Function { void execute();	}

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelGroupLogic.class, GroupDeletionVeto.class,
				KernelNodeLogic.class, UserSession.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, TransactionLogic.class, RolePermissionLogic.class,
				KernelRoleLogic.class, InformationManager.class, UserPropertyLogic.class, LicenceLogic.class,
				UserRoleMgtLogic.class, UserManager.class, KernelCommunicationLogic.class, MembershipLogic.class,
				LocalConfigProvider.class, CommunicationManager.class, PathProvider.class, KernelRemoteLogic.class,
				ModuleManager.class, ServerLogic.class, LicenceService.class, KernelAuditingLogic.class,
				LocaleBean.class, SsmsAudit.class, ITTestAuditingLogic.class,
				UpdateLoginDate.class, KernelUserGroupLogic.class, TestTraceManager.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				KernelTenantLogic.class,  LocaleBean.class, SpanInformationLogicKernel.class, TenantContextMock.class,
				DefaultTenant.class, IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class,
				EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	TenantContext tenantContext;
	
	@Inject
	MasterTenant masterTenant;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;
	
	@Inject
	EntityManager em;

	private static boolean firstTest = true;
	
	static String SUB_TENANT = "subTenant1";
	static UUID SUB_TENANT_UUID;
	
	@BeforeClass
	public static void resetFirstTest() {
		firstTest = true;
	}
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
			
			SUB_TENANT_UUID = addTenantIntoDB(SUB_TENANT);
		}
		
		tenantContext.switchTenant(masterTenant.getKsTenantId());
	 }
	 
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Test
	public void verifySettingsByMaster() throws LogicLayerException, KernelUserException {
		kernelSettings.getLogLevel();
		if (!(kernelSettings instanceof KernelSettingsTenantInterface)) {
			fail("Master's kernel settings must implement KernelSettingsTenantInterface");
		}
		if (!(kernelSettings instanceof KernelSettingsMasterInterface)) {
			fail("Master's kernel settings must implement KernelSettingsMasterInterface");
		}
	}
	
	@Test
	public void verifySettingsByTenant() throws LogicLayerException, KernelUserException {
		tenantContext.switchTenant(SUB_TENANT_UUID);
		kernelSettings.getLogLevel();
		if (!(kernelSettings instanceof KernelSettingsTenantInterface)) {
			fail("SubTenant's kernel settings must implement KernelSettingsTenantInterface");
		}
		if (!(kernelSettings instanceof KernelSettingsMasterInterface)) {
			fail("SubTenant's kernel settings must implement KernelSettingsMasterInterface");
		}
	}
	
	@Test
	public void modifySettingsByMaster() throws LogicLayerException, KernelUserException {
		modifyTenantAwareSettings();
		modifyMasterOnlySettings();
	}

	@Test
	public void modifySettingsByTenant_tenantAware() throws LogicLayerException, KernelUserException, KernelTenantException {
		
		tenantContext.switchTenant(SUB_TENANT_UUID);
		try {
			modifyTenantAwareSettings();
		} catch (Throwable e) {	
			fail("SubTenant CAN modify tenant-aware advanced settings");
		}
	}

	@Test
	public void modifySettingsByTenant_masterOnly() throws LogicLayerException, KernelUserException {
		tenantContext.switchTenant(SUB_TENANT_UUID);
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setLogLevel("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setClusterCommunicationPort(55555); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setClusterRegistrationPort(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setClusterName("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setClusterResponseTimeout(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAdditionalLoggers("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setHttpProxyHost("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setHttpProxyPort(123456); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setClusterStartupRetryDelay(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setMonitoringStatisticInterval(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setMonitoringHistory(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setSpecialVariables("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setDiagnosticsMaxFileSize(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setActiveMQServerPort(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setTraceExporter("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setTraceSampler("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setTraceExporterUrl("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setProbability(0f); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setUrlsAddressBookServers("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookCertificateIgnore(true); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookTaskHandlers(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookTaskAcceptCount(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookIdleConnectionTimeoutInPool(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookUserName("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookPassword("NEW_STRING"); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookTimeoutConnect(12345); });
		modifyMasterSettingBySubtenantFailedScenario(() -> { kernelSettings.setAddressBookTimeoutRead(12345); });
	}
	
	private void modifyMasterSettingBySubtenantFailedScenario(Function function) {
		try {
			function.execute();
			fail("SubTenant cannot modify MASTER-only advanced settings");
		} catch (Throwable e) {
			assertTrue("Unexpected exception. Should be instance of AssertionError", e instanceof AssertionError);
		}
	}
	
	private UUID addTenantIntoDB(String tenantLoginId) throws KernelTenantException {
		em.getTransaction().begin();
		
		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setShared(false);
		kernelTenant.setFullName("KOBIL Systems GmbH");
		kernelTenant.setContactEmail("obeyTheRules@kobil.com");
		kernelTenant.setContactPhone("00905554443322");
		
		em.persist(kernelTenant);
		em.getTransaction().commit();
		return kernelTenant.getId();
    }
	
	private void modifyTenantAwareSettings() {
		kernelSettings.setEnableOperatorCredentialAuthentication(true);
		kernelSettings.setSoapSessionInactivityTimeout(12345);
		kernelSettings.setTableMaximumLength(12345);
		kernelSettings.setRolesEmailAddressPattern("NEW_STRING");
		kernelSettings.setServerTimeZone("NEW_STRING");
		kernelSettings.setRowsPerPage(12345);
		kernelSettings.setMaximumUsersInAutoGroup(12345);
		kernelSettings.setBannerText("NEW_STRING");
		kernelSettings.setBannerColor("NEW_STRING");
		kernelSettings.setAllowToChangeUserID(false);
		kernelSettings.setRestSessionDefaultTimeout(12345);
		kernelSettings.setEnableSSL_SessionVerification(false);
		kernelSettings.setClientInactivityTimeout(12345);
		kernelSettings.setUsernameForRESTServices("NEW_STRING");
		kernelSettings.setPasswordForRESTServices("NEW_STRING");
		kernelSettings.setTraceAuditing(true);
	}
	
	private void modifyMasterOnlySettings() {
		kernelSettings.setLogLevel("NEW_STRING");
		kernelSettings.setClusterCommunicationPort(55555);
		kernelSettings.setClusterRegistrationPort(12345);
		kernelSettings.setClusterName("NEW_STRING");
		kernelSettings.setClusterResponseTimeout(12345);
		kernelSettings.setAdditionalLoggers("NEW_STRING");
		kernelSettings.setHttpProxyHost("NEW_STRING");
		kernelSettings.setHttpProxyPort(123456);
		kernelSettings.setClusterStartupRetryDelay(12345);
		kernelSettings.setMonitoringStatisticInterval(12345);
		kernelSettings.setMonitoringHistory(12345);
		kernelSettings.setSpecialVariables("NEW_STRING");
		kernelSettings.setDiagnosticsMaxFileSize(12345);
		kernelSettings.setActiveMQServerPort(12345);
		kernelSettings.setTraceExporter("NEW_STRING");
		kernelSettings.setTraceSampler("NEW_STRING");
		kernelSettings.setTraceExporterUrl("NEW_STRING");
		kernelSettings.setProbability(0f);
		kernelSettings.setUrlsAddressBookServers("NEW_STRING");
		kernelSettings.setAddressBookCertificateIgnore(true);
		kernelSettings.setAddressBookTaskHandlers(12345);
		kernelSettings.setAddressBookTaskAcceptCount(12345);
		kernelSettings.setAddressBookIdleConnectionTimeoutInPool(12345);
		kernelSettings.setAddressBookUserName("NEW_STRING");
		kernelSettings.setAddressBookPassword("NEW_STRING");
		kernelSettings.setAddressBookTimeoutConnect(12345);
		kernelSettings.setAddressBookTimeoutRead(12345);
	}
	
}
