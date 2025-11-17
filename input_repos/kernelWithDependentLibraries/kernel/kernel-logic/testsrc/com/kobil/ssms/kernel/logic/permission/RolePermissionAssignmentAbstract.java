package com.kobil.ssms.kernel.logic.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.Permission;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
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
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

@RunWith(Arquillian.class)
public abstract class RolePermissionAssignmentAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				KernelNodeLogic.class, EntityTransactionInterceptor.class, ServerLogic.class, UserSession.class,
				CommunicationManager.class, KernelCommunicationLogic.class, KernelAuthorizationRequirements.class,
				MembershipLogic.class, KernelRemoteLogic.class, LicenceService.class, LicenceLogic.class,
				ModuleManager.class, PathProvider.class, LocalConfigProvider.class,
				TransactionMethodStackProducer.class, RoleCertificateManager.class, RolePermissionAssignment.class,
				RolePermissionLogic.class, PermissionEscape.class, UserManager.class, X509CertificateLogic.class,
				DatabaseEncryption.class, KernelRoleLogic.class, InformationManager.class, UserRoleMgtLogic.class,
				KernelAuditingLogic.class, LocaleBean.class, SsmsAudit.class, KernelJunitTestAuditingLogic.class,
				UpdateLoginDate.class, TestTraceManager.class, TenantSessionContext.class, MasterTenant.class,
				ReadonlyEntityManager.class, KernelCVCertificateLogic.class, KernelTenantLogic.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				SsmsMonitorManager.class, EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	EntityManager em;

	@Inject
	private LocalConfigProvider localConfigProvider;

	private LocalConfigProvider mockLocalConfigProvider;

	@Inject
	private RolePermissionAssignment rpa;

	@Inject
	private RolePermissionLogic rpl;

	@Inject
	private KernelRoleLogic krl;

	Map<String, Set<Permission>> defaultRolePermissionMap = new HashMap<String, Set<Permission>>(4);

	protected DatabaseTypes databaseType = DatabaseTypes.HSQL;

	private static boolean firstTest = true;

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@BeforeClass
    public static void setupClass() {
        firstTest = true;
    }

	@Before
	public void setUp() throws Exception {

		if (firstTest == true) {

			firstTest = false;

			localConfigProvider.getLocalConfig().getDatabase().setDatabaseType(databaseType.name());

			mockLocalConfigProvider = mock(LocalConfigProvider.class);
			LocalConfig mockLocalConfig = mock(LocalConfig.class);
			DatabaseConfig mockDatabaseConfig = mock(DatabaseConfig.class);

			when(mockLocalConfigProvider.getLocalConfig()).thenReturn(mockLocalConfig);
			when(mockLocalConfig.getDatabase()).thenReturn(mockDatabaseConfig);
			when(mockDatabaseConfig.getDatabaseType()).thenReturn(databaseType.name());

			// setup some test data
			roleFCMVW = createKernelRole(FCMVW, false, false);
			setUpKernelSystemRoles();
			createKernelRolePermission();
		}
	}

	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}

	static final String SA = KernelRoles.SUPER_ADMIN;
	static final String AD = KernelRoles.ADMIN;
	static final String HD = KernelRoles.HELPDESK;
	static final String RV = KernelRoles.REVIEWER;
	static final String FCMVW = "FCM-Verwaltung";
	static final String FCMSC = "FCM-Service-Center";
	static final String FCMFA = "FCM-Fachabteilung";
	static final String FCMTS = "FCM-Technischer-Support";
	static KernelRole roleSA = null;
	static KernelRole roleAD = null;
	static KernelRole roleHD = null;
	static KernelRole roleRV = null;
	static KernelRole roleFCMVW = null;
	static KernelRole roleFCMTS = null;
	static KernelRole roleFCMFA = null;
	static KernelRole roleFCMSC = null;
	static KernelRolePermission rpSA_SVIEW = null;
	static KernelRolePermission rpSA_SRPMANAGE = null;
	static KernelRolePermission rpSA_KVIEW = null;
	static KernelRolePermission rpSA_SADVSET = null;
	static KernelRolePermission rpAD_SVIEW = null;
	static KernelRolePermission rpAD_SRPMANAGE = null;
	static KernelRolePermission rpAD_KVIEW = null;
	static KernelRolePermission rpHD_SVIEW = null;
	static KernelRolePermission rpRV_SVIEW = null;

	private void setUpKernelSystemRoles(){
//		createKernelSystemRoles();
		try {
			// add inactive role
			krl.addRole(FCMVW, false, false, false);
		} catch (RolePermissionLogicException e) {
			throw new AssertionError("Failed to create kernel system roles during test setup: "+e.getMessage());
		};
		roleSA = getKernelRoleByName(SA, true, true);
		roleAD = getKernelRoleByName(AD, true, true);
		roleHD = getKernelRoleByName(HD, true, true);
		roleRV = getKernelRoleByName(RV, true, true);
	}


