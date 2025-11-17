package com.kobil.ssms.kernel.logic.rolepermission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.Permission;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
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
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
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
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.AuthorizationRequirementsAnnouncer;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.DatabaseConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Roman Trenda
 *
 */
@RunWith(Arquillian.class)
public abstract class RolePermissionLogicAbstract {
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, TransactionMethodStackProducer.class, EntityTransactionInterceptor.class,
				KernelCommunicationLogic.class, RolePermissionLogic.class, KernelRolePermission.class,
				CommunicationManager.class, MembershipLogic.class, KernelNodeLogic.class, KernelConfigLogic.class,
				KernelRemoteLogic.class, LocalConfigProvider.class, ModuleManager.class, LicenceService.class,
				LicenceLogic.class, ServerLogic.class, PathProvider.class, KernelSettingsProducer.class,
				RolePermissionAssignment.class, AuthorizationRequirementsAnnouncer.class, KernelRoleLogic.class,
				KernelAuthorizationRequirements.class, KernelPermissions.class, InformationManager.class, UserSession.class, LocaleBean.class,
				RoleCertificateManager.class, KernelAuditingLogic.class, X509CertificateLogic.class, UserRoleMgtLogic.class, UserManager.class,
				SsmsAudit.class, ITTestAuditingLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class,
				KernelCVCertificateLogic.class, KernelTenantLogic.class, SpanInformationLogicKernel.class,
				TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class, IamLogin.class,
				SsmsMonitorManager.class, EventRequestLogic.class, KernelGroupLogic.class, KernelUserGroupLogic.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	LocalConfigProvider localConfigProvider;
	
	LocalConfigProvider mockLocalConfigProvider;	

	@Inject
	private RolePermissionLogic rpl;

	@Inject
	KernelRoleLogic krl;

	@Inject
	EntityManager em;
	
	@Inject
	TenantContext tenantContext;

	@Inject
	MasterTenant masterTenant;

	@Inject
	@Any
	Instance<AuthorizationRequirementsAnnouncer> authorizationRequirementsAnnouncer;	
	
	private Collection<String> errmsg = new ArrayList<>();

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

