package com.kobil.ssms.kernel.logic.rolepermission;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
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
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

import static org.junit.Assert.*;

/**
 * @author Markus Alberstadt
 *
 */
@RunWith(Arquillian.class)
public abstract class RolePermissionLogicRemoveAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, TransactionMethodStackProducer.class, EntityTransactionInterceptor.class,
				KernelCommunicationLogic.class, RolePermissionLogic.class, KernelRolePermission.class,
				CommunicationManager.class, MembershipLogic.class, KernelNodeLogic.class, KernelConfigLogic.class,
				KernelRemoteLogic.class, LocalConfigProvider.class, ModuleManager.class, LicenceService.class,
				LicenceLogic.class, ServerLogic.class, PathProvider.class, KernelSettingsProducer.class,
				RolePermissionAssignment.class, AuthorizationRequirementsAnnouncer.class, KernelRoleLogic.class,
				KernelAuthorizationRequirements.class, KernelPermissions.class, InformationManager.class,
				UserSession.class, LocaleBean.class, RoleCertificateManager.class, KernelAuditingLogic.class,
				X509CertificateLogic.class, UserRoleMgtLogic.class, UserManager.class, SsmsAudit.class,
				ITTestAuditingLogic.class, UpdateLoginDate.class, TraceTestHandler.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				KernelTenantLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	private static final String ROLE_NEW1 = "roleNew1";

	private static final String ROLE_NEW2 = "roleNew2";

	@Inject
	private RolePermissionLogic rolePermissionLogic;

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	private EntityManager em;

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void removePermissions_removeSinglePermission_successful() throws RolePermissionLogicException {
		KernelRole roleNew1 = createKernelRole(ROLE_NEW1, true, false, false);

		List<KernelRolePermissionPK> addKRPList = new ArrayList<KernelRolePermissionPK>();
		addKRPList.add(new KernelRolePermissionPK(roleNew1.getId(), KernelPermissions.S_SSMS_VIEW));

		rolePermissionLogic.addRolePermissions(addKRPList);

		KernelRolePermission rpRN1_SVIEW = rolePermissionLogic.getKernelRolePermission(roleNew1.getId(),
				KernelPermissions.S_SSMS_VIEW);
		assertNotNull("roleNew1 could not be fetched from db", rpRN1_SVIEW);
		assertEquals(roleNew1.getId(), rpRN1_SVIEW.getId().getRoleID());
		assertEquals(KernelPermissions.S_SSMS_VIEW, rpRN1_SVIEW.getId().getPermission());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSADD,
				ROLE_NEW1,
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);

		List<KernelRolePermission> removeKRPs = new ArrayList<KernelRolePermission>();
		removeKRPs.add(rpRN1_SVIEW);

		rolePermissionLogic.removePermissions(removeKRPs, false);
		assertNull("Kernel Role Permission of roleNew1 still exists. Remove failed.",
				rolePermissionLogic.getKernelRolePermission(roleNew1.getId(), KernelPermissions.S_SSMS_VIEW));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				ROLE_NEW1,
				KernelPermissions.S_SSMS_VIEW,
				KernelModuleControl.ID);
	}

	@Test
	public void removePermissions_removeSinglePermission_permissionDoesNotExist() throws RolePermissionLogicException {
		KernelRole roleNew2 = createKernelRole(ROLE_NEW2, true, false, false);

		KernelRolePermissionPK kernelRolePermissionPK = new KernelRolePermissionPK(roleNew2.getId(),
				"NotExistingPermission");
		KernelRolePermission kernelRolePermission = new KernelRolePermission();
		kernelRolePermission.setId(kernelRolePermissionPK);

		List<KernelRolePermission> removeKRPs = new ArrayList<KernelRolePermission>();
		removeKRPs.add(kernelRolePermission);

		// Nothing must happen.
		rolePermissionLogic.removePermissions(removeKRPs, false);
	}

	@Test
	public void removePermissions_removeAllPermissions_successful() throws RolePermissionLogicException {
		// The system roles are created by default!
		List<KernelRolePermission> allToRemove = rolePermissionLogic.getKernelRolePermissions();

		Map<Integer, String> permissionsMap =
				rolePermissionLogic.getKernelRolePermissions().stream().collect(Collectors
				.groupingBy(kernelRolePermission -> kernelRolePermission.getId().getRoleID(),
						Collectors.mapping(p -> p.getId().getPermission(), Collectors.joining(", "))));

		assertFalse("Failed to fetch all currently existing KRPs.", allToRemove.isEmpty());

		rolePermissionLogic.removePermissions(allToRemove, false);

		List<KernelRolePermission> allKPRs = rolePermissionLogic.getKernelRolePermissions();
		assertTrue("KernelRolePermission table not empty. Test remove all failed.", allKPRs.isEmpty());

		List<KernelAuditing> auditings = AuditingTestUtils.getLastAuditsByModuleId(em, KernelModuleControl.ID, 4);

		AuditingTestUtils.verifyAuditDirectly(auditings.get(3),
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				KernelRoles.SUPER_ADMIN,
				permissionsMap.get(kernelRoleLogic.getRoleIDByName(KernelRoles.SUPER_ADMIN, true, true)),
				KernelModuleControl.ID);

		AuditingTestUtils.verifyAuditDirectly(auditings.get(2),
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				KernelRoles.ADMIN,
				permissionsMap.get(kernelRoleLogic.getRoleIDByName(KernelRoles.ADMIN, true, true)),
				KernelModuleControl.ID);

		AuditingTestUtils.verifyAuditDirectly(auditings.get(1),
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				KernelRoles.HELPDESK,
				permissionsMap.get(kernelRoleLogic.getRoleIDByName(KernelRoles.HELPDESK, true, true)),
				KernelModuleControl.ID);

		AuditingTestUtils.verifyAuditDirectly(auditings.get(0),
				KernelAuditingSubject.SSMSROLEPERMISSION, KernelAuditingAction.SSMSREMOVE,
				KernelRoles.REVIEWER,
				permissionsMap.get(kernelRoleLogic.getRoleIDByName(KernelRoles.REVIEWER, true, true)),
				KernelModuleControl.ID);
	}

	private KernelRole createKernelRole(final String roleName, final Boolean isActive, final Boolean isSystemRole,
			final Boolean isAccessToAllUsers) throws RolePermissionLogicException {

		KernelRole role = new KernelRole();
		role.setActive(isActive);
		role.setRole(roleName);
		role.setSystemRole(isSystemRole);
		role.setAccessToAllUsers(isAccessToAllUsers);

		kernelRoleLogic.addRole(role.getRole(), role.isActive(), role.isSystemRole(), isAccessToAllUsers);

		List<KernelRole> resList = kernelRoleLogic.getKernelRoles(roleName, isActive, isSystemRole);
		if (resList.size() >= 1) {
			return resList.get(0);
		} else {
			throw new RuntimeException("Failed to get role [roleName=" + roleName + "] from database!");
		}

	}
}
