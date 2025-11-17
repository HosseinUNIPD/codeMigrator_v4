package com.kobil.ssms.kernel.presentation.jsf.tenant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.KeystoreType;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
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
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.MultiTenantInjects;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.EventRequestBean;
import com.kobil.ssms.kernel.presentation.jsf.KernelGroupHelper;
import com.kobil.ssms.kernel.presentation.jsf.KernelNavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.kernel.presentation.jsf.NavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.common.AdvancedSearchBean;
import com.kobil.ssms.kernel.presentation.jsf.pagination.PagerBean;
import com.kobil.ssms.kernel.presentation.jsf.portalServices.PortalServicesBean;
import com.kobil.ssms.kernel.presentation.jsf.settings.AutoSettingsBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class KernelTenantBeanAbstract {
	protected static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive.addClasses(EntityTransactionInterceptor.class, TransactionMethodStackProducer.class,
				KernelNodeLogic.class, UserSession.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, RolePermissionLogic.class, KernelRoleLogic.class,
				InformationManager.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelAuditingLogic.class, KernelCommunicationLogic.class,
				MembershipLogic.class, KernelSettingsProducer.class, LocalConfigProvider.class,
				CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
				LicenceService.class, ServerLogic.class, ITTestAuditingLogic.class, UpdateLoginDate.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, TraceTestHandler.class, TestTraceManager.class,
				SpanInformationLogicKernel.class, KernelGroupHelper.class, LocaleBean.class,
				KernelCVCertificateLogic.class, KernelTenantBean.class, KernelTenantStatisticHelper.class,
				AdvancedSearchBean.class, JSFKernelBean.class, TenantManager.class, KernelNavigationBean.class,
				AutoSettingsBean.class, PortalServicesBean.class, KernelTenantRoleHelper.class, TenantContextMock.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				EventRequestBean.class, EventRequestManager.class, PagerBean.class, NavigationBean.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class)
				.addClasses(MultiTenantInjects.INJECTIONS_MOCKED)
				.addAsManifestResource(new StringAsset(("<beans><interceptors><class>"
						+ EntityTransactionInterceptor.class.getName() + "</class></interceptors></beans>")),
						ArchivePaths.create("beans.xml"));
	}

	@Inject
	private EntityManager em;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private MasterTenant masterTenant;

	@Inject
	private KernelTenantBean kernelTenantBean;

	@Inject
	private KernelTenantLogic kernelTenantLogic;

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	private X509CertificateLogic x509CertificateLogic;

	private static boolean firstRun = true;

	private UserSession userSession;

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Before
	public void setUp() throws Exception {
		if (firstRun == true) {
			firstRun = false;

			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
					CertificateStates.PRODUCED);
			createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
					CertificateStates.PRODUCED);
		}

		userSession = mock(UserSession.class);
		when(userSession.isUserinRole(any())).thenReturn(true);
	}

	@BeforeClass
	public static void setupClass() {
		firstRun = true;
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@Before
	public void setup() throws KernelTenantException {
		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
	}

	@Test
	public void  addTenant_success() throws Exception {
		String tenantLoginId = "addTenantSuccess";

		KernelTenantOperator kernelTenantOperator = createKernelTenantParam(tenantLoginId);

		kernelTenantBean.setKernelTenantOperator(kernelTenantOperator);
		kernelTenantBean.action_addTenant();
		
		List<KernelAuditing> auditings = AuditingTestUtils.getLastAuditsByModuleId(em, KernelModuleControl.ID, 9);

		AuditingTestUtils.verifyAuditDirectlyIgnoreTimestamps(auditings.get(0), KernelAuditingSubject.SSMSTENANT, KernelAuditingAction.SSMSADD,
				kernelTenantLogic.getKernelTenantByTenantId(tenantLoginId).getId().toString(),
				tenantLoginId,
				KernelModuleControl.ID);
		
		UUID ks_tenantId = kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId);

		List<KernelRole> roles = tenantCtx.execute(ks_tenantId, () -> kernelRoleLogic.getKernelRoles());

		assertEquals("Number of roles is wrong", 4, roles.size());

		List<String> kernelRoles = Arrays
				.asList(KernelRoles.SUPER_ADMIN, KernelRoles.ADMIN, KernelRoles.HELPDESK, KernelRoles.REVIEWER);
		assertTrue("Created roles for tenant are not valid", kernelRoles.stream().allMatch(role -> {
			Optional<KernelRole> kr =  roles.stream().filter(r-> role.equals(r.getRole())).findFirst();
			return kr.isPresent() && kr.get().isSystemRole() && kr.get().isActive() && !kr.get().isAccessToAllUsers();
		}));

		em.clear();

		KernelX509Certificate kernelX509Certificate = tenantCtx.execute(ks_tenantId,
				() -> x509CertificateLogic.getOperatorCertificate(kernelTenantOperator.getOperator().getCommonName()));
		assertNotNull("Operator's certificate not found", kernelX509Certificate);
		assertFalse("Certificate is blocked", kernelX509Certificate.getBlocked());
		assertEquals("Operator's email is wrong", kernelTenantOperator.getKernelTenant().getContactEmail(), kernelX509Certificate.getEmail());
		assertEquals("Operator's name is wrong", kernelTenantOperator.getOperator().getCommonName(), kernelX509Certificate.getName());
		assertEquals("Certificate's profile is wrong", CertificateProfiles.X509_SSL_CLIENT.name(),	kernelX509Certificate.getProfile());
		assertEquals("Certificate's state is wrong", CertificateStates.PRODUCED.name(), kernelX509Certificate.getState());
		assertEquals("Certificate's key type is wrong", KeystoreType.PKCS12.name(), kernelX509Certificate.getPrivateKeyType());
		assertEquals("Certificate's role is wrong", KernelRoles.SUPER_ADMIN, kernelX509Certificate.getRole().getRole());
		assertTrue("Operator's password is wrong",	Arrays.equals(kernelTenantOperator.getOperator().getPassPhrase().getBytes(),
						DatabaseEncryption.decryptDbData(kernelX509Certificate.getPassword())));

	}
	
	@Test
	public void  addTenant_fail_wrongTenantId() throws Exception {
		String tenantLoginId = "addTenantFail+üö";

		KernelTenantOperator kernelTenantOperator = createKernelTenantParam(tenantLoginId);

		kernelTenantBean.setKernelTenantOperator(kernelTenantOperator);
		kernelTenantBean.action_addTenant();
		
		
		assertNull("Tenant '"+tenantLoginId+"' must not have been created!", kernelTenantLogic.getKsTenantIdByTenantId(tenantLoginId));
	}

	private KernelTenantOperator createKernelTenantParam(String tenantLoginId) {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();

		KernelTenant kernelTenant = new KernelTenant();
		kernelTenant.setShared(false);
		kernelTenant.setDefaultTenant(false);
		kernelTenant.setTenantId(tenantLoginId);
		kernelTenant.setContactPhone("1234567890");
		kernelTenant.setContactEmail("email@test.com");

		kernelTenantOperator.setKernelTenant(kernelTenant);

		Operator operator = new Operator();
		operator.setOrganization("organization");
		operator.setPassPhrase("123456");
		operator.setCountryCode("DE");
		operator.setCaKeyStorePassphrase("123456");
		operator.setCommonName("commonName");
		operator.setConfirmPassPhrase("123456");

		kernelTenantOperator.setOperator(operator);

		return kernelTenantOperator;
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, CertificateStates state) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf.generateCertificate(new FileInputStream(new File(
				SettingsProducer.getSsmsInstall() + "/init/", certFilename)));

		PKCS12 p12 = null;
		if (p12Filename != null) {
			p12 = new PKCS12(new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/",
					p12Filename)));
		}

		return KernelTestHelper.createKernelX509Certificate(certificate, p12, em, null, null, profile, state, false);
	}
}