//	static final String P_M1_1 = "permission_mod1_1";
//	static final String P_M1_2 = "permission_mod1_2";
//	static final String P_M1_3 = "permission_mod1_3";
//	static final String P_M1_4 = "permission_mod1_4";
//	static final String P_M2_1 = "permission_mod2_1";
//	static final String P_M2_2 = "permission_mod2_2";
//	static final String P_M2_3 = "permission_mod2_3";
//	static final String P_M2_4 = "permission_mod2_4";
//	static final String P_M3_1 = "permission_mod3_1";
//	static final String P_M3_2 = "permission_mod3_2";
//	static final String M1 = "mod1"; // module id 1
//	static final String M2 = "mod2"; // module id 2
//	static final String M3 = "mod3"; // module id 3
//	static final Set<String> rolesModule1 = new HashSet<String>(Arrays.asList(new String[]{SA, AD, HD, RV}));
//	static final Set<String> rolesModule2 = new HashSet<String>(Arrays.asList(new String[]{SA, HD}));
//	static final Set<String> rolesModule3 = new HashSet<String>(Arrays.asList(new String[]{SA, RV}));
//	static final Set<Permission> permissionsRoleSA = new HashSet<Permission>(); // permissions for role Superadmin
//	static final Set<Permission> permissionsRoleAD = new HashSet<Permission>();
//	static final Set<Permission> permissionsRoleHD = new HashSet<Permission>();
//	static final Set<Permission> permissionsRoleRV = new HashSet<Permission>();
//	private Set<Permission> permissionsMod1RoleSA = new HashSet<Permission>(); // permissions for role Superadmin
//	private Set<Permission> permissionsMod1RoleAD = new HashSet<Permission>();
//	private Set<Permission> permissionsMod1RoleHD = new HashSet<Permission>();
//	private Set<Permission> permissionsMod1RoleRV = new HashSet<Permission>();
//	private Set<Permission> permissionsMod2RoleSA = new HashSet<Permission>();
//	private Set<Permission> permissionsMod2RoleHD = new HashSet<Permission>();
//	private Set<Permission> permissionsMod3RoleSA = new HashSet<Permission>();
//	private Set<Permission> permissionsMod3RoleRV = new HashSet<Permission>();	
	// AuthorizATIONrEQUIREMENTS preparations
	AuthorizationRequirementsAnnouncer ara1;