			setUpKernelSystemRoles();
			// create a not active and none system role
			roleFCMVW = createKernelRole(FCMVW, false, false, false);
		}

		tenantContext.initTenantByKsTenantId(masterTenant.getKsTenantId());
	}
	
	static final String SA = KernelRoles.SUPER_ADMIN;
	static final String AD = KernelRoles.ADMIN;
	static final String HD = KernelRoles.HELPDESK;
	static final String RV = KernelRoles.REVIEWER;
	static final String FCMVW = "FCM-Verwaltung";
	static final String FCMSC = "FCM-Service-Center";
	static KernelRole roleSA = null;
	static KernelRole roleAD = null;
	static KernelRole roleHD = null;
	static KernelRole roleRV = null;
	static KernelRole roleFCMVW = null;
	static KernelRolePermission rpSA_SVIEW = null;
	static KernelRolePermission rpSA_SRPMANAGE = null;
	static KernelRolePermission rpSA_KVIEW = null;
	static KernelRolePermission rpSA_SADVSET = null;
	static KernelRolePermission rpAD_SVIEW = null;
	static KernelRolePermission rpAD_SRPMANAGE = null;
	static KernelRolePermission rpAD_KVIEW = null;
	static KernelRolePermission rpHD_SVIEW = null;
	static KernelRolePermission rpRV_SVIEW = null;	
	private static final int rolePermissionCount = 58;
	private static final int rolePermissionCountSA = 34;

	@Test
	public void testAddRolePermission() throws RolePermissionLogicException {
		KernelRole roleNew1 = null;
		try {
			errmsg.clear();
			String testcase = "Test addRolePermission - ";
			// triggerupdate of unifiedRolePermissionCache does not work in Arquillian test
			try {
				rpl.addRolePermissions(null);
				errmsg.add(
						"does not throw IllegalArgumentException because of missing parameter List<KernelRolePermissionPK>");
			} catch (Exception e) {
				assertTrue(
						testcase + "missing parameter test throws not IllegalArgumentException '" + e.getClass() + "'",
						e instanceof IllegalArgumentException);
				assertEquals(
						testcase + "missing parameter test throws incorrect error message '" + e.getMessage() + "'",
						"List of KernelRolePermissionPK must not be null.", e.getMessage());
			} catch (AssertionError ae) {
				errmsg.add(testcase + "Step1 - " + ae.getMessage());
			}

			// test with empty list
			// not done any longer because the methode returns only in case of empty list

			// test add an existing assignment
			List<KernelRolePermissionPK> addRPList = new ArrayList<>();
			addRPList.add(new KernelRolePermissionPK(roleSA.getId(), KernelPermissions.S_SSMS_VIEW));
			try {
				rpl.addRolePermissions(addRPList);
				errmsg.add("does not throw RolePermissionLogicException because of permission to add already exists");
			} catch (RolePermissionLogicException e) {
				assertEquals(
						testcase + "add already exisiting krp test throws incorrect error code '"
								+ e.getErrorCode().name() + "'",
						RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED, e.getErrorCode());
				assertEquals(
						testcase + "add already exisiting krp test throws incorrect error message: " + e.getMessage(),
						RolePermissionErrorCode.ROLE_PERMISSION_ALREADY_EXIST.name(), e.getMessage());
			} catch (AssertionError ae) {
				errmsg.add(testcase + "Step3 - " + ae.getMessage());
			}

			// test only one new assignment with not active role
			addRPList.clear();
			addRPList.add(new KernelRolePermissionPK(roleFCMVW.getId(), KernelPermissions.S_SSMS_VIEW));
			try {
				rpl.addRolePermissions(addRPList);
			} catch (RolePermissionLogicException e) {
				assertTrue(
						"add only one new assignment with not active role failed because error code "
								+ e.getErrorCode().name() + ", error message '" + e.getMessage() + "'",
						e.getErrorCode() == RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED);
			} catch (AssertionError ae) {
				errmsg.add(testcase + "Step4 - " + ae.getMessage());
			}

			// test only one new assignment with an active role
			try {
				krl.activateRole(roleFCMVW, false);
				addRPList.clear();
				addRPList.add(new KernelRolePermissionPK(roleFCMVW.getId(), KernelPermissions.S_SSMS_VIEW));
				try {
					rpl.addRolePermissions(addRPList);
				} catch (RolePermissionLogicException e) {
					errmsg.add(testcase + "Step6 - Failed to add role permission. errorcode: " + e.getErrorCode().name()
							+ ", error message: " + e.getMessage());
				} catch (AssertionError ae) {
					errmsg.add(testcase + "Step6 - " + ae.getMessage());
				}
			} catch (RolePermissionLogicException e1) {
				errmsg.add(testcase + "Step5 - " + "Failed to activate roleFCMVW for test. Error: " + e1.getMessage());
			}

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSADD,
					FCMVW,
					KernelPermissions.S_SSMS_VIEW,
					KernelModuleControl.ID);

			// test try to add the role of test step before a second time
			addRPList.clear();
			addRPList.add(new KernelRolePermissionPK(roleFCMVW.getId(), KernelPermissions.S_SSMS_VIEW));
			try {
				// test if it can be added again (because getKernelRole.. is not tested here, it should throw already
				// exists exception error code
				rpl.addRolePermissions(addRPList);
			} catch (RolePermissionLogicException e) {
				assertTrue(
						"add only one new assignment failed because error code " + e.getErrorCode().name()
								+ ", error message '" + e.getMessage() + "'",
						e.getErrorCode() == RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED);
				assertTrue("Expected error message not send: " + e.getMessage(),
						e.getMessage().equals(RolePermissionErrorCode.ROLE_PERMISSION_ALREADY_EXIST.name()));
			} catch (AssertionError ae) {
				errmsg.add(testcase + "Step7 - " + ae.getMessage());
			}

			// test with list contain 1 new and 1 existing, none should be add
			addRPList.clear();
			roleNew1 = createKernelRole("roleNew1", true, false, false);
			try {
				assertNotNull("Failed to create roleNew1 test kernel role. Role is null.", roleNew1);
				addRPList.add(new KernelRolePermissionPK(roleNew1.getId(), KernelPermissions.S_SSMS_VIEW));
				addRPList.add(new KernelRolePermissionPK(roleFCMVW.getId(), KernelPermissions.S_SSMS_VIEW));
				try {
					rpl.addRolePermissions(addRPList);
				} catch (RolePermissionLogicException e) {
					assertTrue(
							"add only one new assignment failed because error code " + e.getErrorCode().name()
									+ ", error message '" + e.getMessage() + "'",
							e.getErrorCode() == RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED);
					assertTrue("Expected error message not send: " + e.getMessage(),
							e.getMessage().equals(RolePermissionErrorCode.ROLE_PERMISSION_ALREADY_EXIST.name()));
				}
				// test if the correct role permission assignment has been rolledback correctly - the correct roleNew1
				// must be add in the second try as single add successfully
				addRPList.clear();
				addRPList.add(new KernelRolePermissionPK(roleNew1.getId(), KernelPermissions.S_SSMS_VIEW));
				try {
					rpl.addRolePermissions(addRPList);
				} catch (RolePermissionLogicException e) {
					errmsg.add(testcase + "Step8 - Failed to add role permission. errorcode: " + e.getErrorCode().name()
							+ ", error message: " + e.getMessage());
				}
				AuditingTestUtils.verifyAudit(em,
						KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSADD,
						roleNew1.getRole(),
						KernelPermissions.S_SSMS_VIEW,
						KernelModuleControl.ID);
			} catch (AssertionError ae) {
				errmsg.add(testcase + "Step7 - " + ae.getMessage());
			}

			if (!errmsg.isEmpty()) {
				fail(retErrorString(errmsg));
			}
		} finally {
			removeRoleAndPermissions(roleNew1, KernelPermissions.S_SSMS_VIEW);
		}
	}

	@Test
	public void testGetKernelRolePermissionByIdAndPermission(){
		errmsg.clear();		
		String testcase = "Test getKernelRolePermission(IntegerId, String permission) - ";
		try {
			rpl.getKernelRolePermission(null, KernelPermissions.S_SSMS_VIEW);
			errmsg.add("does not throw RolePermissionLogicException because of missing parameter List<KernelRolePermissionPK>");
		} catch (Exception e) {
			assertTrue(testcase+"missing parameter test throws incorrect error code '"+e, e instanceof IllegalArgumentException);
		} catch (AssertionError ae) {
			errmsg.add(testcase+"Step1 - "+ae.getMessage());
		}		
		
		try {
			rpl.getKernelRolePermission(roleSA.getId(), "");
			errmsg.add("does not throw RolePermissionLogicException because of missing parameter List<KernelRolePermissionPK>");
		} catch (RolePermissionLogicException e) {
			assertEquals(testcase+"missing parameter test throws incorrect error code '"+e.getErrorCode().name()+"'", RolePermissionErrorCode.MISSING_PARAMETER, e.getErrorCode());
			assertEquals(testcase+"missing parameter test throws incorrect error message '"+e.getMessage()+"'", "Permission must not be null or empty.", e.getMessage());
		} catch (AssertionError ae) {
			errmsg.add(testcase+"Step2 - "+ae.getMessage());
		}		

		// the default assignments are created by the install scripts (as well for hsql) so they never will be empty only in case the install script will be changed for test 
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
			assertNull("Did not return null for role and permission which should not be assigned.", rpl.getKernelRolePermission(roleFCMVW.getId(), KernelPermissions.S_SSMS_VIEW));
		} catch (RolePermissionLogicException e) {
			throw new AssertionError("Failed to get test KernelRolePermission.");
		} catch (AssertionError ae){
			errmsg.add(testcase+"Step3 - "+ae.getMessage());
		}
		
		if (!errmsg.isEmpty()) {
			fail(retErrorString(errmsg));
		}		
	}
	
	@Test
	public void testGetKernelRolePermissions(){
		errmsg.clear();		
		String testcase = "Test getKernelRolePermissions() - ";
		List<KernelRolePermission> resKRPs = rpl.getKernelRolePermissions();
		try {
			assertFalse("Failed to get any role permission assignments.", resKRPs.isEmpty());
		} catch (AssertionError ae){
			errmsg.add(testcase+"Step1 - "+ae.getMessage());
		}
		try{
			assertEquals(testcase+"Not correct number of all currently assigned kernel permissions. Should be "+rolePermissionCount+" but is "+resKRPs.size(), rolePermissionCount, resKRPs.size());
		} catch (AssertionError ae){
			errmsg.add(testcase+"Step2 - "+ae.getMessage());
		}
		
		if (!errmsg.isEmpty()) {
			fail(retErrorString(errmsg));
		}				
	}
	
	@Test
	public void testGetAssignedKernelRolePermissionsMap(){
		errmsg.clear();		
		String testcase = "Test getAssignedKernelRolePermissionsMap() - ";
		Map<Integer, Set<Permission>> roleMap = rpl.getAssignedKernelRolePermissionsMap(null);
		try {
			assertFalse("Failed to create the assigned kernel role permissions map. Is empty.", roleMap.isEmpty());
		} catch (AssertionError ae){
			errmsg.add(testcase+"Step1 - "+ae.getMessage());
		}		
		try {
			assertTrue("Map contains incorrect count of keys (role Ids). Should be 4 but is "+roleMap.keySet().size(), roleMap.keySet().size()==4);
		} catch (AssertionError ae){
			errmsg.add(testcase+"Step2 - "+ae.getMessage());
		}
		int countpermsInMap = 0;
		for (int roleId : roleMap.keySet()) {
			Set<Permission> rolePerms = roleMap.get(roleId);
			countpermsInMap += rolePerms.size();
		}
		try{
			assertEquals(testcase+"Not correct number of all currently assigned kernel permissions. Should be "+rolePermissionCount+" but is "+ countpermsInMap,rolePermissionCount, countpermsInMap);
		} catch (AssertionError ae){
			errmsg.add(testcase+"Step2 - "+ae.getMessage());
		}
		if (!errmsg.isEmpty()) {
			fail(retErrorString(errmsg));
		}
	}

	@Test
	public void testGetAssignedPermissionsOfRole(){
		// step 1 - get from a role with assignments
		List<Permission> resPerm = rpl.getAssignedPermissionsOfRole(roleSA.getId());
		assertFalse("Failed to get any assinged permission for role "+SA, resPerm.isEmpty());
		assertEquals("Not correct number of assigned perssmions for role "+SA+". Should be "+rolePermissionCountSA+", but is "+resPerm.size(), rolePermissionCountSA, resPerm.size());

		// step 2 - get from a role with no assignments
		// needs a new list because resPerm is initiated as an unmodifiableList by the method result
		try {
			List<Permission> res = rpl.getAssignedPermissionsOfRole(roleFCMVW.getId());
			assertTrue("Test of getting assigned permissions of a role which has no assignments does not return an empty list. Size: "+res.size(), res.isEmpty());
		} catch (Exception ne) {
			fail("Test of getting assigned permissions of a role which has no assignments returns unexpected exception: " + ne);
		}
	}

	@Test
	public void testGetRoleNames(){
		String testcase = "Test getRoleNames() - ";
		try {
			List<String> rnList = rpl.getRoleNames();
			assertNotNull("No role names found.", rnList);
			assertTrue("Not all role names fetched. Should be 5 but is:"+rnList.size(), rnList.size()==5);
			assertTrue("Does not contain "+SA, rnList.contains(SA));
			assertTrue("Does not contain "+AD, rnList.contains(AD));
			assertTrue("Does not contain "+HD, rnList.contains(HD));
			assertTrue("Does not contain "+RV, rnList.contains(RV));
			assertTrue("Does not contain "+FCMVW, rnList.contains(FCMVW));
			assertFalse("Contains "+FCMSC+" but should not.", rnList.contains(FCMSC));
		} catch (AssertionError ae) {
			fail(testcase+ae.getMessage());
		}
	}
	
	@Test
	public void testGetPermissions(){
		String testcase = "Test getPermissions() - ";
		try {
			List<String> permList = rpl.getPermissionNames(null);
			assertNotNull("No permissions found. Null", permList);
			assertTrue("No permissions found", permList.size()>0);
			assertTrue("Not all announced permissions fetched:"+permList.size(), permList.size()==KernelPermissions.getKernelDefaultPermissions(true).size());
		} catch (AssertionError ae) {
			fail(testcase+ae.getMessage());
		}
	}
	
	
	@Test
	public void testGetModules(){
		String testcase = "Test getModules() - ";
		try {
			List<String> permList = rpl.getModules();
			assertNotNull("No permissions found. Null", permList);
			assertTrue("No permissions found", permList.size()>0);
			assertTrue("Not all announced permissions fetched:"+permList.size(), permList.size()==1);
		} catch (AssertionError ae) {
			fail(testcase+ae.getMessage());
		}
	}

	/*
	 * Test UTILS section
	 */
	
	/**
	 * creates a kernelrole entity and adds it to the DB. It returns the stored object
	 * @param roleName
	 * @param isActive
	 * @param isSystemRole
	 * @return the stored created kernel role entity
	 */
	private KernelRole createKernelRole(final String roleName, final Boolean isActive, final Boolean isSystemRole, final Boolean isAccessToAllUsers){
		KernelRole role = new KernelRole();
		role.setActive(isActive);
		role.setRole(roleName);
		role.setSystemRole(isSystemRole);
		role.setAccessToAllUsers(isAccessToAllUsers);
		try {
			// add role
			krl.addRole(role.getRole(), role.isActive(), role.isSystemRole(), isAccessToAllUsers);
		} catch (RolePermissionLogicException e) {
			throw new AssertionError("Failed to create kernel system roles during test setup: "+e.getMessage());
		};
		List<KernelRole> resList = krl.getKernelRoles(roleName, isActive, isSystemRole);
		if(resList.size() >= 1) {
			return resList.get(0);
		} else {
			return null;
		}
	}
	
	private KernelRole getKernelRoleByName(final String roleName, final Boolean isActive, final Boolean isSystemRole){
		List<KernelRole> resList = krl.getKernelRoles(roleName, isActive, isSystemRole); 
		if(resList.isEmpty()==false) {
			KernelRole role = resList.get(0);
			return role;
		} else {
			throw new AssertionError("Role '"+roleName+"' not found");
		}		
	}
	
	private void setUpKernelSystemRoles(){
		roleSA = getKernelRoleByName(SA, true, true);
		roleAD = getKernelRoleByName(AD, true, true);
		roleHD = getKernelRoleByName(HD, true, true);
		roleRV = getKernelRoleByName(RV, true, true);
	}
	
	private String retErrorString(Collection<String> errmsg) {
		String ret = "";
		if (!errmsg.isEmpty()) {
			int i=0;
			ret = "\n Error-Summary: ";
			for (String err : errmsg) {
				i++;
				ret += "\n" + String.valueOf(i)+". "+ err;
			}
		}
		return ret;
	}	
	
	/*
	 * ATTENTION: It is required to remove all permissions which are assigned to a group!   
	 */
	private void removeRoleAndPermissions(final KernelRole role, final String... permissionNames)
			throws RolePermissionLogicException {
		if (role == null) {
			return;
		}

		List<KernelRolePermission> permissionsToRemove = new ArrayList<>();
		for (String permissionName : permissionNames) {
			KernelRolePermission permission = rpl.getKernelRolePermission(role.getId(), permissionName);
			permissionsToRemove.add(permission);
		}

		rpl.removePermissions(permissionsToRemove, false);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				role.getRole(),
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);

		krl.removeRole(role);
	}
}
