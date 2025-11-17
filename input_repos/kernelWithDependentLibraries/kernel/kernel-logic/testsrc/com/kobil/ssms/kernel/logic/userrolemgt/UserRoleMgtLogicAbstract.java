package com.kobil.ssms.kernel.logic.userrolemgt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;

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

import com.kobil.ssms.kernel.entity.KernelRolePermission;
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
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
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
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogicException.UserRoleMgtErrorCode;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Roman Trenda / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class UserRoleMgtLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, TransactionMethodStackProducer.class, EntityTransactionInterceptor.class,
				KernelCommunicationLogic.class, RolePermissionLogic.class, KernelRolePermission.class,
				CommunicationManager.class, MembershipLogic.class, KernelNodeLogic.class, KernelConfigLogic.class,
				KernelRemoteLogic.class, LocalConfigProvider.class, ModuleManager.class, LicenceService.class,
				LicenceLogic.class, ServerLogic.class, PathProvider.class, KernelSettingsProducer.class,
				RolePermissionAssignment.class, AuthorizationRequirementsAnnouncer.class, KernelRoleLogic.class,
				KernelAuthorizationRequirements.class, KernelPermissions.class, InformationManager.class,
				UserRoleMgtLogic.class, UserManager.class, UserSession.class, RoleCertificateManager.class,
				X509CertificateLogic.class, KernelAuditingLogic.class, LocaleBean.class, SsmsAudit.class,
				ITTestAuditingLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	UserManager userManager;
	
	@Inject
	KernelRoleLogic kernelRoleLogic;
	
	@Inject
	UserRoleMgtLogic userRoleMgtLogic;

	@Inject
	EntityManager em;

	private static final int nonExistingRoleId = 9999;
	
	private static int systemRoleId1;
	private static int roleId1;
	private static int roleId2;
	private static int roleId3;

	private final String roleName1 = "ROLE1";
	private final String roleName2 = "ROLE2";

	private static boolean firstTest = true;

	@BeforeClass
	public static void setupClass() {
		firstTest = true;
	}

	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;

			String systemRoleName1 = "SYSTEMROLE1";
			String roleName3 = "ROLE3";

			kernelRoleLogic.addRoleAsSystemRole(systemRoleName1);
			kernelRoleLogic.addRole(roleName1, true, false, false);
			kernelRoleLogic.addRole(roleName2, true, false, false);
			kernelRoleLogic.addRole(roleName3, true, false, false);
			
			systemRoleId1 = kernelRoleLogic.getKernelRolesByName(systemRoleName1).get(0).getId();
			roleId1 = kernelRoleLogic.getKernelRolesByName(roleName1).get(0).getId();
			roleId2 = kernelRoleLogic.getKernelRolesByName(roleName2).get(0).getId();
			roleId3 = kernelRoleLogic.getKernelRolesByName(roleName3).get(0).getId();
		}
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void isUserAccessibleViaRole_AccessToAllUsers() throws Exception {
		String userLoginId = "isUserAccessibleViaRole_AccessToAllUsers";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertTrue("Role not assigned.", userRoleMgtLogic.isUserAccessibleViaRole(systemRoleId1, uid));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserAccessibleViaRole_UserNotFound() throws Exception {
		try {
			userRoleMgtLogic.isUserAccessibleViaRole(roleId1, "uidNotExisting");
			fail("Exception expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("Wrong error code.", UserRoleMgtErrorCode.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message.", "The userId [uidNotExisting] does not exist.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void isUserAccessibleViaRole_RoleIdNotFound() throws Exception {
		String userLoginId = "isUserAccessibleViaRole_RoleIdNotFound";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertFalse("Role must not be assigned.", userRoleMgtLogic.isUserAccessibleViaRole(nonExistingRoleId, uid));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserAccessibleViaRole_NotAccessToAllUsers() throws Exception {
		String userLoginId = "isUserAccessibleViaRole_NpotAccessToAllUsers";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertFalse("Role must not be assigned.", userRoleMgtLogic.isUserAccessibleViaRole(roleId1, uid));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserAccessibleViaRole_RoleNotAssigned() throws Exception {
		String userLoginId = "isUserAccessibleViaRole_RoleNotAssigned";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertFalse("Role assigned.", userRoleMgtLogic.isUserAccessibleViaRole(roleId3, uid));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserLoginIdAccessibleViaRole_AccessToAllUsers() throws Exception {
		String userLoginId = "isUserLoginIdAccessibleViaRole_AccessToAllUsers";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertTrue("Role not assigned.", userRoleMgtLogic.isUserLoginIdAccessibleViaRole(systemRoleId1, userLoginId));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserLoginIdAccessibleViaRolee_UserNotFound() {
		try {
			userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId1, "userNotExisting");
			fail("Exception expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("Wrong error code.", UserRoleMgtErrorCode.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message.", "Failed to receive user [userId=userNotExisting] from database.", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void isUserLoginIdAccessibleViaRole_RoleIdNotFound() throws Exception {
		String userLoginId = "isUserLoginIdAccessibleViaRole_RoleIdNotFound";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertFalse("Role must not be assigned.", userRoleMgtLogic.isUserLoginIdAccessibleViaRole(nonExistingRoleId, userLoginId));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserLoginIdAccessibleViaRole_NotAccessToAllUsers() throws Exception {
		String userLoginId = "isUserLoginIdAccessibleViaRole_NpotAccessToAllUsers";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertFalse("Role must not be assigned.", userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId1, userLoginId));
		// Validation of audit data not needed here
	}

	@Test
	public void isUserLoginIdAccessibleViaRole_RoleNotAssigned() throws Exception {
		String userLoginId = "isUserLoginIdAccessibleViaRole_RoleNotAssigned";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertFalse("Role assigned.", userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId3, userLoginId));
		// Validation of audit data not needed here

	}

	@Test
	public void userRoleAccessAuthorization_UserDoesNotExist() throws Exception {
		String uid = "uidNotExistingUser";

		try {
			userRoleMgtLogic.userRoleAccessAuthorization(uid, null);
			fail("Exception expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("Wrong error code.", UserRoleMgtErrorCode.USER_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message.", "The userId [uidNotExistingUser] does not exist.", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void userRoleAccessAuthorization_RemoveRoles_NoRolesExist() throws Exception {
		String userLoginId = "userRoleAccessAuthorization_RemoveRoles_NoRolesExist";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		try {
			userRoleMgtLogic.userRoleAccessAuthorization(uid, null);
			fail("Exception expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("Wrong error code.", UserRoleMgtErrorCode.USER_ALREADY_HAS_NO_ACCESS_AUTH, e.getErrorCode());
			assertEquals("Wrong error message.", "The user [userId: " + uid + "] already has no access authorization to any role.", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void userRoleAccessAuthorization_RoleDoesNotExist() throws Exception {
		String userLoginId = "userRoleAccessAuthorization_RoleDoesNotExist";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		List<Integer> rolesList = Arrays.asList(nonExistingRoleId);

		try {
			userRoleMgtLogic.userRoleAccessAuthorization(uid, rolesList);
			fail("Exception expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("Wrong error code.", UserRoleMgtErrorCode.ROLE_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message.", "Role not found. roleId=9999", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void userRoleAccessAuthorization_AssignRoles() throws Exception {
		String userLoginId = "userRoleAccessAuthorization_AssignRoles";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));
		
		assertEquals("User has no assigned rule.", 0, userRoleMgtLogic.getAuthorizedRoleIds(uid).size());

		List<Integer> rolesList = Arrays.asList(roleId1, roleId2);
		userRoleMgtLogic.userRoleAccessAuthorization(uid, rolesList);
		assertTrue("Role not assigned.", userRoleMgtLogic.isUserAccessibleViaRole(roleId1, uid));
		assertTrue("Role not assigned.", userRoleMgtLogic.isUserAccessibleViaRole(roleId2, uid));
		assertEquals("User has no assigned rule.", 2, userRoleMgtLogic.getAuthorizedRoleIds(uid).size());
		
		// Note: even systemRoleId1 is NOT DIRECTLY ASSIGNED to the user, true is returned (because systemRoleId1 has flag isAccessToAllUsers) 
		assertTrue("Role not assigned.", userRoleMgtLogic.isUserAccessibleViaRole(systemRoleId1, uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSERROLE, KernelAuditingAction.SSMSASSIGN,
				uid,
				String.format( "%s, %s", roleName1, roleName2),
				KernelModuleControl.ID);
	}

	/**User are not assigned to roles, when the role has flag isAccessToAllUsers
	 * @throws Exception
	 */
	@Test
	public void userRoleAccessAuthorization_AssignRole_AccessToAllUsers() throws Exception {
		String userLoginId = "userRoleAccessAuthorization_AssignRole_AccessToAllUsers";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		assertEquals("User has no assigned rule.", 0, userRoleMgtLogic.getAuthorizedRoleIds(uid).size());

		List<Integer> rolesList = Arrays.asList(systemRoleId1);
		userRoleMgtLogic.userRoleAccessAuthorization(uid, rolesList);

		assertEquals("User has no assigned rule.", 0, userRoleMgtLogic.getAuthorizedRoleIds(uid).size());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSERROLE, KernelAuditingAction.SSMSASSIGN,
				uid,
				"",
				KernelModuleControl.ID);

	}

	@Test
	public void getAssignedUsers_UnknownRoleId() throws Exception {
		List<String> assignedUsers = userRoleMgtLogic.getAssignedUsers(nonExistingRoleId);
		assertEquals("Wrong number of assigned users.", 0, assignedUsers.size());
		// Validation of audit data not needed here
	}

	@Test
	public void getAssignedUsers() throws Exception {
		String userLoginId1 = "getAssignedUsers1";
		String uid1 = userManager.addUser(userLoginId1);
		assertTrue("User not added.", userManager.userExists(uid1));
		String userLoginId2 = "getAssignedUsers2";
		String uid2 = userManager.addUser(userLoginId2);
		assertTrue("User not added.", userManager.userExists(uid2));
		String uidAnotherUser = userManager.addUser("anotherUser");
		
		int countUsersCurrentlyAssignedToRoleId1 = userRoleMgtLogic.getAssignedUsers(roleId1).size();
		int countUsersCurrentlyAssignedToRoleId2 = userRoleMgtLogic.getAssignedUsers(roleId2).size();

		List<Integer> rolesList_A = Arrays.asList(roleId1, roleId2);
		List<Integer> rolesList_B = Arrays.asList(roleId2);
		userRoleMgtLogic.userRoleAccessAuthorization(uid1, rolesList_A);

		userRoleMgtLogic.userRoleAccessAuthorization(uid2, rolesList_B);

		List<String> assignedUsers_roleId1 = userRoleMgtLogic.getAssignedUsers(roleId1);
		assertEquals("Wrong number of assigned users.", countUsersCurrentlyAssignedToRoleId1 + 1, assignedUsers_roleId1.size());
		assertTrue("User not assigned.", assignedUsers_roleId1.contains(uid1));
		assertFalse("User wrongly assigned.", assignedUsers_roleId1.contains(uid2));
		assertFalse("User assigned.", assignedUsers_roleId1.contains(uidAnotherUser));

		List<String> assignedUsers_roleId2 = userRoleMgtLogic.getAssignedUsers(roleId2);
		assertEquals("Wrong number of assigned users.", countUsersCurrentlyAssignedToRoleId2 + 2, assignedUsers_roleId2.size());
		assertTrue("User not assigned.", assignedUsers_roleId2.contains(uid1));
		assertTrue("User not assigned.", assignedUsers_roleId2.contains(uid2));
		assertFalse("User wrongly assigned.", assignedUsers_roleId2.contains(uidAnotherUser));

		// Validation of audit data not needed here
	}

	@Test
	public void getAllAuthorizedRoleIds() throws Exception {
		String userLoginId1 = "getAllAuthorizedRoleIds1";
		String uid1 = userManager.addUser(userLoginId1);
		assertTrue("User not added.", userManager.userExists(uid1));
		String userLoginId2 = "getAllAuthorizedRoleIds2";
		String uid2 = userManager.addUser(userLoginId2);
		assertTrue("User not added.", userManager.userExists(uid2));
		
		List<Integer> rolesList_A = Arrays.asList(roleId1, roleId2);
		List<Integer> rolesList_B = Arrays.asList(roleId2);
		userRoleMgtLogic.userRoleAccessAuthorization(uid1, rolesList_A);

		userRoleMgtLogic.userRoleAccessAuthorization(uid2, rolesList_B);

		List<Integer> assignedRoles_uid1 = userRoleMgtLogic.getAllAuthorizedRoleIds(uid1);
		assertEquals("Wrong number of assigned roles.", 7, assignedRoles_uid1.size()); // 4 kernel system roles + 1 unit test system role + 2 assigned roles
		assertTrue("Role not assigned.", assignedRoles_uid1.contains(roleId1));
		assertTrue("Role not assigned.", assignedRoles_uid1.contains(roleId2));
		assertTrue("Role not assigned.", assignedRoles_uid1.contains(systemRoleId1));
		assertFalse("Role asigned.", assignedRoles_uid1.contains(roleId3));

		List<Integer> assignedRoles_uid2 = userRoleMgtLogic.getAllAuthorizedRoleIds(uid2);
		assertEquals("Wrong number of assigned roles.", 6, assignedRoles_uid2.size()); // 4 kernel system roles + 1 unit test system role + 1 assigned role
		assertFalse("Role assigned.", assignedRoles_uid2.contains(roleId1));
		assertTrue("Role not assigned.", assignedRoles_uid2.contains(roleId2));
		assertTrue("Role not assigned.", assignedRoles_uid2.contains(systemRoleId1));
		assertFalse("Role asigned.", assignedRoles_uid2.contains(roleId3));

		// Validation of audit data not needed here
	}
}