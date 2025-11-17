package com.kobil.ssms.kernel.presentation.jsf.settings;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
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
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.*;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.*;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelGroupHelper;
import com.kobil.ssms.kernel.presentation.jsf.KernelNavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.jsf.common.AdvancedSearchBean;
import com.kobil.ssms.kernel.presentation.jsf.portalServices.PortalServicesBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.jboss.weld.interceptor.util.proxy.TargetInstanceProxy;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import javax.faces.application.FacesMessage;
import javax.faces.component.html.HtmlPanelGrid;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.xml.bind.JAXBException;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(Arquillian.class)
public abstract class AutoSettingsBeanAbstract extends AutoSettingsBeanBasicAbstract {
	protected static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive
				.addClasses(EntityTransactionInterceptor.class, TransactionMethodStackProducer.class,
						KernelNodeLogic.class, UserSession.class, RoleCertificateManager.class,
						KernelAuthorizationRequirements.class, X509CertificateLogic.class,
						RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
						RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class, LicenceLogic.class,
						UserRoleMgtLogic.class, UserManager.class, KernelConfigLogic.class, KernelAuditingLogic.class,
						KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
						LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class,
						ModuleManager.class, PathProvider.class, LicenceService.class, ServerLogic.class,
						ITTestAuditingLogic.class, UpdateLoginDate.class, KernelGroupLogic.class,
						KernelUserGroupLogic.class, TraceTestHandler.class, TestTraceManager.class,
						SpanInformationLogicKernel.class, KernelGroupHelper.class, LocaleBean.class, KernelCVCertificateLogic.class,
						AdvancedSearchBean.class, JSFKernelBean.class,
						TenantManager.class, KernelNavigationBean.class, AutoSettingsBean.class, PortalServicesBean.class,
						TenantContextMock.class, IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class,
						EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
						TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class)
				.addClasses(MultiTenantInjects.INJECTIONS_MOCKED)
				.addAsManifestResource(new StringAsset(("<beans><interceptors><class>"
						+ EntityTransactionInterceptor.class.getName() + "</class></interceptors></beans>")),
						ArchivePaths.create("beans.xml"));
	}
	
	@Inject
	private EntityManager em;

	@Inject
	private TenantContext tenantContext;

	@Inject
	private MasterTenant masterTenant;
	
	@Inject
	KernelSettingsProducer kernelSettingsProducer;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	private static boolean firstTest = true;
	private static final KernelSettingsMaster MASTER_KERNEL_SETTINGS_DEFAULT = new KernelSettingsMaster();
	private static final KernelSettingsTenant SUB_TENANT_KERNEL_SETTINGS_DEFAULT = new KernelSettingsTenant();
	
	static String SUB_TENANT = "subTenant1";
	static UUID SUB_TENANT_UUID;

	private static final int MASTER_KERNEL_COUNT_ADVANCED_SETTINGS_ITEMS = 51;
	private static final int SUB_TENANT_KERNEL_COUNT_ADVANCED_SETTINGS_ITEMS = 20;

	@After
	public void tearDown() throws JAXBException, SettingsException, LogicLayerException {
		revertAdvancedSettings();
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Before
	public void setUp() throws Exception {
		
		prepareMocks();
		
		tenantContext.switchTenant(masterTenant.getKsTenantId());
		
		if (firstTest == true) {
			firstTest = false;
			SUB_TENANT_UUID = addTenantIntoDB(SUB_TENANT);
			autoSettingsBean.setSettingsObject(CDIUtils.getReference(KernelSettingsProducer.class));
			kernelSettingsProducer.getModuleSettings(); // just to force master settings to be picked up in case when 1st running test will be for sub-tenant
		}
		
	 }

	@BeforeClass
	public static void setupClass() {
		firstTest = true;
	}

	@Test
	public void  getKernelSettingsByMaster_shouldSeeAll() throws Exception {
		autoSettingsBean.getHtmlTable();
		
		Object targetInstance = ((TargetInstanceProxy) autoSettingsBean).getTargetInstance();
		ModuleSettings moduleSettings = ReflectionUtils.getPrivateField(AutoSettingsBean.class, targetInstance,
				"moduleSettings");
		assertTrue("Master should see all advanced settings: master-only & tenant-aware", moduleSettings instanceof KernelSettingsMaster);
	}
	
	@Test
	public void  getKernelSettingsByTenant_shouldSeeOnlyTenantAware() throws Exception {
		tenantContext.switchTenant(SUB_TENANT_UUID);
		autoSettingsBean.getHtmlTable();
		
		Object targetInstance = ((TargetInstanceProxy) autoSettingsBean).getTargetInstance();
		ModuleSettings moduleSettings = ReflectionUtils.getPrivateField(AutoSettingsBean.class, targetInstance,
				"moduleSettings");
		assertTrue("Tenant should see only tenant-aware advanced settings", moduleSettings instanceof KernelSettingsTenant);
		assertFalse("Tenant should see only tenant-aware advanced settings", moduleSettings instanceof KernelSettingsMaster);
	}
	
	@Test
	public void modifyKernelSettingsByMaster() throws Exception {
		assertEquals("Injected kernelSettings should contain default values", MASTER_KERNEL_SETTINGS_DEFAULT.getLogLevel(),
				kernelSettings.getLogLevel());
		assertEquals("Injected kernelSettings should contain default values",
				MASTER_KERNEL_SETTINGS_DEFAULT.getTableMaximumLength(), kernelSettings.getTableMaximumLength());
		
		String newLogLevel = "DEBUG";
		int newTableMaximumLength = 777;
		autoSettingsBean.getHtmlTable();

		simulateValuesUpdateOnView("tableMaximumLength", newTableMaximumLength);
		simulateValuesUpdateOnView("logLevel", newLogLevel);
			
		String saveResult = autoSettingsBean.save();
		
		assertNull("Unexpected saveResult", saveResult);
		kernelSettings = (KernelSettings) kernelSettingsProducer.getModuleSettings();
		assertEquals("KernelSettings now must contain modified values", newLogLevel, kernelSettings.getLogLevel());
		assertEquals("KernelSettings now must contain modified values", newTableMaximumLength,
				kernelSettings.getTableMaximumLength());
	}
	
	@Test
	public void modifyKernelSettingsBySubTenant() throws Exception {
		tenantContext.switchTenant(SUB_TENANT_UUID);
		assertEquals("Injected kernelSettings should contain default values", MASTER_KERNEL_SETTINGS_DEFAULT.getLogLevel(),
				kernelSettings.getLogLevel());
		assertEquals("Injected kernelSettings should contain default values",
				SUB_TENANT_KERNEL_SETTINGS_DEFAULT.getTableMaximumLength(), kernelSettings.getTableMaximumLength());
		assertEquals("Injected kernelSettings should contain default values",
				SUB_TENANT_KERNEL_SETTINGS_DEFAULT.isEnableOperatorCredentialAuthentication(),
				kernelSettings.isEnableOperatorCredentialAuthentication());
		
		int newTableMaximumLength = 555;
		String newBannerText = "NEW_BANNER_TEXT";
			
		autoSettingsBean.getHtmlTable();

		simulateValuesUpdateOnView("tableMaximumLength", newTableMaximumLength);
		simulateValuesUpdateOnView("enableOperatorCredentialAuthentication", false);
		simulateValuesUpdateOnView("bannerText", newBannerText);
		
		String saveResult = autoSettingsBean.save();
		
		assertNull("Unexpected saveResult", saveResult);
		kernelSettings = (KernelSettings) kernelSettingsProducer.produceKernelSettings();
		assertEquals("Injected kernelSettings must contain MASTER values for master-only fields",
				MASTER_KERNEL_SETTINGS_DEFAULT.getLogLevel(), kernelSettings.getLogLevel());
		assertEquals("Injected kernelSettings must contain modified values", newTableMaximumLength,
				kernelSettings.getTableMaximumLength());
		assertEquals("Injected kernelSettings must contain modified values", false,
				kernelSettings.isEnableOperatorCredentialAuthentication());
		assertEquals("Injected kernelSettings must contain modified values", newBannerText,
				kernelSettings.getBannerText());
	}
	
	@Test
	public void modifyKernelSettings_shouldBeInteger_failure() throws Exception {
		assertEquals("Injected kernelSettings should contain default values",
				MASTER_KERNEL_SETTINGS_DEFAULT.getTableMaximumLength(), kernelSettings.getTableMaximumLength());
		
		String newTableMaximumLength = "blah-blah";

		autoSettingsBean.getHtmlTable();
		
		simulateValuesUpdateOnView("tableMaximumLength", newTableMaximumLength);

		String saveResult = autoSettingsBean.save();

		assertEquals("Unexpected saveResult", "error", saveResult);
		verify(facesContext, times(1)).addMessage(Matchers.isNull(String.class), facesMsgCaptor.capture());
		assertEquals("Unexpected msg format", "Saving settings failed!", facesMsgCaptor.getValue().getSummary());
		assertEquals("Unexpected msg format", FacesMessage.SEVERITY_ERROR, facesMsgCaptor.getValue().getSeverity());
		assertEquals("Injected kernelSettings should contain default values",
				MASTER_KERNEL_SETTINGS_DEFAULT.getTableMaximumLength(), kernelSettings.getTableMaximumLength());
	}
	
	@Test
	public void modifyKernelSettings_shouldBeString_failure() throws Exception {
		assertEquals("Injected kernelSettings should contain default values", MASTER_KERNEL_SETTINGS_DEFAULT.getLogLevel(),
				kernelSettings.getLogLevel());
		
		Integer newLogLevel = 666666;
		
		autoSettingsBean.getHtmlTable();
		
		simulateValuesUpdateOnView("logLevel", newLogLevel);
		
		String saveResult = autoSettingsBean.save();

		assertEquals("Unexpected saveResult", "error", saveResult);
		verify(facesContext, times(1)).addMessage(Matchers.isNull(String.class), facesMsgCaptor.capture());
		assertEquals("Unexpected msg format", "Saving settings failed!", facesMsgCaptor.getValue().getSummary());
		assertEquals("Unexpected msg format", FacesMessage.SEVERITY_ERROR, facesMsgCaptor.getValue().getSeverity());
		assertEquals("Injected kernelSettings should contain default values", MASTER_KERNEL_SETTINGS_DEFAULT.getLogLevel(),
				kernelSettings.getLogLevel());
	}
	
	@Test
	public void modifyKernelSettings_shouldBeBoolean_failure() throws Exception {
		assertEquals("Injected kernelSettings should contain default values", MASTER_KERNEL_SETTINGS_DEFAULT.isAddressBookCertificateIgnore(),
				kernelSettings.isAddressBookCertificateIgnore());
		
		Integer unexpectedValue = 666666;

		autoSettingsBean.getHtmlTable();
		
		simulateValuesUpdateOnView("addressBookCertificateIgnore", unexpectedValue);
		
		String saveResult = autoSettingsBean.save();

		assertEquals("Unexpected saveResult", "error", saveResult);
		verify(facesContext, times(1)).addMessage(Matchers.isNull(String.class), facesMsgCaptor.capture());
		assertEquals("Unexpected msg format", "Saving settings failed!", facesMsgCaptor.getValue().getSummary());
		assertEquals("Unexpected msg format", FacesMessage.SEVERITY_ERROR, facesMsgCaptor.getValue().getSeverity());
		assertEquals("Injected kernelSettings should contain default values", MASTER_KERNEL_SETTINGS_DEFAULT.isAddressBookCertificateIgnore(),
				kernelSettings.isAddressBookCertificateIgnore());
	}
	
	@Test
	public void modifyKernelSettings_shouldBeDouble_success() throws Exception {
		assertEquals("Injected kernelSettings should contain default values", new Double(MASTER_KERNEL_SETTINGS_DEFAULT.getProbability()),
				new Double(kernelSettings.getProbability()));
		
		String unexpectedValue = "not a double";
		
		autoSettingsBean.getHtmlTable();
		
		simulateValuesUpdateOnView("probability", unexpectedValue);
		
		String saveResult = autoSettingsBean.save();

		assertEquals("Unexpected saveResult", "error", saveResult);
		verify(facesContext, times(1)).addMessage(Matchers.isNull(String.class), facesMsgCaptor.capture());
		assertEquals("Unexpected msg format", "Saving settings failed!", facesMsgCaptor.getValue().getSummary());
		assertEquals("Unexpected msg format", FacesMessage.SEVERITY_ERROR, facesMsgCaptor.getValue().getSeverity());
		assertEquals("Injected kernelSettings should contain default values", new Double(MASTER_KERNEL_SETTINGS_DEFAULT.getProbability()),
				new Double(kernelSettings.getProbability()));
	}

	@Test
	public void checkSettings_success() {
		ParentSettingsProducer autoSettingsBeanConfigObject = autoSettingsBean.getConfigObject();
		assertNotNull(autoSettingsBeanConfigObject);
		autoSettingsBean.setTrPage(null);
		assertNull(autoSettingsBean.getTrPage());
		autoSettingsBean.setHtmlTable(null);
		HtmlPanelGrid htmlTable = autoSettingsBean.getHtmlTable();
		assertNotNull(htmlTable);
		assertFalse(htmlTable.getChildren().isEmpty());
		Object targetInstance = ((TargetInstanceProxy) autoSettingsBean).getTargetInstance();
		ModuleSettings moduleSettings = ReflectionUtils.getPrivateField(AutoSettingsBean.class, targetInstance,
				"moduleSettings");
		moduleSettings.setDefaultLoaded(true);
		assertTrue(moduleSettings.isDefaultLoaded());
		autoSettingsBean.checkLoadedSettings();
		assertTrue(true);
	}

	@Test(expected = Exception.class)
	public void getReloadData_error() {
		autoSettingsBean.setTrPage(null);
		assertNull(autoSettingsBean.getTrPage());
		String result = autoSettingsBean.getReloadData();
		assertNull(result);
	}

	@Test
	public void modifyKernelSettingsByMaster_writeConfig_failure() throws Exception {
		Object targetInstance = ((TargetInstanceProxy) autoSettingsBean).getTargetInstance();
		ModuleSettings moduleSettings = ReflectionUtils.getPrivateField(AutoSettingsBean.class, targetInstance,
				"moduleSettings");
		assertNotNull(moduleSettings);
		ParentSettingsProducer parentSettingsProducerMock = mock(ParentSettingsProducer.class);
		when(parentSettingsProducerMock.writeConfig(moduleSettings, false)).thenReturn(false);
		when(parentSettingsProducerMock.getModuleSettings()).thenReturn(moduleSettings);
		ReflectionUtils.setSuperclassPrivateField(AutoSettingsBean.class, targetInstance,
				"parentSettingsProducer",
				parentSettingsProducerMock);
		String result = autoSettingsBean.save();
		assertEquals("error", result);
	}

	@Test
	public void getAdvancedSettings_ByMaster() {
		autoSettingsBean.getHtmlTable();
		List<SettingField> values = autoSettingsBean.getValues();
		assertNotNull(values);
		assertEquals(MASTER_KERNEL_COUNT_ADVANCED_SETTINGS_ITEMS, values.size());
	}

	@Test
	public void getAdvancedSettings_ByTenant() throws JAXBException, SettingsException, LogicLayerException {
		tenantContext.switchTenant(SUB_TENANT_UUID);
		autoSettingsBean.getHtmlTable();
		List<SettingField> values = autoSettingsBean.getValues();
		assertNotNull(values);
		assertEquals(SUB_TENANT_KERNEL_COUNT_ADVANCED_SETTINGS_ITEMS, values.size());
	}
	
	private void revertAdvancedSettings() throws JAXBException, SettingsException, LogicLayerException {
		ModuleSettings now = kernelSettingsProducer.getModuleSettings();
		
		if(tenantContext.isCurrentTenantMaster()) {
			((KernelSettingsMaster)now).setLogLevel("INFO");//revert
		} 
		
		kernelSettingsProducer.writeConfig(now, false);		
		autoSettingsBean.setSettingsObject(CDIUtils.getReference(KernelSettingsProducer.class));
		autoSettingsBean.getHtmlTable();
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