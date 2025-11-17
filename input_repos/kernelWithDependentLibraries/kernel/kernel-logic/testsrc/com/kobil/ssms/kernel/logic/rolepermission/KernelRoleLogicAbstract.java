package com.kobil.ssms.kernel.logic.rolepermission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.FileInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.List;

import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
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
import com.kobil.ssms.kernel.logic.permission.AuthorizationRequirementsAnnouncer;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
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
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

/**
 * @author Joachim Frank
 */
@RunWith(Arquillian.class)
public abstract class KernelRoleLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, TransactionMethodStackProducer.class,
				EntityTransactionInterceptor.class, KernelCommunicationLogic.class, RolePermissionLogic.class,
				KernelRolePermission.class, CommunicationManager.class, MembershipLogic.class, KernelNodeLogic.class,
				KernelConfigLogic.class, KernelRemoteLogic.class, LocalConfigProvider.class, ModuleManager.class,
				LicenceService.class, LicenceLogic.class, ServerLogic.class, PathProvider.class, KernelSettingsProducer.class,
				RolePermissionAssignment.class, AuthorizationRequirementsAnnouncer.class, KernelRoleLogic.class,
				KernelAuthorizationRequirements.class, KernelPermissions.class, RoleCertificateManager.class,
				CertificateDataObject.class, InformationManager.class, UserSession.class, X509CertificateLogic.class,
				KernelAuditingLogic.class, LocaleBean.class, UserRoleMgtLogic.class, UserManager.class,
				SsmsAudit.class, ITTestAuditingLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				KernelTenantLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	private final static String TESTDATA_FOLDER = "testdata/x509CertificateLogicCertificates/";
	private static final int DEFAULT_ROLE_COUNT = 4; // by default the install scripts for kernel inserts 4 roles
	
	@Inject
	private KernelRoleLogic kernelRoleLogic;
	
	@Inject
	private TenantContext tenantContext;
	
	@Inject
	@Any
	private Instance<AuthorizationRequirementsAnnouncer> authorizationRequirementsAnnouncer;

	@Inject
	EntityManager em;

	protected abstract DatabaseTypes getDatabaseType() throws Exception;
	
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
	public void getRoleNames(){
		List<String> roleNames = kernelRoleLogic.getRoleNames();
		validateRoleNames(roleNames, DEFAULT_ROLE_COUNT);
	}

	@Test
	public void addRole_RoleNameMissing() {
		try {
			kernelRoleLogic.addRole(null, true, true, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_MISSING, e.getErrorCode());
			assertEquals("Wrong error message", "Role name must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRole_RoleNameEmpty() {
		try {
			kernelRoleLogic.addRole("", true, true, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_MISSING, e.getErrorCode());
			assertEquals("Wrong error message", "Role name must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRole_RoleAlreadyExists() {
		String existingRoleName = KernelRoles.HELPDESK;
		try {
			kernelRoleLogic.addRole(existingRoleName, true, true, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_EXISTS, e.getErrorCode());
			assertEquals("Wrong error message", "Role already exists: HELPDESK", e.getMessage());
		}
	}

	@Test
	public void addRole_RoleNameTooLong() {
		String moreThan128 = "123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789"; // 129 chars
		try {
			kernelRoleLogic.addRole(moreThan128, true, true, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_TOO_LONG, e.getErrorCode());
			assertEquals("Wrong error message", "Role name is too long: 123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789", e.getMessage());
		}
	}

	@Test
	public void addRole_Active_NotSystemRole() throws Exception {
		String newRoleName = "addRole_Active_NotSystemRole";
		boolean isActive = true;
		boolean isSystemRole = false;
		boolean accessToAllUsers = true;

		List<String> roleNames = kernelRoleLogic.getRoleNames();
		validateRoleNames(roleNames, DEFAULT_ROLE_COUNT);
		try {
			kernelRoleLogic.addRole(newRoleName, isActive, isSystemRole, accessToAllUsers);

			roleNames = kernelRoleLogic.getRoleNames();
			validateRoleNames(roleNames, DEFAULT_ROLE_COUNT + 1, newRoleName);
			validateKernelRoleInDb(newRoleName, isActive, isSystemRole, accessToAllUsers);

			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD, newRoleName,
					String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
							newRoleName, accessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
					KernelModuleControl.ID);
		} finally {
			// remove the added role
			List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRoles(newRoleName, isActive, isSystemRole);
			assertEquals("wrong size", 1, kernelRoles.size());
			kernelRoleLogic.removeRole(kernelRoles.get(0));
			assertEquals("Wrong size", DEFAULT_ROLE_COUNT, kernelRoleLogic.getRoleNames().size());
		}
	}

	@Test
	public void addRole_Active_SystemRole() throws Exception {
		String newRoleName = "addRole_Active_SystemRole";
		boolean isActive = true;
		boolean isSystemRole = true;
		boolean accessToAllUsers = true;
		
		List<String> roleNames = kernelRoleLogic.getRoleNames();
		assertEquals("Wrong size", DEFAULT_ROLE_COUNT, roleNames.size());
		
		try {
			kernelRoleLogic.addRole(newRoleName, isActive, isSystemRole, accessToAllUsers);

			roleNames = kernelRoleLogic.getRoleNames();
			validateRoleNames(roleNames, DEFAULT_ROLE_COUNT + 1, newRoleName);
			validateKernelRoleInDb(newRoleName, isActive, isSystemRole, accessToAllUsers);

			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD, newRoleName,
					String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
							newRoleName, accessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
					KernelModuleControl.ID);
		} finally {
			removeAddedSystemRole(newRoleName);
		}
	}

	@Test
	public void addRole_InActive_NotSystemRole() throws Exception {
		String newRoleName = "addRole_Active_NotSystemRole";
		boolean isActive = false;
		boolean isSystemRole = false;
		boolean accessToAllUsers = true;
		
		List<String> roleNames = kernelRoleLogic.getRoleNames();
		validateRoleNames(roleNames, DEFAULT_ROLE_COUNT);
		
		try {
			kernelRoleLogic.addRole(newRoleName, isActive, isSystemRole, accessToAllUsers);

			roleNames = kernelRoleLogic.getRoleNames();
			validateRoleNames(roleNames, DEFAULT_ROLE_COUNT + 1, newRoleName);
			validateKernelRoleInDb(newRoleName, isActive, isSystemRole, accessToAllUsers);

			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD, newRoleName,
					String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
							newRoleName, accessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
					KernelModuleControl.ID);
		} finally {
			// remove the added role
			List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRoles(newRoleName, isActive, isSystemRole);
			assertEquals("wrong size", 1, kernelRoles.size());
			kernelRoleLogic.removeRole(kernelRoles.get(0));
			assertEquals("Wrong size", DEFAULT_ROLE_COUNT, kernelRoleLogic.getRoleNames().size());
		}
	}

	@Test
	public void addRole_InActive_SystemRole() throws Exception {
		String newRoleName = "addRole_Active_SystemRole";
		boolean isActive = false;
		boolean isSystemRole = true;
		boolean accessToAllUsers = true;
		
		List<String> roleNames = kernelRoleLogic.getRoleNames();
		assertEquals("Wrong size", DEFAULT_ROLE_COUNT, roleNames.size());
		
		try {
			kernelRoleLogic.addRole(newRoleName, isActive, isSystemRole, accessToAllUsers);

			roleNames = kernelRoleLogic.getRoleNames();
			validateRoleNames(roleNames, DEFAULT_ROLE_COUNT + 1, newRoleName);
			validateKernelRoleInDb(newRoleName, isActive, isSystemRole, accessToAllUsers);

			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD, newRoleName,
					String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
							newRoleName, accessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
					KernelModuleControl.ID);
		} finally {
			removeAddedSystemRole(newRoleName);
		}
	}

	@Test
	public void addRoleAsSystemRole_RoleNameMissing() {
		try {
			kernelRoleLogic.addRoleAsSystemRole(null);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_MISSING, e.getErrorCode());
			assertEquals("Wrong error message", "Role name must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRoleAsSystemRole_RoleNameEmpty() {
		try {
			kernelRoleLogic.addRoleAsSystemRole("");
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_MISSING, e.getErrorCode());
			assertEquals("Wrong error message", "Role name must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void addRoleAsSystemRole_RoleAlreadyExists() {
		String existingRoleName = KernelRoles.HELPDESK;
		try {
			kernelRoleLogic.addRoleAsSystemRole(existingRoleName);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_EXISTS, e.getErrorCode());
			assertEquals("Wrong error message", "Role already exists: HELPDESK", e.getMessage());
		}
	}

	@Test
	public void addRoleAsSystemRole_RoleNameTooLong() {
		String moreThan128 = "123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789"; // 129 chars
		try {
			kernelRoleLogic.addRoleAsSystemRole(moreThan128);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_TOO_LONG, e.getErrorCode());
			assertEquals("Wrong error message", "Role name is too long: 123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789", e.getMessage());
		}
	}

	@Test
	public void addRoleAsSystemRole() throws Exception {
		String newRoleName = "addRole_Active_SystemRole";
		boolean isActive = true;
		boolean isSystemRole = true;
		boolean accessToAllUsers = true;
		
		List<String> roleNames = kernelRoleLogic.getRoleNames();
		assertEquals("Wrong size", DEFAULT_ROLE_COUNT, roleNames.size());
		
		try {
			kernelRoleLogic.addRoleAsSystemRole(newRoleName);

			roleNames = kernelRoleLogic.getRoleNames();
			validateRoleNames(roleNames, DEFAULT_ROLE_COUNT + 1, newRoleName);
			validateKernelRoleInDb(newRoleName, isActive, isSystemRole, accessToAllUsers);

			AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD, newRoleName,
					String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
							newRoleName, accessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
					KernelModuleControl.ID);
		} finally {
			removeAddedSystemRole(newRoleName);
		}
	}

	@Test
	public void removeRole_RoleIsNull() throws RolePermissionLogicException {
		try {
			kernelRoleLogic.removeRole(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_MISSING_ROLE_TO_REMOVE, e.getMessage());
		}
	}

	@Test
	public void removeRole_RoleDoesNotExist() {
		KernelRole role = new KernelRole();
		role.setRole("RoleDoesNotExist");
		try {
			kernelRoleLogic.removeRole(role);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message", "Role scheduled for deletion not found in data base: 0, RoleDoesNotExist", e.getMessage());
		}
	}

	@Test
	public void removeRole_RoleAssignedToCertificate() throws Exception {
		KernelX509Certificate assignedCert = null;
		int roleId = 0;
		String roleName = "removeRole_RoleAssignedToCertificate";

		try {
			kernelRoleLogic.addRole(roleName, true, false, false);
			roleId = kernelRoleLogic.getRoleIDByName(roleName, true, false);
			assignedCert = createKernelX509CertificateFromFile("ssms-superadmin.crt",
					"ssms-superadmin.p12");
			assignToRole(assignedCert, roleId);
		
			KernelRole kernelRole = kernelRoleLogic.getKernelRoleById(roleId);
			kernelRoleLogic.removeRole(kernelRole);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_ASSIGNED, e.getErrorCode());
			assertEquals("Wrong error message", "Role is assigned to certificate(s).", e.getMessage());
		} finally {
			removeCert(assignedCert);
			if (roleId != 0) {
				removeAddedRole(roleId);
			}
		}
	}

	@Test
	public void removeRole_RoleHasAssignedPermissions() {
		// Role SuperAdmin has assigned permissions.
		KernelRole roleSuperAdmin = kernelRoleLogic.getKernelRoles(KernelRoles.SUPER_ADMIN, true, true).get(0);

		try {
			kernelRoleLogic.removeRole(roleSuperAdmin);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_HAS_ASSIGNED_PERMISSIONS, e.getErrorCode());
			assertEquals("Wrong error message", null, e.getMessage());
		}
	}

	@Test
	public void removeRole_UnassignedRole() throws Exception {
		String newRoleName = "removeRole_UnassignedRole";
		boolean isActive = true;
		boolean isSystemRole = false;
		boolean accessToAllUsers = false;

		KernelRole unassignedRole = createKernelRoleInDb(newRoleName, isActive, isSystemRole, accessToAllUsers);

		kernelRoleLogic.removeRole(unassignedRole);
		assertNull("KernelRole must not exist", kernelRoleLogic.getKernelRoleById(unassignedRole.getId()));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSREMOVE, newRoleName,
				String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
						newRoleName, accessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
				KernelModuleControl.ID);
	}

	@Test
	public void removeRole_UnassignedSystemRole() throws Exception {
		KernelRole unassignedSystemRole = createKernelRoleInDb("removeRole_UnassignedSystemRole", true, true, true);

		try {
			kernelRoleLogic.removeRole(unassignedSystemRole);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.DELETE_SYSTEMROLE_FORBIDDEN, e.getErrorCode());
			assertTrue("Wrong error message", e.getMessage().contains("Role scheduled for deletion is a system role and is not allowed to delete: "));
		} finally {
			removeAddedSystemRole(unassignedSystemRole.getRole());
		}
	}

	@Test
	public void modifyRole_RoleIsNull() throws RolePermissionLogicException {
		try {
			kernelRoleLogic.modifyRole(null, null, false);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_MISSING_OLD_ROLE_TO_RENAME, e.getMessage());
		}
	}

	@Test
	public void modifyRole_NewRoleNameIsNull() {
		KernelRole roleReviewer = getKernelRoleByName(KernelRoles.REVIEWER, true, true);
		try {
			kernelRoleLogic.modifyRole(roleReviewer, null, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.NEW_ROLE_NAME_MISSING, e.getErrorCode());
			assertEquals("Wrong error message", "New role name missing.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_NewRoleNameAlreadyExists() {
		KernelRole roleReviewer = getKernelRoleByName(KernelRoles.REVIEWER, true, true);
		String existingRoleName = KernelRoles.SUPER_ADMIN;
		try {
			kernelRoleLogic.modifyRole(roleReviewer, existingRoleName, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.NEW_ROLE_NAME_EXISTS, e.getErrorCode());
			assertEquals("Wrong error message", "A role with a name equal to new role name already exists.", e.getMessage());
		}
	}

	/**It is not allowed to take away the permission AccessToAllUsers from a system role.
	 * @throws RolePermissionLogicException
	 */
	@Test
	public void modifyRole_SystemRoleMustHaveAccessToAllUsers() {
		KernelRole systemRole = getKernelRoleByName(KernelRoles.SUPER_ADMIN, true, true);
		try {
			kernelRoleLogic.modifyRole(systemRole, systemRole.getRole(), false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.SYSTEM_ROLE_MUST_HAVE_ACCESS_TO_ALL_USERS, e.getErrorCode());
			assertEquals("Wrong error message", "System role must have access to all users. It cannot be removed.", e.getMessage());
		}
	}

	@Test
	public void modifyRole_RoleNameTooLong() {
		String moreThan128 = "123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789"; // 129 chars
		KernelRole systemRole = getKernelRoleByName(KernelRoles.SUPER_ADMIN, true, true);
		try {
			kernelRoleLogic.modifyRole(systemRole, moreThan128, true);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_NAME_TOO_LONG, e.getErrorCode());
			assertEquals("Wrong error message", "Role name is too long", e.getMessage());
		}
	}

	@Test
	public void modifyRole_RenameNonSystemRole() throws Exception {
		boolean isActive = true;
		boolean isSystemRole = false;
		boolean isAccessToAllUsers = false;
		String oldRoleName = "modifyRole_RenameNonSystemRole";
		String newName = "RoleNew";

		Integer id = null;
		try {
			KernelRole nonSystemRole = createKernelRoleInDb(oldRoleName, isActive, isSystemRole, isAccessToAllUsers);
			KernelRole kernelRoleInDb = getKernelRoleByName(oldRoleName);
			assertNotNull(kernelRoleInDb);
			id = kernelRoleInDb.getId();
			kernelRoleLogic.modifyRole(nonSystemRole, newName, isAccessToAllUsers);
			kernelRoleInDb = getKernelRoleByName(oldRoleName);
			assertNull(kernelRoleInDb);
			validateKernelRoleInDb(newName, isActive, isSystemRole, isAccessToAllUsers);

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSMODIFY,
					oldRoleName,
					String.format("role: new=%s, old=%s;  ", newName, oldRoleName),
					KernelModuleControl.ID);
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void modifyRole_RenameSystemRole() throws Exception {
		boolean isActive = true;
		boolean isSystemRole = true;
		boolean isAccessToAllUsers = true;
		String oldRoleName = "modifyRole_RenameSystemRole";
		String newName = "systemRoleNew";

		try {
			KernelRole systemRole = createKernelRoleInDb(oldRoleName, isActive, isSystemRole, isAccessToAllUsers);
			KernelRole kernelRoleInDb = getKernelRoleByName(oldRoleName);
			assertNotNull(kernelRoleInDb);
			kernelRoleLogic.modifyRole(systemRole, newName, isAccessToAllUsers);
			kernelRoleInDb = getKernelRoleByName(oldRoleName);
			assertNull(kernelRoleInDb);
			validateKernelRoleInDb(newName, isActive, isSystemRole, isAccessToAllUsers);

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSMODIFY,
					oldRoleName,
					String.format("role: new=%s, old=%s;  ", newName, oldRoleName),
					KernelModuleControl.ID);
		} finally {
			removeAddedSystemRole(newName);
		}
	}

	@Test
	public void modifyRole_GiveAccessToAllUsers() throws Exception {
		boolean isActive = true;
		boolean isSystemRole = false;
		boolean isAccessToAllUsers = false;
		String roleName = "modifyRole_GiveAccessToAllUsers";
		boolean newIsAccessToAllUsers = true;

		Integer id = null;
		try {
			KernelRole nonSystemRole = createKernelRoleInDb(roleName, isActive, isSystemRole, isAccessToAllUsers);
			KernelRole kernelRoleInDb = getKernelRoleByName(roleName);
			assertNotNull(kernelRoleInDb);
			id = kernelRoleInDb.getId();
			kernelRoleLogic.modifyRole(nonSystemRole, nonSystemRole.getRole(), newIsAccessToAllUsers);
			validateKernelRoleInDb(roleName, isActive, isSystemRole, newIsAccessToAllUsers);

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSMODIFY,
					roleName,
					String.format("accessToAllUsers: new=true, old=false;  ", newIsAccessToAllUsers, isAccessToAllUsers),
					KernelModuleControl.ID);
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void getRoleListCount_FilterIsNull() throws Exception {
		CombinedFilter cfilter = null;
		try {
			kernelRoleLogic.getRoleListCount(cfilter);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_MISSING_PARAMETER_FILTER_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void getRoleListCount_success() throws Exception {
		FilterCollection<InternalSearchFilter> usableFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		usableFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "*"));
		long count = kernelRoleLogic.getRoleListCount(usableFilters);
		assertEquals("Wrong count", DEFAULT_ROLE_COUNT, count); // 4 roles are created during setup

		usableFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		usableFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "*SUPER*"));
		count = kernelRoleLogic.getRoleListCount(usableFilters); // only SUPER_ADMIN should be found
		assertEquals("Wrong count", 1, count);

		usableFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		usableFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "*ADMIN*"));
		count = kernelRoleLogic.getRoleListCount(usableFilters);
		assertEquals("Wrong count", 2, count);

		usableFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		usableFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "test"));
		count = kernelRoleLogic.getRoleListCount(usableFilters);
		assertEquals("Wrong count", 0, count);
	}

	@Test
	public void getRoleList_FilterIsNull() throws Exception {
		CombinedFilter cfilter = null;
		try {
			kernelRoleLogic.getRoleList(cfilter, true, null, null).getValues();
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_ERROR_FILTER_NULL, e.getMessage());
		}
	}

	@Test
	public void getRoleList_FilterByRoleName() throws Exception {
		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		List<KernelRole> list = kernelRoleLogic.getRoleList(cFilter, true, null, null).getValues();
		assertEquals("Wrong size", DEFAULT_ROLE_COUNT, list.size());

		internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "SUPER_ADMIN"));
		userFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		list = kernelRoleLogic.getRoleList(cFilter, true, null, null).getValues();
		assertEquals("Wrong size", 1, list.size());
		validateKernelRole(list.get(0), KernelRoles.SUPER_ADMIN, true, true, true);

		internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "*ADMIN*"));
		userFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		list = kernelRoleLogic.getRoleList(cFilter, true, null, null).getValues();
		assertEquals("Wrong size", 2, list.size());
		if (KernelRoles.SUPER_ADMIN.equals(list.get(0).getRole())) {
			validateKernelRole(list.get(0), KernelRoles.SUPER_ADMIN, true, true, true);
			validateKernelRole(list.get(1), KernelRoles.ADMIN, true, true, true);
		} else {
			validateKernelRole(list.get(0), KernelRoles.ADMIN, true, true, true);
			validateKernelRole(list.get(1), KernelRoles.SUPER_ADMIN, true, true, true);
		}

		internalFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.AND);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelRole_.role,
				FilterConditionType.EQUALS, "test"));
		userFilters = new FilterCollection<InternalSearchFilter>(LogicalOperators.OR);
		cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		list = kernelRoleLogic.getRoleList(cFilter, true, null, null).getValues();
		assertEquals("Wrong size", 0, list.size());
	}

	@Test
	public void getRoleList_FilterByAccessToAllUsers() throws Exception {
		boolean accessToAllUsers = false;
		boolean isActive = true;
		boolean isSystemRole = false;
		String roleName = "getRoleList_FilterByAccessToAllUsers";
		KernelRole createdRole = createKernelRoleInDb(roleName, isActive, isSystemRole, accessToAllUsers);
		
		try {
			FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.AND);
			internalFilters.addFilter(JPAFilterHelper.createBooleanInternalSearchFilter(1, KernelRole_.accessToAllUsers,
					FilterConditionType.EQUALS, false));
			FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.OR);
			CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
			List<KernelRole> list = kernelRoleLogic.getRoleList(cFilter, true, null, null).getValues();
			assertEquals("Wrong size", 1, list.size());
			validateKernelRole(list.get(0), roleName, isActive, isSystemRole, accessToAllUsers);
		} finally {
			removeAddedRole(createdRole.getId());
		}
	}

	@Test
	public void activateRole_RoleMissing() throws Exception {
		KernelRole role = null;
		try {
			kernelRoleLogic.activateRole(role, false);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_MISSING_PARAMTER_KERNEL_ROLE_ROLE_ID, e.getMessage());
		}
	}

	@Test
	public void activateRole_RoleDoesNotExist() {
		KernelRole role = new KernelRole();
		role.setRole("RoleDoesNotExist");
		try {
			kernelRoleLogic.activateRole(role, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message", "Role does not exist: RoleDoesNotExist", e.getMessage());
		}
	}

	@Test
	public void activateRole_RoleAlreadyActive() {
		KernelRole superAdminRole = getKernelRoleByName(KernelRoles.SUPER_ADMIN);
		assertTrue("Role must be active", kernelRoleLogic.isKernelRoleActive(superAdminRole.getId()));
		try {
			kernelRoleLogic.activateRole(superAdminRole, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_ALREADY_ACTIVE, e.getErrorCode());
			assertEquals("Wrong error message", "Role is already active: SUPER_ADMIN", e.getMessage());
		}
	}

	@Test
	public void activateRole_success() throws Exception {
		String roleName = "RoleNotActive";
		Boolean isActive = false;
		Boolean isSystemRole = false;

		Integer id = null;
		try {
			KernelRole deactivatedRole = createKernelRoleInDb(roleName, isActive, isSystemRole, false);
			id = deactivatedRole.getId();
			assertFalse("Role must be inactive", kernelRoleLogic.isKernelRoleActive(deactivatedRole.getId()));
			kernelRoleLogic.activateRole(deactivatedRole, false);
			assertTrue("Role must be active", kernelRoleLogic.isKernelRoleActive(deactivatedRole.getId()));

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSACTIVATE,
					roleName,
					"Role activated",
					KernelModuleControl.ID);
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void activateRole_success_WithId() throws Exception {
		String roleName = "RoleNotActive";
		boolean isActive = false;
		boolean isSystemRole = false;
		
		Integer id = null;
		try {
			KernelRole deactivatedRole = createKernelRoleInDb(roleName, isActive, isSystemRole, false);
			id = deactivatedRole.getId();
			assertFalse("Role must be inactive", kernelRoleLogic.isKernelRoleActive(id));
			kernelRoleLogic.activateRole(id, false);
			assertTrue("Role must be active", kernelRoleLogic.isKernelRoleActive(id));

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSACTIVATE,
					roleName,
					"Role activated",
					KernelModuleControl.ID);
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void deactivateRole_RoleMissing() throws Exception {
		KernelRole role = null;
		try {
			kernelRoleLogic.deactivateRole(role, false);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_MISSING_PARAMTER_KERNEL_ROLE_ROLE_ID, e.getMessage());
		}
	}

	@Test
	public void deactivateRole_RoleDoesNotExist() {
		KernelRole role = new KernelRole();
		role.setRole("RoleDoesNotExist");
		try {
			kernelRoleLogic.deactivateRole(role, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_DOES_NOT_EXIST, e.getErrorCode());
			assertEquals("Wrong error message", "Role does not exist: RoleDoesNotExist", e.getMessage());
		}
	}

	@Test
	public void deactivateRole_RoleAlreadyInactive() throws Exception {
		Integer id = null;
		try {
			KernelRole roleNotAssignedAndDeactive = createKernelRoleInDb("RoleNotAssignedAndDeactive", false, false, false);
			id = roleNotAssignedAndDeactive.getId();
			assertFalse("Role must be inactive", kernelRoleLogic.isKernelRoleActive(id));
			kernelRoleLogic.deactivateRole(roleNotAssignedAndDeactive, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE, e.getErrorCode());
			assertEquals("Wrong error message", "Role is already deactivated: RoleNotAssignedAndDeactive", e.getMessage());
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void deactivateRole_RoleIsAssigned() throws Exception {
		int roleId = 0;
		KernelX509Certificate assignedCert = null;
		try {
			KernelRole roleAssigned = createKernelRoleInDb("RoleIsAssigned", true, false, false);
			roleId = roleAssigned.getId();
			assertTrue("Role must be active", kernelRoleLogic.isKernelRoleActive(roleId));
			assignedCert = createKernelX509CertificateFromFile("ssms-superadmin.crt",
					"ssms-superadmin.p12");
			assignToRole(assignedCert, roleId);
			
			kernelRoleLogic.deactivateRole(roleAssigned, false);
			fail("Exception expected");
		} catch (RolePermissionLogicException e) {
			assertEquals("Wrong errorCode", RolePermissionErrorCode.ROLE_ASSIGNED, e.getErrorCode());
			assertEquals("Wrong error message", "Role is assigned to certificate(s): RoleIsAssigned", e.getMessage());
		} finally {
			removeCert(assignedCert);
			if (roleId != 0) {
				removeAddedSystemRole(roleId);
			}
		}
	}

	@Test
	public void deactivateRole_success() throws Exception {
		String roleName = "RoleActive";
		Boolean isActive = true;
		Boolean isSystemRole = false;

		Integer id = null;
		try {
			KernelRole activateRole = createKernelRoleInDb(roleName, isActive, isSystemRole, false);
			id = activateRole.getId();
			assertTrue("Role must be active", kernelRoleLogic.isKernelRoleActive(id));
			kernelRoleLogic.deactivateRole(activateRole, false);
			assertFalse("Role must be inactive", kernelRoleLogic.isKernelRoleActive(id));

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSDEACTIVATE,
					roleName,
					"Role deactivated",
					KernelModuleControl.ID);
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void deactivateRole_success_WithId() throws Exception {
		String roleName = "RoleActive";
		Boolean isActive = true;
		Boolean isSystemRole = false;
		
		Integer id = null;
		try {
			KernelRole activateRole = createKernelRoleInDb(roleName, isActive, isSystemRole, false);
			id = activateRole.getId();
			assertTrue("Role must be active", kernelRoleLogic.isKernelRoleActive(id));
			kernelRoleLogic.deactivateRole(id, false);
			assertFalse("Role must be inactive", kernelRoleLogic.isKernelRoleActive(id));

			AuditingTestUtils.verifyAudit(em,
					KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSDEACTIVATE,
					roleName,
					"Role deactivated",
					KernelModuleControl.ID);
		} finally {
			if (id != null) {
				removeAddedRole(id);
			}
		}
	}

	@Test
	public void getKernelRoleById_IdIsZero() throws Exception {
		KernelRole kernelRole = kernelRoleLogic.getKernelRoleById(0);
		assertNull("kernelRole must be null", kernelRole);
	}

	@Test
	public void getKernelRoleById_IdIsNegative() throws Exception {
		KernelRole kernelRole = kernelRoleLogic.getKernelRoleById(-1);
		assertNull("kernelRole must be null", kernelRole);
	}

	@Test
	public void getKernelRoleById_success() throws Exception {
		KernelRole kernelRole = kernelRoleLogic.getKernelRoleById(1);
		
		// SuperAdmin is kernelRole with id=1
		KernelRole superAdmin = getKernelRoleByName(KernelRoles.SUPER_ADMIN, true, true);
		validateKernelRole(kernelRole, superAdmin.getRole(), superAdmin.isActive(), superAdmin.isSystemRole(), superAdmin.isAccessToAllUsers());
	}

	/**when name is null, all roles will be returned.
	 * @throws Exception
	 */
	@Test
	public void getKernelRolesByName_NameIsNull() {
		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName(null);
		assertEquals("Wrong size", DEFAULT_ROLE_COUNT, kernelRoles.size());
	}

	@Test
	public void getKernelRolesByName_NameIsEmpty() {
		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("");
		assertTrue("kernelRoles must be empoty", kernelRoles.isEmpty());
	}

	@Test
	public void getKernelRolesByName_RoleNameDoesNotExist() {
		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("UnknownRoleName");
		assertEquals("Wrong size", 0, kernelRoles.size());
	}

	@Test
	public void getKernelRolesByName_success() {
		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("ADMIN");
		assertEquals("Wrong size", 1, kernelRoles.size());
		KernelRole admin = getKernelRoleByName(KernelRoles.ADMIN, true, true);
		validateKernelRole(kernelRoles.get(0), admin.getRole(), admin.isActive(), admin.isSystemRole(), admin.isAccessToAllUsers());
	}

	/**When roleName is similar to a SearchFilter (in this case 2 roles with *ADMIN* exist), the string is not used as filter.
	 * The search will be done with the string, and therefore no kernelRole should be returned.
	 * @throws Exception
	 */
	@Test
	public void getKernelRolesByName_success_Filter() {
		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName("*ADMIN*");
		assertTrue("kernelRoles must be empoty", kernelRoles.isEmpty());
	}

	/**when name is null, -1 will be returned.
	 * @throws Exception
	 */
	@Test
	public void getRoleIDByName_NameIsNull() {
		int id = kernelRoleLogic.getRoleIDByName(null, false, false);
		assertEquals("Wrong return value", -1, id);
	}

	@Test
	public void getRoleIDByName_NameIsEmpty() {
		int id = kernelRoleLogic.getRoleIDByName("", false, false);
		assertEquals("Wrong return value", -1, id);
	}

	@Test
	public void getRoleIDByName_RoleNameDoesNotExist() {
		int id = kernelRoleLogic.getRoleIDByName("UnknownRoleName", false, false);
		assertEquals("Wrong return value", -1, id);
	}

	@Test
	public void getRoleIDByName_success() {
		String roleName = "ADMIN";
		int expectedId = 2;
		KernelRole admin = getKernelRoleByName(roleName, true, true);
		assertEquals("Wrong return value", expectedId, admin.getId());

		int id = kernelRoleLogic.getRoleIDByName(roleName, true, true);
		assertEquals("Wrong id", expectedId, id);
	}

	@Test
	public void getRoleIDByName_success_ParameterAreNull() {
		String roleName = "ADMIN";
		int expectedId = 2;
		KernelRole admin = getKernelRoleByName(roleName, null, null);
		assertEquals("Wrong return value", expectedId, admin.getId());

		int id = kernelRoleLogic.getRoleIDByName(roleName, true, true);
		assertEquals("Wrong id", expectedId, id);
	}

	@Test
	public void getRoleIDByName_success_ParamaterDoNotMatch() {
		String roleName = "ADMIN";
		int expectedId = 2;
		KernelRole admin = getKernelRoleByName(roleName, true, true);
		assertEquals("Wrong return value", expectedId, admin.getId());

		int id = kernelRoleLogic.getRoleIDByName(roleName, false, false); // role ADMIN has true,true !!!
		assertEquals("Wrong return value", -1, id);
	}

	/**When roleName is similar to a SearchFilter (in this case 2 roles with *ADMIN* exist), the string is not used as filter.
	 * The search will be done with the string, and therefore no kernelRole should be returned.
	 * @throws Exception
	 */
	@Test
	public void getRoleIDByName_success_Filter() {
		int id =  kernelRoleLogic.getRoleIDByName("*ADMIN*", true, true);
		assertEquals("Wrong return value", -1, id);
	}

	@Test
	public void getSystemKernelRoles() throws Exception {
		String systemRoleName = "newSystemRole";
		KernelRole role = null;
		try {
			List<KernelRole> systemRoles = kernelRoleLogic.getSystemKernelRoles();
			assertEquals("Wrong size", DEFAULT_ROLE_COUNT, systemRoles.size());
			for (KernelRole kernelRole : systemRoles) {
				String name = kernelRole.getRole();
				if (!KernelRoles.SUPER_ADMIN.equals(name) && !KernelRoles.ADMIN.equals(name)
						&& !KernelRoles.REVIEWER.equals(name) && !KernelRoles.HELPDESK.equals(name)) {
					fail("Unexpected roleName " + name);
				}
			}
			// add 2 roles: one systemRole and one other
			KernelRole systemRole = createKernelRoleInDb(systemRoleName, true, true, false);
			String roleName = "newRole";
			role = createKernelRoleInDb(roleName, true, false, false);

			systemRoles = kernelRoleLogic.getSystemKernelRoles();
			assertEquals("Wrong size", DEFAULT_ROLE_COUNT + 1, systemRoles.size());
			for (KernelRole kernelRole : systemRoles) {
				String name = kernelRole.getRole();
				if (!KernelRoles.SUPER_ADMIN.equals(name) && !KernelRoles.ADMIN.equals(name)
						&& !KernelRoles.REVIEWER.equals(name) && !KernelRoles.HELPDESK.equals(name)
						&& !systemRole.getRole().equals(name)) {
					fail("Unexpected roleName " + name);
				}
			} 
		} finally {
			removeAddedSystemRole(systemRoleName);
			if (role != null) {
				removeAddedRole(role.getId());
			}
		}
	}

	@Test
	public void getActiveKernelRoles() throws Exception {
		int idActiveRole = 0;
		int idInActiveRole = 0;
		try {
			List<KernelRole> systemRoles = kernelRoleLogic.getActiveKernelRoles();
			assertEquals("Wrong size", DEFAULT_ROLE_COUNT, systemRoles.size());
			for (KernelRole kernelRole : systemRoles) {
				String name = kernelRole.getRole();
				if (!KernelRoles.SUPER_ADMIN.equals(name) && !KernelRoles.ADMIN.equals(name)
						&& !KernelRoles.REVIEWER.equals(name) && !KernelRoles.HELPDESK.equals(name)) {
					fail("Unexpected roleName " + name);
				}
			}
			// add 2 roles: one active role and one inactive
			String activeRoleName = "newActiveRole";
			KernelRole activeRole = createKernelRoleInDb(activeRoleName, true, false, false);
			idActiveRole = activeRole.getId();
			String inactiveRoleName = "newInactiveRole";
			KernelRole inactiveRole = createKernelRoleInDb(inactiveRoleName, false, false, false);
			idInActiveRole = inactiveRole.getId();

			systemRoles = kernelRoleLogic.getActiveKernelRoles();
			assertEquals("Wrong size", DEFAULT_ROLE_COUNT + 1, systemRoles.size());
			for (KernelRole kernelRole : systemRoles) {
				String name = kernelRole.getRole();
				if (!KernelRoles.SUPER_ADMIN.equals(name) && !KernelRoles.ADMIN.equals(name)
						&& !KernelRoles.REVIEWER.equals(name) && !KernelRoles.HELPDESK.equals(name)
						&& !activeRole.getRole().equals(name)) {
					fail("Unexpected roleName " + name);
				}
			} 
		} finally {
			if (idActiveRole != 0) {
				removeAddedRole(idActiveRole, DEFAULT_ROLE_COUNT + 1);
			}
			if (idInActiveRole != 0) {
				removeAddedRole(idInActiveRole);
			}
		}
	}

	@Test
	public void isKernelRoleActive_IdNull() {
		try {
			kernelRoleLogic.isKernelRoleActive(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", KernelRoleLogic.MSG_ROLE_ID_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	/**Unknown IDs result in a returned 'false'
	 * @throws Exception
	 */
	@Test
	public void isKernelRoleActive_IdUnknown() {
		boolean isActive = kernelRoleLogic.isKernelRoleActive(99999999);
		assertFalse("wrong boolean value", isActive);
	}

	@Test
	public void isKernelRoleActive() throws Exception {
		// SuperAdmin is kernelRole with id=1
		KernelRole superAdmin = getKernelRoleByName(KernelRoles.SUPER_ADMIN, true, true);
		
		boolean isActive = kernelRoleLogic.isKernelRoleActive(superAdmin.getId());
		assertTrue("wrong boolean value", isActive);

		// add 2 roles: one active role and one inactive
		KernelRole activeRole = null;
		try {
			String activeRoleName = "newActiveRole";
			activeRole = createKernelRoleInDb(activeRoleName, true, false, false);
			isActive = kernelRoleLogic.isKernelRoleActive(activeRole.getId());
			assertTrue("wrong boolean value", isActive);
		} finally {
			removeAddedRole(activeRole.getId());
		}


		KernelRole inactiveRole = null;
		try {
			String inactiveRoleName = "newInactiveRole";
			inactiveRole = createKernelRoleInDb(inactiveRoleName, false, false, false);
			isActive = kernelRoleLogic.isKernelRoleActive(inactiveRole.getId());
			assertFalse("wrong boolean value", isActive);
		} finally {
			removeAddedRole(inactiveRole.getId());
		}
	}

	@Test
	public void isRoleAssigned_roleNotAssigned() throws Exception {
		String roleName = "roleName";
		int roleId = 0;
		try {
			kernelRoleLogic.addRole(roleName, true, false, false);
			roleId = kernelRoleLogic.getRoleIDByName(roleName, true, false);
			assertFalse(kernelRoleLogic.isRoleAssigned(roleId));
		} finally {
			if (roleId != 0) {
				removeAddedRole(roleId);
			}
		}
	}

	@Test
	public void isRoleAssigned_roleAssigned() throws Exception {
		String roleName = "roleName";
		KernelX509Certificate assignedCert = null;
		int roleId = 0;
		try {
			kernelRoleLogic.addRole(roleName, true, false, false);
			roleId = kernelRoleLogic.getRoleIDByName(roleName, true, false);
			assertFalse("Role must not be assigned", kernelRoleLogic.isRoleAssigned(roleId));
			assignedCert = createKernelX509CertificateFromFile("ssms-superadmin.crt",
					"ssms-superadmin.p12");
			assignToRole(assignedCert, roleId);
			assertTrue("Role must be assigned", kernelRoleLogic.isRoleAssigned(roleId));
		} finally {
			removeCert(assignedCert);
			if (roleId != 0) {
				removeAddedSystemRole(roleId);
			}
		}
	}

	private void removeCert(KernelX509Certificate cert) {
		if (cert != null) {
			em.getTransaction().begin();
			em.remove(cert);
			em.getTransaction().commit();
		}
	}	
	
	/**Creates a KernelRole in database.
	 * @param roleName
	 * @param isActive
	 * @param isSystemRole
	 * @return the stored created kernel role entity
	 * @throws Exception 
	 */
	private KernelRole createKernelRoleInDb(final String roleName, final boolean isActive, final boolean isSystemRole, final boolean isAccessToAllUsers) throws Exception {
		KernelRole role = new KernelRole();
		role.setActive(isActive);
		role.setRole(roleName);
		role.setSystemRole(isSystemRole);
		role.setAccessToAllUsers(isAccessToAllUsers);
		kernelRoleLogic.addRole(role.getRole(), role.isActive(), role.isSystemRole(), role.isAccessToAllUsers());

		KernelRole kernelRole = validateKernelRoleInDb(roleName, isActive, isSystemRole, isAccessToAllUsers);
		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSADD,
				roleName,
				String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s", roleName, isAccessToAllUsers, isSystemRole, isActive, tenantContext.getKsTenantId()),
				KernelModuleControl.ID);

		return kernelRole;
	}
	
	private KernelRole getKernelRoleByName(final String roleName, final Boolean isActive, final Boolean isSystemRole){
		List<KernelRole> resList = kernelRoleLogic.getKernelRoles(roleName, isActive, isSystemRole); 
		if(resList.isEmpty()==false) {
			KernelRole role = resList.get(0);
			return role;
		} else {
			throw new AssertionError("Role '"+roleName+"' not found");
		}		
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(final String certFilename,
			final String p12Filename) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf
				.generateCertificate(new FileInputStream(TESTDATA_FOLDER + certFilename));
		PKCS12 p12 = new PKCS12(new FileInputStream(TESTDATA_FOLDER + p12Filename));

		return KernelTestHelper.createKernelX509Certificate(certificate, p12, em, "name", null,
				CertificateProfiles.X509_SSL_CLIENT, CertificateStates.PRODUCED, false);
	}

	private void assignToRole(KernelX509Certificate kernelX509Certificate, final int roleId) {
		kernelX509Certificate.setRoleId(roleId);

		em.getTransaction().begin();
		em.persist(kernelX509Certificate);
		em.getTransaction().commit();
		assertTrue(kernelRoleLogic.isRoleAssigned(roleId));
	}

	private void validateKernelRole(KernelRole kernelRoleInDb, String roleName, boolean isActive, boolean isSystemRole,
			boolean accessToAllUsers) {
		assertEquals("Wrong roleName", roleName, kernelRoleInDb.getRole());
		assertEquals("Wrong isActive", isActive, kernelRoleInDb.isActive());
		assertEquals("Wrong isSystemRole", isSystemRole, kernelRoleInDb.isSystemRole());
		assertEquals("Wrong isAccessToAllUsers", accessToAllUsers, kernelRoleInDb.isAccessToAllUsers());
	}

	private KernelRole validateKernelRoleInDb(String roleName, boolean isActive, boolean isSystemRole,
			boolean accessToAllUsers) {
		KernelRole kernelRoleInDb = getKernelRoleByName(roleName);
		assertNotNull(kernelRoleInDb);
		assertEquals("Wrong roleName", roleName, kernelRoleInDb.getRole());
		assertEquals("Wrong isActive", isActive, kernelRoleInDb.isActive());
		assertEquals("Wrong isSystemRole", isSystemRole, kernelRoleInDb.isSystemRole());
		assertEquals("Wrong isAccessToAllUsers", accessToAllUsers, kernelRoleInDb.isAccessToAllUsers());
		return kernelRoleInDb;
	}

	private void validateRoleNames(List<String> roleNames, int expectedSize, String... specialRoleNames) {
		assertEquals("Wrong size", expectedSize, roleNames.size());

		for (String specialRoleName : specialRoleNames) {
			assertTrue("Does not contain added role "+ specialRoleName, roleNames.contains(specialRoleName));
		}

		assertTrue("Does not contain "+ KernelRoles.SUPER_ADMIN, roleNames.contains(KernelRoles.SUPER_ADMIN));
		assertTrue("Does not contain "+ KernelRoles.ADMIN, roleNames.contains(KernelRoles.ADMIN));
		assertTrue("Does not contain "+ KernelRoles.HELPDESK, roleNames.contains(KernelRoles.HELPDESK));
		assertTrue("Does not contain "+ KernelRoles.REVIEWER, roleNames.contains(KernelRoles.REVIEWER));
	}

	private KernelRole getKernelRoleByName(String roleName) {
		List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName(roleName);
		if (kernelRoles.size() == 1) {
			return kernelRoles.get(0);
		}
		return null;
	}

	private void removeAddedRole(int id) throws Exception {
		removeAddedRole(id, DEFAULT_ROLE_COUNT);
	}

	private void removeAddedRole(int id, int expectedRoleCount) throws Exception {
		KernelRole remove = kernelRoleLogic.getKernelRoleById(id);
		kernelRoleLogic.removeRole(remove);
		assertEquals("Wrong size", expectedRoleCount, kernelRoleLogic.getRoleNames().size());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSROLE, KernelAuditingAction.SSMSREMOVE,
				remove.getRole(),
				String.format("role name: %s, access to all users:%b, system role: %b, active: %b, tenantId: %s",
						remove.getRole(), remove.isAccessToAllUsers(), remove.isSystemRole(), remove.isActive(),
						tenantContext.getKsTenantId()),
				KernelModuleControl.ID);
	}

	private void removeAddedSystemRole(String newRoleName) {
		KernelRole kernelRoleInDb = getKernelRoleByName(newRoleName);
		if (kernelRoleInDb != null) {
			removeAddedSystemRole(kernelRoleInDb.getId());
		}
	}

	private void removeAddedSystemRole(int id) {
		em.getTransaction().begin();
		KernelRole roleToDelete = em.find(KernelRole.class, id);
		em.remove(roleToDelete);
		em.getTransaction().commit();
	}

}
