package com.kobil.ssms.kernel.logic.config;

import com.kobil.ssms.kernel.entity.*;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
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
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfigHelper;
import com.kobil.ssms.kernel.logic.tenant.*;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.xml.bind.JAXBException;

import static com.kobil.ssms.kernel.logic.config.KernelConfigLogic.CONFIG_CONNECTION;
import static com.kobil.ssms.kernel.logic.config.KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE;
import static com.kobil.ssms.kernel.logic.licencing.LicenceManagementLogic.CONFIG_ACTIVELICENCE_FILE;
import static org.junit.Assert.*;

import java.util.List;


public abstract class KernelConfigLogicAbstract {
	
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
				KernelCVCertificateLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
				IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class, KernelGroupLogic.class,
				KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	KernelConfigLogic kernelConfigLogic;

	@Inject
	EntityManager em;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	private static KernelConfig masterConfig;
	private static KernelConfig subTenantConfig;

	private static KernelTenant subTenant;

	private static boolean firstTest = true;

	@BeforeClass
	public static void setupClass() {
		firstTest = true;
	}
	
	@Before
	public void setUp() throws Exception {
		if (firstTest) {
			firstTest = false;

			EntityTransaction transaction = em.getTransaction();
			transaction.begin();

			subTenant = KernelTenantTestHelper.createSubTenant();

			em.persist(subTenant);

			masterConfig = new KernelConfig();
			masterConfig.setModuleID(KernelModuleControl.ID);
			masterConfig.setKey("masterConfigKey");
			masterConfig.setValue("masterConfigValue");
			masterConfig.setKsTid(this.masterTenant.getKsTenantId());

			subTenantConfig = new KernelConfig();
			subTenantConfig.setModuleID(KernelModuleControl.ID);
			subTenantConfig.setKey("tenantConfigKey");
			subTenantConfig.setValue("subTenantConfig");
			subTenantConfig.setKsTid(subTenant.getId());

			em.persist(masterConfig);
			em.persist(subTenantConfig);

			em.flush();
			transaction.commit();
		}

		cleanupPortalServices();
		// start system with master tenant
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() throws DatabaseEncryption.DatabaseDecryptionException {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
	}
	
	private void cleanupPortalServices() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelConfig kc where kc.key=:key").setParameter("key", "KernelPortalServices").executeUpdate();
		transaction.commit();
		
	}

	@Test
	public void getKernelConfig_masterTenant() {
		KernelConfig kernelConfig = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, masterConfig.getKey(), false);

		assertNotNull("there must be a kernelConfig entity", kernelConfig);
		assertEquals("Key must be exist", kernelConfig.getKey(), masterConfig.getKey());
		assertEquals("Value must be exist", kernelConfig.getValue(), masterConfig.getValue());
		assertEquals("KernelConfig's tenantId must be equal with MasterTenant's id",
				kernelConfig.getKsTid(), masterConfig.getKsTid());
		assertEquals("KernelConfig's tenantId must be equal with MasterTenant's id",
				kernelConfig.getKsTid(), masterTenant.getKsTenantId());


