package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.apache.commons.lang.reflect.FieldUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.AdvancedSettingsWsProxy;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.KernelModuleControlMgt;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.cert.KernelCertificateLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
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
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.request.RequestsStatisticsManager;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceProvider;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CalculateConfigValue;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.KernelModuleMonitor;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.jsf.settings.SettingField;
import com.kobil.ssms.kernel.presentation.jsf.settings.SettingsUtil;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantRoleHelper;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * @author Tarana Desai, Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelSettingsManagementWsAbstract {

	private static final String FAKE_MODULE = "FAKE MODULE";

	private static final String SETTING_ROWS_PER_PAGE = "Rows Per Page";
	private static final String SETTING_NON_PROXY_HOSTS = "Http Non Proxy Hosts";
	private static final String SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE = "ro Ws_perPAGE ";
	private static final String SETTING_NON_PROXY_HOSTS_WITH_DELIMITERS_AND_CASE_INSENSITIVE = "htt pNONpr_oxyHOSTs ";

	private static final String SETTING_CLUSTER_COMMUNICATION_PORT = "Cluster Communication Port";
	
	private static final String SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE = " cluste R_CommunicationPORT";

	private static final String SETTING_BANNER_TEXT = "Banner Text";
	private static final String SETTING_BANNER_TEXT_WITH_DELIMITERS_AND_CASE_INSENSITIVE = " baNNer_Te xt ";
	
	private static final KernelSettingsMaster DEFAULT_KERNEL_SETTINGS_MASTER = new KernelSettingsMaster();

	private static final int DEFAULT_ROWS_PER_PAGE = DEFAULT_KERNEL_SETTINGS_MASTER.getRowsPerPage();
	
	private static final String DEFAULT_NON_PROXY_HOSTS = DEFAULT_KERNEL_SETTINGS_MASTER.getHttpNonProxyHosts();

	private static final int DEFAULT_CLUSTER_COMMUNICATION_PORT = DEFAULT_KERNEL_SETTINGS_MASTER.getClusterCommunicationPort();
	
	private static final String DEFAULT_BANNER_TEXT = DEFAULT_KERNEL_SETTINGS_MASTER.getBannerText();
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class,
				UserPropertyLogic.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, ITTestAuditingLogic.class, KernelCommunicationLogic.class,
				MembershipLogic.class, KernelSettingsProducer.class, LocalConfigProvider.class,
				CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
				LicenceService.class, ServerLogic.class, UpdateLoginDate.class, KernelAuditingLogic.class,
				KernelGroupLogic.class, RenameUserLogic.class, MonitorLogic.class, KernelModuleControlMgt.class,
				SsmsSyncServiceBuffer.class, SsmsSyncServiceProvider.class,
				CalculateConfigValue.class, SyncServicesMonitor.class, DbTextResources.class,
				KernelAuditingWSLogicWrapper.class, KernelUserGroupLogic.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class, AdvancedSettingsWsProxy.class,
				TestTraceManager.class, SpanInformationLogicKernel.class, KernelCVCertificateLogic.class,
				LocaleBean.class, KernelCVCertificateLogic.class, LocaleBean.class, KernelTenantRoleHelper.class,
				KernelRoleLogic.class, JSFKernelBean.class, TenantContextMock.class, DefaultTenant.class,
				TenantManager.class, IamSettingsProducer.class, IamLogin.class, SsmsTasksManager.class, SsmsMonitorManager.class,
				KernelModuleMonitor.class, RequestsStatisticsManager.class, EventRequestLogic.class,
				SettingsProducer.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	private UserManager userManager;
	
	@Inject
	private EntityManager em;
	
	private static boolean firstRun = true;

	@Inject
	private UserSession userSession;

	@Inject
	KernelGroupLogic kernelGroupLogic;

	@Inject
	RenameUserLogic renameUserLogic;

	@Inject
	KernelSettings kernelSettings;

	@Inject
	MonitorLogic monitorLogic;

	@Inject
	ModuleManager moduleManager;

	@Inject
	DbTextResources dbTextResources;

	@Inject
	KernelAuditingWSLogicWrapper kernelAuditingWSLogicWrapper;

	@Inject
	TenantContext tenantCtx;

	@Inject
	TenantManager tenantManager;
	
	@Inject
	MasterTenant masterTenant;

	@Inject
	AdvancedSettingsWsProxy advancedSettingsWsProxy;
	
	@Inject
	KernelConfigLogic kernelConfigLogic;
	
	@Inject
	KernelTenantRoleHelper kernelTenantRoleHelper;
	
	@Inject
	KernelTenantLogic kernelTenantLogic;
	
	@Inject
	KernelRoleLogic kernelRoleLogic;

	@Inject
	X509CertificateLogic x509CertificateLogic;
	
	@Inject
	KernelSettingsProducer kernelSettingsProducer;
	
	@Inject
	SettingsProducer settingsProducer;
	
	@Inject
	RolePermissionAssignment rolePermissionAssignment;
	
	private KernelManagementWs kernelManagementWs;
	
	static String SUB_TENANT = "subTenant1";
	static UUID SUB_TENANT_UUID;
	
	KernelRole kernelRole;

	protected static void setupBeforeDatabaseInitialization() throws Exception {
	}
	
	 @BeforeClass
     public static void setupClass() {
		 firstRun = true;
		 UnitTestUtils.ensureIaikIsInstalled();
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;
			SUB_TENANT_UUID = addTenantIntoDB(SUB_TENANT);
		}
		kernelRole = kernelRoleLogic.getKernelRolesByName("SUPER_ADMIN").get(0);
		userSession.setRole(kernelRole);
		userSession.loginEscape();
	//	ReflectionUtils.setPrivateField(userSession, "commonName", kernelRole.getRole());
		kernelManagementWs = setupKernelManagementWs();
		tenantCtx.switchTenant(masterTenant.getKsTenantId());
	}

	@After
	public void tearDown() {
		try {
			revertAdvancedSettings();
		} catch (KernelManagementWSFault e) {
			e.printStackTrace();
		}
		EntityManagerHelper.close(em);
	}
	
	private void revertAdvancedSettings() throws KernelManagementWSFault {
		
		List<SetAdvancedSettingParam> params = new ArrayList<>();
		
		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue(String.valueOf(DEFAULT_KERNEL_SETTINGS_MASTER.getRowsPerPage()));
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_BANNER_TEXT));
		setAdvancedSettingParam2.setValue(DEFAULT_KERNEL_SETTINGS_MASTER.getBannerText());
		SetAdvancedSettingParam setAdvancedSettingParam3 = new SetAdvancedSettingParam();
		setAdvancedSettingParam3
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam3.setValue(String.valueOf(DEFAULT_KERNEL_SETTINGS_MASTER.getClusterCommunicationPort()));

		SetAdvancedSettingParam setAdvancedSettingParam4 = new SetAdvancedSettingParam();
		setAdvancedSettingParam4
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_NON_PROXY_HOSTS));
		setAdvancedSettingParam4.setValue(String.valueOf(DEFAULT_KERNEL_SETTINGS_MASTER.getHttpNonProxyHosts()));
		
		params.add(setAdvancedSettingParam1);
		params.add(setAdvancedSettingParam2);
		if(tenantCtx.isCurrentTenantMaster()) {
			params.add(setAdvancedSettingParam3);
			params.add(setAdvancedSettingParam4);
		}

		kernelManagementWs.setAdvancedSettings(params);
		
	}

	@Test
	public void getAdvancedSetting_invalid_module_id() throws Exception {

		SettingParam settingParam = new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSetting_setting_does_not_exists() throws Exception {

		String notExistingVariableName = "Not Exisiting Adv Setting";
		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, notExistingVariableName);

		try {
			kernelManagementWs.getAdvancedSetting(settingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSetting_success() throws Exception {

		SettingParam settingParam = new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE);
		String advancedSettingValue = kernelManagementWs.getAdvancedSetting(settingParam);

		assertEquals("Incorrect Advanced setting's value", kernelSettings.getRowsPerPage(),
				Integer.parseInt(advancedSettingValue));

		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSettings_invalid_module_id() throws Exception {

		List<SettingParam> params = Arrays.asList(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE),
				new SettingParam(FAKE_MODULE, SETTING_CLUSTER_COMMUNICATION_PORT));
		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSettings_setting_does_not_exists() throws Exception {

		String notExistingVariableName = "Not Exisiting Adv Setting";
		List<SettingParam> params = Arrays.asList(new SettingParam(KernelModuleControl.ID, notExistingVariableName));

		try {
			kernelManagementWs.getAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getAdvancedSettings_success() throws Exception {

		List<SettingParam> params = Arrays.asList(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE),
				new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE));

		List<AdvancedSettingDto> advancedSettingValues = kernelManagementWs.getAdvancedSettings(params);

		assertEquals("Incorrect Advanced setting's length", params.size(), advancedSettingValues.size());
		assertTrue("Does NOT contain expected setting", advancedSettingValues.stream()
				.anyMatch(setting -> setting.getSettingName().equals(SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE)));
		assertTrue("Does NOT contain expected setting", advancedSettingValues.stream()
				.anyMatch(setting -> setting.getSettingName().equals(SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE)));

		for (AdvancedSettingDto dto : advancedSettingValues) {
			if (dto.getSettingName().equals(SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE)) {
				assertEquals("Incorrect Advanced setting's value", kernelSettings.getRowsPerPage(),
						Integer.valueOf(dto.getValue()).intValue());
			}
			if (dto.getSettingName().equals(SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE)) {
				assertEquals("Incorrect Advanced setting's value", kernelSettings.getClusterCommunicationPort(),
						Integer.valueOf(dto.getValue()).intValue());
			}
		}
	}
	
	@Test
	public void setAdvancedSettingMaster_invalid_format() throws Exception {

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("XYZ");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Error, wrong parameter value for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingMaster_invalid_module_id() throws Exception {

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingMaster_setting_does_not_exists() throws Exception {

		String notExistingVariableName = "Not Exisiting Adv Setting";
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, notExistingVariableName));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingMaster_success() throws Exception {

		assertEquals("Incorrect Advanced setting's default value", DEFAULT_ROWS_PER_PAGE,
				kernelSettings.getRowsPerPage());

		String newRowsPerPage = "999";

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
		setAdvancedSettingParam.setValue(newRowsPerPage);

		kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);

		assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newRowsPerPage),
				kernelSettings.getRowsPerPage());

		String newRowsPerPageFromDatabase = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		assertEquals("Incorrect Advanced setting's value at database", newRowsPerPage, newRowsPerPageFromDatabase);
	}

	@Test
	public void setAdvancedSettingsMaster_invalid_format() throws Exception {

		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue("invalid format");
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue("9999");
		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Error, wrong parameter value for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingsMaster_invalid_module_id() throws Exception {

		String newRowsPerPage = "999";
		String newPort = "9999";

		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue(newRowsPerPage);
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue(newPort);

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingsMaster_setting_does_not_exists() throws Exception {

		String notExistingVariableName = "Not Exisiting Adv Setting";
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, notExistingVariableName));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingsMaster_success() throws Exception {

			assertEquals("Incorrect Advanced setting's default value", DEFAULT_ROWS_PER_PAGE,
					kernelSettings.getRowsPerPage());
			assertEquals("Incorrect Advanced setting's default value", DEFAULT_CLUSTER_COMMUNICATION_PORT,
					kernelSettings.getClusterCommunicationPort());

			String newRowsPerPage = "999";
			String newPort = "9999";

			SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
			setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam1.setValue(newRowsPerPage);
			SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
			setAdvancedSettingParam2
					.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam2.setValue(newPort);

			List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

			kernelManagementWs.setAdvancedSettings(params);

			assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newRowsPerPage),
					kernelSettings.getRowsPerPage());
			assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newPort),
					kernelSettings.getClusterCommunicationPort());

			String newRowsPerPageFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
			assertEquals("Incorrect Advanced setting's value at database", newRowsPerPage, newRowsPerPageFromDatabase);

			String newPortFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
			assertEquals("Incorrect Advanced setting's value at database", newPort, newPortFromDatabase);
	}
	
	@Test
	public void setAdvancedSettingSubTenant_invalid_format() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("XYZ");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Error, wrong parameter value for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingSubTenant_invalid_module_id() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingSubTenant_setting_does_not_exists() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		String notExistingVariableName = "Not Exisiting Adv Setting";
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, notExistingVariableName));
		setAdvancedSettingParam.setValue("999");

		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingSubTenant_success() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		assertEquals("Incorrect Advanced setting's default value", DEFAULT_ROWS_PER_PAGE,
				kernelSettings.getRowsPerPage());

		String newRowsPerPage = "999";

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
		setAdvancedSettingParam.setValue(newRowsPerPage);

		kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);

		assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newRowsPerPage),
				kernelSettings.getRowsPerPage());

		String newRowsPerPageFromDatabase = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		assertEquals("Incorrect Advanced setting's value at database", newRowsPerPage, newRowsPerPageFromDatabase);
	}
	
	@Test
	public void setAdvancedSettingSubTenant_notAllowed() throws KernelManagementWSFault {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		assertEquals("Incorrect Advanced setting's default value", DEFAULT_CLUSTER_COMMUNICATION_PORT,
				kernelSettings.getClusterCommunicationPort());

		String newPort = "9999";

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam.setValue(newPort);


		try {
			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			fail("Exception MUST BE thrown because we update master-only setting by subTenant!!!");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect ErrorCode", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect Error Message",
					"Error, setting name does not exist: " + SETTING_CLUSTER_COMMUNICATION_PORT, e.getMessage());
		}
		
		tenantCtx.switchTenant(masterTenant.getKsTenantId());

		String newPortFromDatabase = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		assertEquals("Incorrect Advanced setting's value at database", DEFAULT_CLUSTER_COMMUNICATION_PORT,
				Integer.parseInt(newPortFromDatabase));
	}

	@Test
	public void setAdvancedSettingsSubTenant_invalid_format() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue("invalid format");
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue("9999");
		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_FORMAT, e.getErrorCode());
			assertEquals("Error, wrong parameter value for " + SETTING_ROWS_PER_PAGE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingsSubTenant_invalid_module_id() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		String newRowsPerPage = "999";
		String newPort = "9999";

		SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
		setAdvancedSettingParam1.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_ROWS_PER_PAGE));
		setAdvancedSettingParam1.setValue(newRowsPerPage);
		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2.setSettingParam(new SettingParam(FAKE_MODULE, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue(newPort);

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.INVALID_MODULE_ID, e.getErrorCode());
			assertEquals("wrong error message", "Error, invalid Module " + FAKE_MODULE, e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void setAdvancedSettingsSubTenant_setting_does_not_exists() throws Exception {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		String notExistingVariableName = "Not Exisiting Adv Setting";
		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, notExistingVariableName));
		setAdvancedSettingParam.setValue("999");

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Error, setting name does not exist: " + notExistingVariableName, e.getMessage());
		}
		// Validation of audit data not needed here
	}
	
	@Test
	public void setAdvancedSettingsSubTenant_success() throws Exception {

			tenantCtx.switchTenant(SUB_TENANT_UUID);

			assertEquals("Incorrect Advanced setting's default value", DEFAULT_ROWS_PER_PAGE,
					kernelSettings.getRowsPerPage());
			assertEquals("Incorrect Advanced setting's default value", DEFAULT_BANNER_TEXT,
					kernelSettings.getBannerText());

			String newRowsPerPage = "999";
			String newBannerText = "newBannerText";

			SetAdvancedSettingParam setAdvancedSettingParam1 = new SetAdvancedSettingParam();
			setAdvancedSettingParam1.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam1.setValue(newRowsPerPage);
			SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
			setAdvancedSettingParam2
					.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_BANNER_TEXT_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
			setAdvancedSettingParam2.setValue(newBannerText);

			List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam1, setAdvancedSettingParam2);

			kernelManagementWs.setAdvancedSettings(params);

			assertEquals("Incorrect Advanced setting's value", Integer.parseInt(newRowsPerPage),
					kernelSettings.getRowsPerPage());
			assertEquals("Incorrect Advanced setting's value", newBannerText,
					kernelSettings.getBannerText());

			String newRowsPerPageFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_ROWS_PER_PAGE));
			assertEquals("Incorrect Advanced setting's value at database", newRowsPerPage, newRowsPerPageFromDatabase);

			String newBannerFromDatabase = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_BANNER_TEXT));
			assertEquals("Incorrect Advanced setting's value at database", newBannerText, newBannerFromDatabase);
	}

	@Test
	public void setAdvancedSettingsSubTenant_notAllowed() throws KernelManagementWSFault {

		tenantCtx.switchTenant(SUB_TENANT_UUID);

		assertEquals("Incorrect Advanced setting's default value", DEFAULT_CLUSTER_COMMUNICATION_PORT,
				kernelSettings.getClusterCommunicationPort());

		String newPort = "9999";

		SetAdvancedSettingParam setAdvancedSettingParam2 = new SetAdvancedSettingParam();
		setAdvancedSettingParam2
				.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		setAdvancedSettingParam2.setValue(newPort);

		List<SetAdvancedSettingParam> params = Arrays.asList(setAdvancedSettingParam2);

		try {
			kernelManagementWs.setAdvancedSettings(params);
			fail("Exception MUST BE thrown because we update master-only setting by subTenant!!!");
		} catch (KernelManagementWSFault e) {
			assertEquals("Incorrect ErrorCode", ErrorCodes.PARAMETER_INVALID, e.getErrorCode());
			assertEquals("Incorrect Error Message",
					"Error, setting name does not exist: " + SETTING_CLUSTER_COMMUNICATION_PORT, e.getMessage());
		}
		
		tenantCtx.switchTenant(masterTenant.getKsTenantId());

		String newPortFromDatabase = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_CLUSTER_COMMUNICATION_PORT));
		assertEquals("Incorrect Advanced setting's value at database", DEFAULT_CLUSTER_COMMUNICATION_PORT,
				Integer.parseInt(newPortFromDatabase));
	}
	
	@Test
	public void setAdvancedSettingMasterNonProxyHosts_success() throws Exception {

		assertEquals("Incorrect Advanced setting's default value", DEFAULT_NON_PROXY_HOSTS, kernelSettings.getHttpNonProxyHosts());

		String newHttpNonProxyHosts = "*";

		SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
		setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, SETTING_NON_PROXY_HOSTS_WITH_DELIMITERS_AND_CASE_INSENSITIVE));
		setAdvancedSettingParam.setValue(newHttpNonProxyHosts);

		kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);

		assertEquals("Incorrect Advanced setting's value", newHttpNonProxyHosts, kernelSettings.getHttpNonProxyHosts());

		String newHttpNonProxyHostsFromDB = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, SETTING_NON_PROXY_HOSTS));
		assertEquals("Incorrect Advanced setting's value at database", newHttpNonProxyHosts, newHttpNonProxyHostsFromDB);
	}

	@Test
	public void setAllAdvancedSettingsMaster_success() throws Exception {
		
		SettingsProducer.setMgtRunning(true);
        ModuleSettings moduleSettings = kernelSettingsProducer.getModuleSettings(); //get new settings (maybe they were updated by smb)
	
		boolean saved = kernelSettingsProducer.writeConfig(moduleSettings, false);
		assertTrue("Default setting were not saved", saved);

		KernelConfig kernelConfig = kernelConfigLogic.getKernelConfig(em, null, KernelModuleControl.ID, "kernel.settings", false);
		assertNotNull(kernelConfig);
		
		List<SettingField> values = SettingsUtil.serializeClass(moduleSettings);
		values.sort(Comparator.comparing(SettingField::getName));

		List<String> fieldsForAdditionalTest = Arrays.asList("usernameForRESTServices","passwordForRESTServices", "traceExporter", "traceExporterUrl");

		for(SettingField settingField : values) {
			if(fieldsForAdditionalTest.contains(settingField.getName())) {
				continue;
			}
			String oldValue = kernelManagementWs.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, settingField.getName()));
			String newValue = createNewValue(oldValue, settingField);

			SetAdvancedSettingParam setAdvancedSettingParam = new SetAdvancedSettingParam();
			setAdvancedSettingParam.setSettingParam(new SettingParam(KernelModuleControl.ID, settingField.getName()));
			setAdvancedSettingParam.setValue(newValue);

			kernelManagementWs.setAdvancedSetting(setAdvancedSettingParam);
			
			String newValueFromDB = kernelManagementWs
					.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, settingField.getName()));
			assertEquals("Incorrect Advanced setting's value of ["+settingField.getName()+"]at database", newValue, newValueFromDB);
		}
		
		String newValueRestUser = "NewTestRestUser";
		String newValueRestPwd = "654321";
				
		List<SetAdvancedSettingParam> paramsList = new ArrayList<>();
		SetAdvancedSettingParam setAdvancedSettingParamUser = new SetAdvancedSettingParam();
		setAdvancedSettingParamUser.setSettingParam(new SettingParam(KernelModuleControl.ID, "usernameForRESTServices"));
		setAdvancedSettingParamUser.setValue(newValueRestUser);
		paramsList.add(setAdvancedSettingParamUser);

		SetAdvancedSettingParam setAdvancedSettingParamPwd = new SetAdvancedSettingParam();
		setAdvancedSettingParamPwd.setSettingParam(new SettingParam(KernelModuleControl.ID, "passwordForRESTServices"));
		setAdvancedSettingParamPwd.setValue(newValueRestPwd);
		paramsList.add(setAdvancedSettingParamPwd);

		kernelManagementWs.setAdvancedSettings(paramsList);
		String newValueFromDB = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, "usernameForRESTServices"));
		assertEquals("Incorrect Advanced setting's value of [usernameForRESTServices] at database", newValueRestUser, newValueFromDB);

		newValueFromDB = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, "passwordForRESTServices"));
		assertEquals("Incorrect Advanced setting's value of [passwordForRESTServices]at database", newValueRestPwd, newValueFromDB);

		String newValueTraceExporter = "Jaeger";
		String newValueTraceExporterUrl = "http://127.0.0.1:14268/api/traces";

		paramsList = new ArrayList<>();
		SetAdvancedSettingParam setAdvancedSettingParamTraceExporter = new SetAdvancedSettingParam();
		setAdvancedSettingParamTraceExporter.setSettingParam(new SettingParam(KernelModuleControl.ID, "traceExporter"));
		setAdvancedSettingParamTraceExporter.setValue(newValueTraceExporter);
		paramsList.add(setAdvancedSettingParamTraceExporter);

		SetAdvancedSettingParam setAdvancedSettingParamTraceExporterUrl = new SetAdvancedSettingParam();
		setAdvancedSettingParamTraceExporterUrl.setSettingParam(new SettingParam(KernelModuleControl.ID, "traceExporterUrl"));
		setAdvancedSettingParamTraceExporterUrl.setValue(newValueTraceExporterUrl);
		paramsList.add(setAdvancedSettingParamTraceExporterUrl);

		kernelManagementWs.setAdvancedSettings(paramsList);
		newValueFromDB = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, "traceExporter"));
		assertEquals("Incorrect Advanced setting's value of [traceExporter] at database", newValueTraceExporter, newValueFromDB);

		newValueFromDB = kernelManagementWs
				.getAdvancedSetting(new SettingParam(KernelModuleControl.ID, "traceExporterUrl"));
		assertEquals("Incorrect Advanced setting's value of [traceExporterUrl]at database", newValueTraceExporterUrl, newValueFromDB);
	}

	private String createNewValue(String oldValue, SettingField settingField) {
		String newValue = oldValue;
		System.out.println("Process setting: " + settingField.getName());
		if (settingField.getName().contains("url")) {
			newValue = "http://"+settingField.getName()+".my";
		} else if ("traceSampler".equals(settingField.getName())) {
			newValue = "Always";
		} else if ("logLevel".equals(settingField.getName())) {
			newValue = "TRACE";
		} else if ("serverTimeZone".equals(settingField.getName())) {
			newValue = "Europe/Kiev";
		} else if(String.class.equals(settingField.getField().getType())) {
			newValue += "_Sufix";
		} else if(Integer.class.equals(settingField.getField().getType()) || int.class.equals(settingField.getField().getType())) {
			newValue = ""+ (Integer.parseInt(newValue) + 1);
		} else if(Boolean.class.equals(settingField.getField().getType())) {
			newValue = ""+ !Boolean.parseBoolean(newValue);
		} 
		return newValue;
	}

	private KernelManagementWs setupKernelManagementWs() throws Exception {
		KernelManagementWs kernelManagementWs = new KernelManagementWs();
		kernelManagementWs.userSession = userSession;
		X509CertificateLogic x509CertificateLogic = new X509CertificateLogic();
		ReflectionUtils.setSuperclassPrivateField(X509CertificateLogic.class, x509CertificateLogic, "em", em);
		ReflectionUtils.setPrivateField(x509CertificateLogic, "tenantCtx", tenantCtx);
		KernelCertificateLogic kernelCertificateLogic = new KernelCertificateLogic();
		ReflectionUtils.setPrivateField(kernelCertificateLogic, "x509CertificateLogic", x509CertificateLogic);
		kernelManagementWs.kernelCertificateLogic = kernelCertificateLogic;
		kernelManagementWs.userManager = userManager;
		kernelManagementWs.kernelGroupLogic = kernelGroupLogic;
		kernelManagementWs.renameUserLogic = renameUserLogic;
		kernelManagementWs.monitorLogic = monitorLogic;
		kernelManagementWs.kernelAuditingWSLogicWrapper = kernelAuditingWSLogicWrapper;
		kernelManagementWs.moduleManager = moduleManager;
		kernelManagementWs.advancedSettingsWsProxy = advancedSettingsWsProxy;
		kernelManagementWs.dbTextResources = dbTextResources;
		kernelManagementWs.tenantCtx = tenantCtx;
		kernelManagementWs.kernelConfigLogic = kernelConfigLogic;
		kernelManagementWs.kernelTenantLogic = kernelTenantLogic;
		kernelManagementWs.tenantManager = tenantManager;
//		fakeAsmInterface(kernelTenantRoleHelper);
		kernelManagementWs.kernelTenantRoleHelper = kernelTenantRoleHelper;
		kernelManagementWs.kernelRoleLogic = kernelRoleLogic;
		FieldUtils.writeField(kernelManagementWs.advancedSettingsWsProxy, "triggerSettingsUpdate", false, Boolean.TRUE);
		ReflectionUtils.setPrivateField(kernelManagementWs, "kernelSettings", new KernelSettingsMaster());
		return kernelManagementWs;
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
}
