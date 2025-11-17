package com.kobil.ssms.kernel.logic.group;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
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
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Tarana Desai / Joachim Frank
 *
 */

@RunWith(Arquillian.class)
public abstract class KernelUserGroupLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelGroupLogic.class, KernelNodeLogic.class,
				KernelUserGroupLogic.class, UserSession.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, TransactionLogic.class, RolePermissionLogic.class,
				KernelRoleLogic.class, InformationManager.class, UserPropertyLogic.class, LicenceLogic.class,
				UserRoleMgtLogic.class, UserManager.class, KernelCommunicationLogic.class, MembershipLogic.class,
				LocalConfigProvider.class, CommunicationManager.class, PathProvider.class, KernelRemoteLogic.class,
				ModuleManager.class, ServerLogic.class, LicenceService.class, KernelAuditingLogic.class,
				LocaleBean.class, SsmsAudit.class, ITTestAuditingLogic.class, UpdateLoginDate.class, TestTraceManager.class,
				TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				KernelTenantLogic.class, LocaleBean.class, SpanInformationLogicKernel.class, TenantContextMock.class,
				DefaultTenant.class, IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class,
				EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	KernelUserGroupLogic kernelUserGroupLogic;

	@Inject
	EntityManager em;

	@Inject
	KernelGroupLogic kernelGroupLogic;

	@Inject
	UserManager userManager;

	private static boolean firstTest = true;
	
	@BeforeClass
    public static void resetFirstTest() {
        firstTest = true;
    }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
		}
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
	public void isGroupAssignedToUser_GroupIdDoesNotExist() {
		int unknownGroupId = 999999;
		assertFalse(kernelUserGroupLogic.isGroupAssignedToUser(unknownGroupId));
		// Validation of audit data not needed here
	}
	
	@Test
	public void isGroupAssignedToUser() throws LogicLayerException, KernelUserException {

		String groupName = "isGroupAssignedToUser";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);

		assertFalse(kernelUserGroupLogic.isGroupAssignedToUser(groupId));

		kernelUserGroupLogic.assignGroupToUser(uid, groupId);

		assertTrue(kernelUserGroupLogic.isGroupAssignedToUser(groupId));
		// Validation of audit data not needed here
	}

	@Test
	public void assignGroupToUser_WithGroupId_UserDoesNotExist() {

		try {
			kernelUserGroupLogic.assignGroupToUser("userIdDoesNotExist", 0);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "User [userId: userIdDoesNotExist] is not found in database.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void assignGroupToUser_WithGroupId_GroupDoesNotExist() throws Exception {
		
		String userLoginId = "assignGroupToUser_WithGroupId_GroupDoesNotExist";
		String uid = addUserInDb(userLoginId);
		int notExistingGroupId = 0;

		try {
			kernelUserGroupLogic.assignGroupToUser(uid, notExistingGroupId);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "GroupID[" + notExistingGroupId + "] does not exist in database.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void assignGroupToUser_WithGroupId_UserIsAlreadyAssignedToGroup() throws Exception {

		String groupName = "assignGroupToUser_WithGroupId_UserIsAlreadyAssignedToGroup";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);
		kernelUserGroupLogic.assignGroupToUser(uid, groupId);
		assertEquals(groupId, kernelUserGroupLogic.getUserGroup(uid).getGroupId());

		try {
			kernelUserGroupLogic.assignGroupToUser(uid, groupId);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_ALREADY_ASSIGNED_TO_GROUP, e.getErrorCode());
			assertEquals("wrong message", "User [" + uid+ "] is already assigned to Group(s).", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void assignGroupToUser_WithGroupId() throws Exception {

		String groupName = "assignGroupToUser_WithGroupId";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);
		assertNull(kernelUserGroupLogic.getUserGroup(uid));

		kernelUserGroupLogic.assignGroupToUser(uid, groupId);

		assertEquals(groupId, kernelUserGroupLogic.getUserGroup(uid).getGroupId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName,
				String.format("Assigned user: %s", groupName),
				KernelModuleControl.ID);
	}

	@Test
	public void assignGroupToUser_WithGroupName_UserDoesNotExist() throws Exception {

		String groupName = "assignGroupToUser_WithGroupName_UserDoesNotExist";
		addGroupInDb(groupName);

		try {
			kernelUserGroupLogic.assignGroupToUser(groupName, "notExistingUser");
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "User [userId: notExistingUser] is not found in database.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void assignGroupToUser_WithGroupName_UserIsAlreadyAssignedToGroup() throws Exception {

		String groupName = "assignGroupToUser_WithGroupName_UserIsAlreadyAssignedToGroup";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);
		kernelUserGroupLogic.assignGroupToUser(uid, groupId);
		assertEquals(groupId, kernelUserGroupLogic.getUserGroup(uid).getGroupId());

		try {
			kernelUserGroupLogic.assignGroupToUser(groupName, userLoginId);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_ALREADY_ASSIGNED_TO_GROUP, e.getErrorCode());
			assertEquals("wrong message", "User [" + uid + "] is already assigned to Group(s).", e.getMessage());
		}
		// Validation of audit data not needed here
	}
	
	@Test
	public void assignGroupToUser_WithGroupName() throws LogicLayerException, KernelUserException {
		String groupName = "assignGroupToUser_WithGroupName";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);
		assertNull(kernelUserGroupLogic.getUserGroup(uid));

		kernelUserGroupLogic.assignGroupToUser(groupName, userLoginId);

		assertEquals(groupId, kernelUserGroupLogic.getUserGroup(uid).getGroupId());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName,
				String.format("Assigned user: %s", groupName),
				KernelModuleControl.ID);
	}

	@Test
	public void unassignGroupFromUser_UserDoesNotExist() throws Exception {
		try {
			kernelUserGroupLogic.unassignGroupFromUser("userDoesNotExist");
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "User [userId: userDoesNotExist] is not found in database.", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void unassignGroupFromUser_UserHasNoGroup() throws Exception {
		String userLoginId = "unassignGroupFromUser_UserHasNoGroup";
		addUserInDb(userLoginId);

		try {
			kernelUserGroupLogic.unassignGroupFromUser(userLoginId);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_ALREADY_UNASSIGNED_FROM_GROUP, e.getErrorCode());
			assertEquals("wrong message", "UserId [unassignGroupFromUser_UserHasNoGroup] is already unassigned from Group(s).", e.getMessage());
		}
		// Validation of audit data not needed here
	}
	
	@Test
	public void unassignGroupFromUser() throws Exception {
		
		String groupName = "unassignGroupFromUser";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);
		kernelUserGroupLogic.assignGroupToUser(uid, groupId);
		assertEquals(groupId, kernelUserGroupLogic.getUserGroup(uid).getGroupId());

		// Clear the EntityManager to wipe the 1st level cache
		em.clear();

		kernelUserGroupLogic.unassignGroupFromUser(userLoginId);

		assertNull(kernelUserGroupLogic.getUserGroup(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSUNASSIGN,
				groupName,
				String.format("Unassigned userId: %s", groupName),
				KernelModuleControl.ID);
	}
	
	@Test
	public void getGroupForUser_UserNotFound() throws Exception {
		
		try {
			kernelUserGroupLogic.getUserGroup("notExistingUserId");
			fail("Exception expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "User [userId: notExistingUserId] is not found in database.", e.getMessage());
		}
		// Validation of audit data not needed here
	}

	@Test
	public void getGroupForUser_UserHasNoGroup() throws LogicLayerException, KernelUserException {
		
		String userLoginId = "getGroupForUser_UserHasNoGroup";
		String uid = addUserInDb(userLoginId);

		assertNull(kernelUserGroupLogic.getUserGroup(uid));
		// Validation of audit data not needed here
	}

	@Test
	public void getGroupForUser() throws LogicLayerException, KernelUserException {
		
		String groupName = "getGroupForUser";
		String userLoginId = groupName;
		int groupId = addGroupInDb(groupName);
		String uid = addUserInDb(userLoginId);
		kernelUserGroupLogic.assignGroupToUser(uid, groupId);

		KernelGroup group = kernelUserGroupLogic.getUserGroup(uid);
		assertNotNull(group);
		assertEquals(groupId, group.getGroupId());
		assertEquals(groupName, group.getGroupName());

		// Validation of audit data not needed here
	}

	private String addUserInDb(String userLoginId) throws KernelUserException {
		String uid = userManager.addUser(userLoginId);
		assertNotNull(uid);
		return uid;
	}

	private int addGroupInDb(String groupName) throws LogicLayerException {
		int groupId = kernelGroupLogic.addGroup(groupName);
		assertTrue(groupId > 0);
		return groupId;
	}
}