		KernelConfig kernelConfigSubTenant = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, subTenantConfig.getKey(), false);
		assertNull("there must NOT be a kernelConfig entity", kernelConfigSubTenant);
	}

	@Test
	public void getKernelConfig_inSubTenant() throws KernelTenantException {

		// set currentTenant as subTenant
		tenantCtx.initTenantByKsTenantId(subTenant.getId());

		KernelConfig kernelConfigMaster = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, masterConfig.getKey(), false);
		assertNull("there must NOT be a kernelConfig entity", kernelConfigMaster);

		KernelConfig kernelConfigSubTenant = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, subTenantConfig.getKey(), false);
		assertNotNull("there must be a kernelConfig entity", kernelConfigSubTenant);
	}

	@Test
	public void tenantSwitch_subTenant2MasterTenant2SubTenant() throws KernelTenantException {
		// set currentTenant as subTenant
		tenantCtx.initTenantByKsTenantId(subTenant.getId());

		KernelConfig masterHeldFile = new KernelConfig();
		masterHeldFile.setKey(CONFIG_ACTIVELICENCE_FILE);
		masterHeldFile.setModuleID(KernelModuleControl.ID);
		masterHeldFile.setValue("licenceFile");
		masterHeldFile.setKsTid(masterTenant.getKsTenantId());

		KernelConfig masterHeldConfConnectionConf = new KernelConfig();
		masterHeldConfConnectionConf.setKey(CONFIG_CONNECTION);
		masterHeldConfConnectionConf.setModuleID(KernelModuleControl.ID);
		masterHeldConfConnectionConf.setValue("CONFIG_CONNECTION");
		masterHeldConfConnectionConf.setKsTid(masterTenant.getKsTenantId());

		KernelConfig masterHeldConfCaKey = new KernelConfig();
		masterHeldConfCaKey.setKey(SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE);
		masterHeldConfCaKey.setModuleID(KernelModuleControl.ID);
		masterHeldConfCaKey.setValue("SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE");
		masterHeldConfCaKey.setKsTid(masterTenant.getKsTenantId());

		KernelConfig notSharedConf = new KernelConfig();
		notSharedConf.setKey("notSharedConf");
		notSharedConf.setModuleID(KernelModuleControl.ID);
		notSharedConf.setValue("notSharedConf");
		notSharedConf.setKsTid(masterTenant.getKsTenantId());

		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.persist(masterHeldFile);
		em.persist(masterHeldConfConnectionConf);
		em.persist(masterHeldConfCaKey);
		em.persist(notSharedConf);
		em.flush();
		transaction.commit();

		KernelConfig kernelConfigFile = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, CONFIG_ACTIVELICENCE_FILE, false);
		assertNotNull("there must be a kernelConfig entity", kernelConfigFile);
		assertEquals("currentTenant must be subTenant (still)", tenantCtx.getKsTenantId(), subTenant.getId());

		KernelConfig kernelConfigConfConfig = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, CONFIG_CONNECTION, false);
		assertNotNull("there must be a kernelConfig entity", kernelConfigConfConfig);
		assertEquals("currentTenant must be subTenant (still)", tenantCtx.getKsTenantId(), subTenant.getId());

		KernelConfig kernelConfigNotShared = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, "notSharedConf", false);
		assertNull("there must NOT be a kernelConfig entity", kernelConfigNotShared);
		assertEquals("currentTenant must be subTenant (still)", tenantCtx.getKsTenantId(), subTenant.getId());

		KernelConfig kernelConfigCaKey = kernelConfigLogic
				.getKernelConfig(em, null, KernelModuleControl.ID, SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE, false);
		assertNotNull("there must be a kernelConfig entity", kernelConfigCaKey);
		assertEquals("currentTenant must be subTenant (still)", tenantCtx.getKsTenantId(), subTenant.getId());

	}
	
	@Test
	public void getPortalServicesConfigsForActiveTenants() throws JAXBException, DatabaseDecryptionException, KernelTenantException {
		
		List<PortalServicesConfig> portals = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();
		assertEquals("We should see NO configuration present", 0, portals.size());
		
		//MASTER will have 2 portals
		PortalServicesConfig portalServicesConfig = new PortalServicesConfig();
		portalServicesConfig.getPortals().put("portalId1", new PortalService("portalId1", "sharedSecret1", "comments1"));
		portalServicesConfig.getPortals().put("portalId2", new PortalService("portalId2", "sharedSecret2", "comments2"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		
		portals = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();
		assertEquals("We should see only MASTER's configuration present", 1, portals.size());
		assertEquals("Incorrect MASTER's configuration size", 2, portals.get(0).getPortals().size());
		
		//subTenant will have 1 portal
		tenantCtx.initTenantByKsTenantId(subTenant.getId());
		PortalServicesConfig portalServicesConfigSubTenant = new PortalServicesConfig();
		portalServicesConfigSubTenant.getPortals().put("portalId1ST", new PortalService("portalId1ST", "sharedSecret1", "comments1"));
		kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfigSubTenant);
		
		tenantCtx.switchToMasterTenant();
		portals = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();
		assertEquals("We should see MASTER&subtenant configurations present", 2, portals.size());
		assertEquals("Incorrect MASTER's+SubTenant's configuration size", 3, portals.get(0).getPortals().size() + portals.get(1).getPortals().size());
		
		//Let's make sub-tenant inactive
		modifySubTenant(TenantStatus.INACTIVE);
		portals = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();
		assertEquals("We should see MASTER ONLY configuration present", 1, portals.size());
		assertEquals("Incorrect MASTER's ONLY configuration size", 2, portals.get(0).getPortals().size());
		
		modifySubTenant(TenantStatus.ACTIVE);
	}


	private void modifySubTenant(TenantStatus status) {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		subTenant.setStatus(status);
		em.merge(subTenant);
		transaction.commit();
		
	}

	@Test
	public void storeUpdatePortalServiceConfig_success() {
		PortalServicesConfig portalServicesConfig = PortalServicesConfigHelper.builder()
				.withPortalId("storeUpdatePortalServiceConfig")
				.withSecret("password")
				.buildAndDone();

		try {
			kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		} catch (JAXBException | DatabaseEncryption.DatabaseDecryptionException e) {
			fail("");
		}
	}

}