//	AuthorizationRequirementsAnnouncer ara2;
//	AuthorizationRequirementsAnnouncer ara3;
//	AuthorizationRequirementsAnnouncer[] ara;


	/**
	* Tests the add only one Module on init: KernelAuthroization
	*/
	@Test
	public void testUpdateRolePermissionCache() {
		// inital state of database and unifiedRolePermissionMap check. The initial data will be created from within the install script
		try {
			rpa.updateRolePermissionCache();
			// test try to find kernel RolePermission
		} catch (RuntimeException e) {
			fail("Test of updateRolePermissionCache returned unexpected error. Error message: "+(e.getMessage()==null?"empty message":e.getMessage()));
		}
		assertNotNull("testUpdateRolePermissionCache: unifiedRolePermissionMap is null", rpa.getUnifiedRolePermissionMap());
		assertTrue("Does not contain role '"+SA+"'", rpa.getUnifiedRolePermissionMap().get(roleSA.getId()) != null);
		assertTrue("Does not contain permission '"+KernelPermissions.S_SSMS_VIEW+"' for role "+SA, rpa.getUnifiedRolePermissionMap().get(roleSA.getId()).contains(KernelPermissions.SSMS_VIEW));
		assertTrue("Does not contain permission '"+KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE+"' for role "+SA, rpa.getUnifiedRolePermissionMap().get(roleSA.getId()).contains(KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE));
		assertTrue("Does not contain permission '"+KernelPermissions.S_SSMS_VIEW+"' for role "+AD, rpa.getUnifiedRolePermissionMap().get(roleAD.getId()).contains(KernelPermissions.SSMS_VIEW));
		assertTrue("Does not contain permission '"+KernelPermissions.S_SSMS_VIEW+"' for role "+HD, rpa.getUnifiedRolePermissionMap().get(roleSA.getId()).contains(KernelPermissions.SSMS_VIEW));
		assertTrue("role permission assignment in kernel_role_permission for role '"+SA+"' and permission '"+KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE+"' not retrieved.", rpa.isUserInRole(roleSA.getId(), KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE));
		assertTrue("role permission assignment in kernel_role_permission for role '"+AD+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleAD.getId(), KernelPermissions.SSMS_VIEW));
		assertTrue("role permission assignment in kernel_role_permission for role '"+HD+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleHD.getId(), KernelPermissions.SSMS_VIEW));
		assertTrue("role permission assignment in kernel_role_permission for role '"+RV+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleRV.getId(), KernelPermissions.SSMS_VIEW));
		assertTrue("Does not contain "+SA, rpa.getAvailableRoleIDs().contains(roleSA.getId()));
	}

	@Test
	public void testisUserInRole() {
		// inital state of database and unifiedRolePermissionMap check. The initial data will be created from within the install script
		try {
			rpa.updateRolePermissionCache();
			// test try to find kernel RolePermission
		} catch (RuntimeException e) {
			fail("Test of updateRolePermissionCache returned unexpected error. Error message: "+(e.getMessage()==null?"empty message":e.getMessage()));
		}
		assertNotNull("testUpdateRolePermissionCache: unifiedRolePermissionMap is null", rpa.getUnifiedRolePermissionMap());
		assertTrue("role permission assignment in kernel_role_permission for role '"+SA+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleSA.getId(), KernelPermissions.SSMS_VIEW));
		assertTrue("role permission assignment in kernel_role_permission for role '"+SA+"' and permission '"+KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE+"' not retrieved.", rpa.isUserInRole(roleSA.getId(), KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE));
		assertTrue("role permission assignment in kernel_role_permission for role '"+AD+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleAD.getId(), KernelPermissions.SSMS_VIEW));
		assertTrue("role permission assignment in kernel_role_permission for role '"+HD+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleHD.getId(), KernelPermissions.SSMS_VIEW));
		assertTrue("role permission assignment in kernel_role_permission for role '"+RV+"' and permission '"+KernelPermissions.S_SSMS_VIEW+"' not retrieved.", rpa.isUserInRole(roleRV.getId(), KernelPermissions.SSMS_VIEW));
		assertFalse("Should not contain role permission assignment in kernel_role_permission for role '"+HD+"' and permission '"+KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE+"'.", rpa.isUserInRole(roleHD.getId(), KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE));
		assertFalse("Should not contain role permission assignment in kernel_role_permission for role '"+RV+"' and permission '"+KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE+"'.", rpa.isUserInRole(roleRV.getId(), KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE));
	}

	@Test
	public void testGetAvailableRoleIDs() {
		// inital state of database and unifiedRolePermissionMap check. The initial data will be created from within the install script
		try {
			rpa.updateRolePermissionCache();
			// test try to find kernel RolePermission
		} catch (RuntimeException e) {
			fail("Test of updateRolePermissionCache returned unexpected error. Error message: "+(e.getMessage()==null?"empty message":e.getMessage()));
		}
		assertNotNull("testUpdateRolePermissionCache: unifiedRolePermissionMap is null", rpa.getUnifiedRolePermissionMap());
		assertTrue("Does not contain all initially installed roles: " + String.valueOf(rpa.getAvailableRoleIDs().size()), rpa.getAvailableRoleIDs().size()==4);
		assertTrue("Does not contain "+SA, rpa.getAvailableRoleIDs().contains(roleSA.getId()));
		assertTrue("Does not contain "+AD, rpa.getAvailableRoleIDs().contains(roleAD.getId()));
		assertTrue("Does not contain "+HD, rpa.getAvailableRoleIDs().contains(roleHD.getId()));
		assertTrue("Does not contain "+RV, rpa.getAvailableRoleIDs().contains(roleRV.getId()));
		assertFalse("Contains "+FCMVW, rpa.getAvailableRoleIDs().contains(roleFCMVW.getId()));
	}

	@Test
	public void testGetAssignedPermissionsOfRole() {
		// initial state of database and unifiedRolePermissionMap check. The initial data will be created from within the install script
		try {
			rpa.updateRolePermissionCache();
			// test try to find kernel RolePermission
		} catch (RuntimeException e) {
			fail("Test of updateRolePermissionCache returned unexpected error. Error message: "+(e.getMessage()==null?"empty message":e.getMessage()));
		}
		assertNotNull("testUpdateRolePermissionCache: unifiedRolePermissionMap is null", rpa.getUnifiedRolePermissionMap());
		assertNotNull("Does not contain permissions of "+SA, rpa.getAssignedPermissionsOfRole(roleSA.getId()));
		assertEquals("Does not contain all default assigned rights of role " + SA +" (34), is "+ rpa.getAssignedPermissionsOfRole(roleSA.getId()).size(), 34, rpa.getAssignedPermissionsOfRole(roleSA.getId()).size());
		assertEquals("Does not contain all assigned rights of role " + AD +" (22), is "+ rpa.getAssignedPermissionsOfRole(roleAD.getId()).size(), 22, rpa.getAssignedPermissionsOfRole(roleAD.getId()).size());
		assertEquals("Does not contain all assigned rights of role " + HD +" (1), is "+ rpa.getAssignedPermissionsOfRole(roleHD.getId()).size(), 1, rpa.getAssignedPermissionsOfRole(roleHD.getId()).size());
		assertEquals("Does not contain all assigned rights of role " + RV +" (1), is "+ rpa.getAssignedPermissionsOfRole(roleRV.getId()).size(), 1,rpa.getAssignedPermissionsOfRole(roleRV.getId()).size());
	}

	@Test
	public void testIsValidRole() {
		// inital state of database and unifiedRolePermissionMap check. The initial data will be created from within the install script
		try {
			rpa.updateRolePermissionCache();
			// test try to find kernel RolePermission
		} catch (RuntimeException e) {
			fail("Test of updateRolePermissionCache returned unexpected error. Error message: "+(e.getMessage()==null?"empty message":e.getMessage()));
		}
		assertNotNull("testUpdateRolePermissionCache: unifiedRolePermissionMap is null", rpa.getUnifiedRolePermissionMap());
		assertTrue("role not contained in unifiedmap: '"+SA+"'", rpa.isValidRole(roleSA.getId()));
		assertFalse("role contained in unifiedmap: '"+FCMVW+"'", rpa.isValidRole(roleFCMVW.getId()));
	}
	// ********************
	// Following tests does not work because of jgroups elements  like triggerClusterEvent are involved which do not work in Arquillian / JUnit tests
	// so updateRolePermissionCache will not be triggered after an db action like add or save ... on KernelRolePermission objects


//	/**
//	 * creates default test mapping for role-permission for 3 different modules, 4 roles and 4 module dependent permissions (for module 3 only 2)
//	 */
//	private void createDefaultRolePermissionMap() {
//
//		permissionsRoleSA.addAll(Arrays.asList(
//				new SimplePermission(P_M1_1), 
//				new SimplePermission(P_M1_2), 
//				new SimplePermission(P_M2_1), 
//				new SimplePermission(P_M2_2), 
//				new SimplePermission(P_M2_3), 
//				new SimplePermission(P_M3_1), 
//				new SimplePermission(P_M3_2)));
//		permissionsRoleAD.addAll(Arrays.asList(
//				new SimplePermission(P_M1_1),
//				new SimplePermission(P_M1_3),
//				new SimplePermission(P_M1_4)));
//		permissionsRoleHD.addAll(Arrays.asList(
//				new SimplePermission(P_M1_1), 
//				new SimplePermission(P_M1_4), 
//				new SimplePermission(P_M2_1), 
//				new SimplePermission(P_M2_4)));
//		permissionsRoleRV.addAll(Arrays.asList(
//				new SimplePermission(P_M1_2), 
//				new SimplePermission(P_M3_2)));
//		
//		defaultRolePermissionMap.put(SA, permissionsRoleSA);
//		defaultRolePermissionMap.put(AD, permissionsRoleAD);
//		defaultRolePermissionMap.put(HD, permissionsRoleHD);
//		defaultRolePermissionMap.put(RV, permissionsRoleRV);		
//	}
//	
//	/**
//	 * creates the default Role permission Map and initiates the database with the given test values
//	 * @throws AssertionError in case the list of kernelrolepermission could not be created for database or is empty
//	 */
//	private void createKernelRolePermissions() {
//		createDefaultRolePermissionMap();
//		
//		List<KernelRolePermission> listRP = new ArrayList<KernelRolePermission>(); 
//		Iterator<Entry<String, Set<Permission>>> entryset = defaultRolePermissionMap.entrySet().iterator();
//		while(entryset.hasNext()) {
//			Entry<String, Set<Permission>> entry = entryset.next();
//			String role = entry.getKey();
//			Set<Permission> permissions = entry.getValue();
//			for (Permission permission : permissions) {
//				KernelRolePermission newRolePerm = new KernelRolePermission();
//				newRolePerm.setRole(role);
//				newRolePerm.setAssigned(true);
//				newRolePerm.setDefaultAssignment(true);
//				if (permission.getName().contains(M1)) {
//					newRolePerm.setModuleId(M1);
//				} else if (permission.getName().contains(M2)) {
//					newRolePerm.setModuleId(M2);
//				} else if (permission.getName().contains(M3)) {
//					newRolePerm.setModuleId(M3);
//				} else {
//					throw new AssertionError("Permission with unsupported module id found.", null);
//				}
//				newRolePerm.setPermission(permission.getName());
//				listRP.add(newRolePerm);
//			} // end for
//		} // end while
//		// update database
//		if (listRP.isEmpty() == false) {
//			rpl.saveRolePermissions(listRP);
//		} else {
//			throw new AssertionError("Failed to create default role permission assignments in database for test.", null);
//		}
//		return;
//	}
//	
//	private void mockAuthorizationRequirementsAnnouncerInstances(){
//		// preparations for module specific authorizationrequirements (role-permission assignment per module = $moduleID$AuthorizationRequirements.class
//		// role-permission assignment per modules 
//		permissionsMod1RoleSA.addAll(Arrays.asList(
//				new SimplePermission(P_M1_1), 
//				new SimplePermission(P_M1_2)));
//		permissionsMod2RoleSA.addAll(Arrays.asList(
//				new SimplePermission(P_M2_1), 
//				new SimplePermission(P_M2_2), 
//				new SimplePermission(P_M2_3)));
//		permissionsMod3RoleSA.addAll(Arrays.asList(
//				new SimplePermission(P_M3_1), 
//				new SimplePermission(P_M3_2)));
//		
//		permissionsMod1RoleAD.addAll(Arrays.asList(
//				new SimplePermission(P_M1_1),
//				new SimplePermission(P_M1_3),
//				new SimplePermission(P_M1_4)));		
//		
//		permissionsMod1RoleHD.addAll(Arrays.asList(
//				new SimplePermission(P_M1_1), 
//				new SimplePermission(P_M1_4)));
//		permissionsMod2RoleHD.addAll(Arrays.asList(
//				new SimplePermission(P_M2_1), 
//				new SimplePermission(P_M2_4)));
//		
//		permissionsMod1RoleRV.addAll(Arrays.asList(
//				new SimplePermission(P_M1_2)));
//		permissionsMod3RoleRV.addAll(Arrays.asList(
//				new SimplePermission(P_M3_2)));
//		
//		ara1 = mock(AuthorizationRequirementsAnnouncer.class);
//		when(ara1.getModuleID()).thenReturn(M1);
//		when(ara1.requireRoles()).thenReturn(rolesModule1);
//		when(ara1.getDefaultPermissionsFor(SA)).thenReturn(permissionsMod1RoleSA);
//		when(ara1.getDefaultPermissionsFor(AD)).thenReturn(permissionsMod1RoleAD);
//		when(ara1.getDefaultPermissionsFor(HD)).thenReturn(permissionsMod1RoleHD);
//		when(ara1.getDefaultPermissionsFor(RV)).thenReturn(permissionsMod1RoleRV);
//
//		ara2 = mock(AuthorizationRequirementsAnnouncer.class);
//		when(ara2.getModuleID()).thenReturn(M2);
//		when(ara2.requireRoles()).thenReturn(rolesModule2);
//		when(ara2.getDefaultPermissionsFor(SA)).thenReturn(permissionsMod2RoleSA);
//		when(ara2.getDefaultPermissionsFor(HD)).thenReturn(permissionsMod2RoleHD);
//
//		ara3 = mock(AuthorizationRequirementsAnnouncer.class);
//		when(ara3.getModuleID()).thenReturn(M3);
//		when(ara3.requireRoles()).thenReturn(rolesModule3);
//		when(ara3.getDefaultPermissionsFor(SA)).thenReturn(permissionsMod3RoleSA);
//		when(ara3.getDefaultPermissionsFor(RV)).thenReturn(permissionsMod3RoleRV);
//		
//		ara = new AuthorizationRequirementsAnnouncer[]{ara1, ara2, ara3};
//		
//
// 		rpa.authorizationRequirementsAnnouncer = mock(Instance.class);
//		when(rpa.authorizationRequirementsAnnouncer.iterator()).thenReturn(
//				new Iterator<AuthorizationRequirementsAnnouncer>() {
//					int i = 0;
//
//					@Override
//					public void remove() {
//					}
//
//					@Override
//					public AuthorizationRequirementsAnnouncer next() {
//						AuthorizationRequirementsAnnouncer result = ara[i];
//						i++;
//						return result;
//					}
//
//					@Override
//					public boolean hasNext() {
//						return i < ara.length;
//					}
//				});		
//		
//	}

	private KernelRole getKernelRoleByName(final String roleName, final Boolean isActive, final Boolean isSystemRole){
		List<KernelRole> resList = krl.getKernelRoles(roleName, isActive, isSystemRole);
		if(resList.isEmpty()==false) {
			KernelRole role = resList.get(0);
			return role;
		} else {
			throw new AssertionError("Role '"+roleName+"' not found");
		}
	}

	private KernelRole createKernelRole(final String roleName, final Boolean isActive, final Boolean isSystemRole){
		KernelRole role = new KernelRole();
		role.setActive(isActive);
		role.setRole(roleName);
		role.setSystemRole(isSystemRole);
		return role;
	}

	private void createKernelRolePermission(){
		// the default assignments are created by the install scripts (as well for hsql) so they never will be empty only in case the install script will be changed for test
//		List<KernelRolePermissionPK> addRPList = new ArrayList<KernelRolePermissionPK>();
//		addRPList.add(new KernelRolePermissionPK(roleSA.getId(), KernelPermissions.S_SSMS_VIEW));
//		addRPList.add(new KernelRolePermissionPK(roleSA.getId(), KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE));
//		addRPList.add(new KernelRolePermissionPK(roleSA.getId(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE));
//		addRPList.add(new KernelRolePermissionPK(roleSA.getId(), KernelPermissions.S_KERNEL_VIEW));
//		addRPList.add(new KernelRolePermissionPK(roleAD.getId(), KernelPermissions.S_SSMS_VIEW));
//		addRPList.add(new KernelRolePermissionPK(roleAD.getId(), KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE));
//		addRPList.add(new KernelRolePermissionPK(roleAD.getId(), KernelPermissions.S_KERNEL_VIEW));
//		addRPList.add(new KernelRolePermissionPK(roleHD.getId(), KernelPermissions.S_SSMS_VIEW));
//		addRPList.add(new KernelRolePermissionPK(roleRV.getId(), KernelPermissions.S_SSMS_VIEW));
//		try {
//			rpl.addRolePermissions(addRPList, true);
//		} catch (RolePermissionLogicException e) {
//			throw new AssertionError("Failed to create test KernelRolePermission.");
//		}
		try {
			rpSA_SVIEW = rpl.getKernelRolePermission(roleSA.getId(), KernelPermissions.S_SSMS_VIEW);
			rpSA_SRPMANAGE = rpl.getKernelRolePermission(roleSA.getId(), KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE);
			rpSA_SADVSET = rpl.getKernelRolePermission(roleSA.getId(), KernelPermissions.S_SSMS_ADVANCED_SETTINGS_MANAGE);
			rpSA_KVIEW = rpl.getKernelRolePermission(roleSA.getId(), KernelPermissions.S_KERNEL_VIEW);
			rpAD_SVIEW = rpl.getKernelRolePermission(roleAD.getId(), KernelPermissions.S_SSMS_VIEW);
			rpAD_SRPMANAGE = rpl.getKernelRolePermission(roleAD.getId(), KernelPermissions.S_SSMS_ROLEPERMISSION_MANAGE);
			rpAD_KVIEW = rpl.getKernelRolePermission(roleAD.getId(), KernelPermissions.S_KERNEL_VIEW);
			rpHD_SVIEW = rpl.getKernelRolePermission(roleHD.getId(), KernelPermissions.S_SSMS_VIEW);
			rpRV_SVIEW = rpl.getKernelRolePermission(roleRV.getId(), KernelPermissions.S_SSMS_VIEW);
		} catch (RolePermissionLogicException e) {
			throw new AssertionError("Failed to get test KernelRolePermission.");
		}
	}
}
