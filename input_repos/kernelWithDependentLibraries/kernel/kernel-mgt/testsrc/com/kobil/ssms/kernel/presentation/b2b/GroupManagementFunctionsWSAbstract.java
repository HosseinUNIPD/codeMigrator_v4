package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.xml.ws.Holder;

import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingBuffer;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.auditing.KernelMgtAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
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
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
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
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class GroupManagementFunctionsWSAbstract {
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelNodeLogic.class, UserSession.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class,
				RolePermissionLogic.class, KernelRoleLogic.class, InformationManager.class, LicenceLogic.class,
				UserRoleMgtLogic.class, UserManager.class, KernelConfigLogic.class, KernelAuditingLogic.class,
				KernelCommunicationLogic.class, MembershipLogic.class, KernelSettingsProducer.class,
				LocalConfigProvider.class, CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class,
				PathProvider.class, LicenceService.class, ServerLogic.class, KernelMgtAuditingLogic.class, 
				KernelAuditingBuffer.class,  KernelAuditingAssignment.class,
				UpdateLoginDate.class, KernelGroupLogic.class, KernelUserGroupLogic.class,
				TraceTestHandler.class, TestTraceManager.class, SpanInformationLogicKernel.class,
				UpdateLoginDate.class, KernelGroupLogic.class, KernelUserGroupLogic.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class, KernelTenantLogic.class,
				LocaleBean.class, TenantContextMock.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class };
	}

	private KernelManagementWs kernelManagementWs;

	@Inject
	private EntityManager em;

	@Inject
	private UserManager userManager;

	@Inject
	private KernelGroupLogic kernelGroupLogic;

	@Inject
	private KernelUserGroupLogic kernelUserGroupLogic;

	@Inject
	private TenantContext tenantContext;
	
	@Inject
	UserSession userSession;

	@Inject
	KernelRoleLogic kernelRoleLogic;

	private static boolean firstTest = true;

	private static final int operatorRoleId = 1;
	private static final String operatorName = "IT-test";
	
	 @BeforeClass
     public static void setupClass() {
         firstTest = true;
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
			
			userSession.setCommonName(operatorName);
			KernelRole sysRole = kernelRoleLogic.getKernelRoleById(operatorRoleId);
			userSession.setRole(sysRole);
		}

		kernelManagementWs = setupKernelManagementWs();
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
	public void getUsers_NoUsersInGroup() throws Exception {

		String groupName = "getUsers_NoUsersInGroup";
		addGroupToDatabase(groupName);
		
		String filter = "(groupName=" + groupName + ")";

		List<String> users = kernelManagementWs.getUsers(filter, null, null, null);
		assertNotNull(users);
		assertEquals(0, users.size());
	}

	@Test
	public void getUsers() throws Exception {

		String groupName = addGroupToDatabase("getUsers");
		String userLoginId1 = "getUsers1";
		String uid1 = addUserToDb(userLoginId1);
		String userLoginId2 = "getUsers2";
		String uid2 = addUserToDb(userLoginId2);
		String userLoginId_NotAssigned = "userLoginId_NotAssigned";
		String uid_NotAssigned = addUserToDb(userLoginId_NotAssigned);
		kernelManagementWs.assignGroupToUser(groupName, userLoginId1);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName, "Assigned user: " + userLoginId1, KernelModuleControl.ID, operatorName, operatorRoleId, null);

		kernelManagementWs.assignGroupToUser(groupName, userLoginId2);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName, "Assigned user: " + userLoginId2, KernelModuleControl.ID, operatorName, operatorRoleId, null);

		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid1).getGroupName());
		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid2).getGroupName());
		assertNull(groupName, kernelUserGroupLogic.getUserGroup(uid_NotAssigned));
		
		String filter = "(groupName=" + groupName + ")";

		List<String> users = kernelManagementWs.getUsers(filter, null, null, null);
		assertNotNull(users);
		assertEquals(2, users.size());
	}

	@Test
	public void addGroup() throws Exception {
		
		String groupName = "addGroup";
		validateGroupDoesNotExist(groupName, kernelManagementWs);

		kernelManagementWs.addGroup(groupName);

		KernelGroup kernelGroup = kernelGroupLogic.getGroup(groupName);
		validateGroupExists(groupName, kernelManagementWs);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD, groupName,
				String.format("Group id: %d, Group name: %s, Auto grouping: false, tenantId: %s", kernelGroup.getGroupId(), groupName, tenantContext.getKsTenantId()),
				KernelModuleControl.ID, operatorName, operatorRoleId, null);
	}

	@Test
	public void addGroup_GroupAlreadyExists() throws Exception {

		String groupName = addGroupToDatabase("addGroup_GroupAlreadyExists");
		
		// group already exists
		try {
			kernelManagementWs.addGroup(groupName);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.GROUP_ALREADY_EXIST, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot add group. ", e.getMessage());
		}
	}

	@Test
	public void modifyGroup_GroupNotFound() throws Exception {

		try {
			kernelManagementWs.modifyGroup("NotExistingGroup", "testGroup", false);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.GROUP_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot modify group. ", e.getMessage());
		}
	}

	@Test
	public void modifyGroup_GroupAlreadyExists() throws Exception {

		String groupName = addGroupToDatabase("modifyGroup_GroupAlreadyExists");
		String groupName1 = addGroupToDatabase("modifyGroup_GroupAlreadyExists_New");

		try {
			kernelManagementWs.modifyGroup(groupName, groupName1, false);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.GROUP_ALREADY_EXIST, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot modify group. ", e.getMessage());
		}
	}

	@Test
	public void modifyGroup_GroupNameNotStartWithAutoGroup() throws Exception {

		String groupName = addGroupToDatabase("modifyGroup_GroupNameNotStartWithAutoGroup");
		String newGroupName = "AUTO_GROUPxxx";
		
		try {
			kernelManagementWs.modifyGroup(groupName, newGroupName, false);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.GROUP_NAME_NOT_START_WITH_AUTO_GROUP, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot modify group. ", e.getMessage());
		}
	}

	@Test
	public void modifyGroup() throws Exception {

		String groupName = addGroupToDatabase("modifyGroup");
		String newGroupName = "modifyGroup_newGroupName";
		validateGroupDoesNotExist(newGroupName, kernelManagementWs);

		kernelManagementWs.modifyGroup(groupName, newGroupName, false);
		validateGroupExists(newGroupName, kernelManagementWs);
		validateGroupDoesNotExist(groupName, kernelManagementWs);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSMODIFY,
				groupName, String.format("groupName: new=%s, old=%s;  ", newGroupName, groupName),
				KernelModuleControl.ID, operatorName, operatorRoleId, null);
	}

	@Test
	public void assignGroupToUser_GroupNotFound() throws Exception {

		String userLoginId = "assignGroupToUser_GroupNotFound";
		userManager.addUser(userLoginId);

		try {
			kernelManagementWs.assignGroupToUser("notExistingGroup", userLoginId);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.GROUP_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot assign group to user. ", e.getMessage());
		}
	}

	@Test
	public void assignGroupToUser_UserNotFound() throws Exception {

		String groupName = addGroupToDatabase("assignGroupToUser_UserNotFound");

		try {
			kernelManagementWs.assignGroupToUser(groupName, "notExistingUser");
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot assign group to user. ", e.getMessage());
		}
	}

	@Test
	public void assignGroupToUser() throws Exception {

		String userLoginId = "userLoginId_assignGroupToUser";
		String uid = addUserToDb(userLoginId);
		String groupName = addGroupToDatabase("assignGroupToUser");
		assertNull(kernelUserGroupLogic.getUserGroup(uid));

		kernelManagementWs.assignGroupToUser(groupName, userLoginId);
		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid).getGroupName());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName, "Assigned user: " + userLoginId,	KernelModuleControl.ID, operatorName, operatorRoleId, null);
	}
	
	@Test
	public void assignGroupToUser_UserAlreadyAssignedToGroup() throws Exception {
		
		String userLoginId = "userLoginId_assignGroupToUser_UserAlreadyAssignedToGroup";
		String uid = addUserToDb(userLoginId);
		String groupName = addGroupToDatabase("assignGroupToUser_UserAlreadyAssignedToGroup");
		kernelManagementWs.assignGroupToUser(groupName, userLoginId);
		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid).getGroupName());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName, "Assigned user: " + userLoginId,	KernelModuleControl.ID, operatorName, operatorRoleId, null);

		try {
			kernelManagementWs.assignGroupToUser(groupName, userLoginId);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.USER_ALREADY_ASSIGNED_TO_GROUP, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot assign group to user. ", e.getMessage());
		}
	}

	@Test
	public void unassignGroupFromUser_UserNotFound() throws Exception {

		String userLoginId = "unassignGroupFromUser_UserNotFound";

		try {
			kernelManagementWs.unassignGroupFromUser(userLoginId);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot unassign user from group. ", e.getMessage());
		}
	}

	@Test
	public void unassignGroupFromUser_UserIsNotAssigned() throws Exception {

		String userLoginId = "unassignGroupFromUser_UserIsNotAssigned";
		addUserToDb(userLoginId);

		try {
			kernelManagementWs.unassignGroupFromUser(userLoginId);
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.USER_ALREADY_UNASSIGNED_FROM_GROUP, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot unassign user from group. ", e.getMessage());
		}
	}
	
	@Test
	public void unassignGroupFromUser() throws Exception {
		
		String userLoginId = "unassignGroupFromUser";
		String uid = addUserToDb(userLoginId);
		String groupName = addGroupToDatabase("unassignGroupFromUser_grpName");
		kernelManagementWs.assignGroupToUser(groupName, userLoginId);
		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid).getGroupName());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName, "Assigned user: " + userLoginId, KernelModuleControl.ID, operatorName, operatorRoleId, null);

		// Clear the EntityManager to wipe the 1st level cache
		em.clear();
		kernelManagementWs.unassignGroupFromUser(userLoginId);
		
		assertNull(kernelUserGroupLogic.getUserGroup(uid));

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSUNASSIGN,
				groupName, "Unassigned userId: " + userLoginId, KernelModuleControl.ID, operatorName, operatorRoleId, null);
	}

	@Test
	public void removeGroup_GroupNotFound() throws Exception {

		try {
			kernelManagementWs.removeGroup("notExistingGroup"); 
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.GROUP_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot remove group. ", e.getMessage());
		}
	}

	@Test
	public void removeGroup_DeletionProhibited() throws Exception {

		// TODO F was not able to fake/mock KernelGroupLogic.groupDeletionVetos

//		String userLoginId = "removeGroup_DeletionProhibited";
//		String uid = addUserToDb(userLoginId);
//		String groupName = addGroupToDatabase("removeGroup_DeletionProhibited_grpName");
//		kernelManagementWs.assignGroupToUser(groupName, userLoginId);
//		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid).getGroupName());
//		
//		try {
//			kernelManagementWs.removeGroup(groupName); 
//			fail("Exception expected.");
//		} catch (KernelManagementWSFault e) {
//			assertEquals(KernelManagementWs.ErrorCodes.GENERAL_ERROR, e.getErrorCode());
//			assertEquals("wrong message", "Error, cannot remove group. ", e.getMessage());
//		}
	}

	@Test
	public void removeGroup() throws Exception {

		String groupName = addGroupToDatabase("removeGroup");
		validateGroupExists(groupName, kernelManagementWs);
		
		kernelManagementWs.removeGroup(groupName);

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSREMOVE,
				groupName, KernelModuleControl.ID, operatorName, operatorRoleId, null);

		validateGroupDoesNotExist(groupName, kernelManagementWs);
	}

	@Test
	public void getUserGroup_UserNotFound() throws Exception {

		try {
			kernelManagementWs.getUserGroup("notExistingUser"); 
			fail("Exception expected.");
		} catch (KernelManagementWSFault e) {
			assertEquals(KernelManagementWs.ErrorCodes.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Error, cannot get group of user [userId: notExistingUser].", e.getMessage());
		}	
	}

	@Test
	public void getUserGroup_UserNotAssignedToGroup() throws Exception {

		String userLoginId = "getUserGroup_UserNotAssignedToGroup";
		addUserToDb(userLoginId);

		String groupName = kernelManagementWs.getUserGroup(userLoginId);
		assertNull(groupName);		
	}

	@Test
	public void getUserGroup() throws Exception {

		String userLoginId = "getUserGroup";
		String uid = addUserToDb(userLoginId);
		String groupName = addGroupToDatabase("getUserGroup_grp");
		kernelManagementWs.assignGroupToUser(groupName, userLoginId);
		assertEquals(groupName, kernelUserGroupLogic.getUserGroup(uid).getGroupName());

		AuditingTestUtils.verifyAudit(em, KernelAuditingSubject.SSMSUSERGROUP, KernelAuditingAction.SSMSASSIGN,
				groupName, "Assigned user: " + userLoginId,	KernelModuleControl.ID, operatorName, operatorRoleId, null);

		String resolvedGroupName = kernelManagementWs.getUserGroup(userLoginId);
		assertEquals(groupName, resolvedGroupName);		
	}

	@Test
	public void getGroups_GroupDoesNotExist() throws Exception {

		List<String> groups = kernelManagementWs.getGroups("(groupName=NotExistingGroup)", null, null, null);

		assertNotNull(groups);
		assertEquals(0, groups.size());		
	}

	@Test
	public void getGroups_GroupExist() throws Exception {

		String groupName = addGroupToDatabase("getGroups_GroupExist");

		List<String> groups = kernelManagementWs.getGroups("(groupName=" + groupName + ")", null, null, null);
		assertNotNull(groups);
		assertEquals(1, groups.size());
		assertEquals(groupName, groups.get(0));	
	}

	@Test
	public void getGroups_SeveralGroupsExist() throws Exception {
		
		// Insert some groups
		String groupName1 = addGroupToDatabase("getGroup_SeveralGroupsExist1");
		String groupName2 = addGroupToDatabase("getGroup_SeveralGroupsExist2");
		String groupName3 = addGroupToDatabase("getGroup_SeveralGroupsExist3");
		List<String> groupNames = Arrays.asList(groupName1, groupName2, groupName3);

		List<String> groupNamesInDb = kernelManagementWs.getGroups("(groupName=getGroup_SeveralGroupsExist*)", null, null, null);
		assertNotNull(groupNamesInDb);
		assertEquals(3, groupNamesInDb.size());
		for (String groupName : groupNames) {
			if (groupNamesInDb.contains(groupName) == false) {
				fail("Invalid groupName: " + groupName);
			}
		}
	}

	@Test
	public void getGroups_Range() throws Exception {
		
		// Insert some groups
		String groupName1 = addGroupToDatabase("getGroups_Range1");
		String groupName2 = addGroupToDatabase("getGroups_Range2");
		String groupName3 = addGroupToDatabase("getGroups_Range3");

		List<String> groupNamesInDb = kernelManagementWs.getGroups("(groupName=getGroups_Range*)", null, null, null);
		assertNotNull(groupNamesInDb);
		assertEquals(3, groupNamesInDb.size());

		RangeInput rangeInput = new RangeInput(0, 2);
		Holder<Pagination> paginationHolder = new Holder<Pagination>();
		
		groupNamesInDb = kernelManagementWs.getGroups("(groupName=getGroups_Range*)", rangeInput, null, paginationHolder);
		assertNotNull(groupNamesInDb);
		assertEquals(rangeInput.getLimit().intValue(), groupNamesInDb.size());
		
		assertEquals("Wrong groupName", groupName1, groupNamesInDb.get(0));
		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getRange());
		assertTrue(paginationHolder.value.getRange().getLimit() == rangeInput.getLimit());
		assertTrue(paginationHolder.value.getRange().getFrom() == rangeInput.getFrom());
		
		OrderInput orderInput = new OrderInput("groupName", false);
		groupNamesInDb = kernelManagementWs.getGroups("(groupName=getGroups_Range*)", rangeInput, orderInput, paginationHolder);
		assertNotNull(groupNamesInDb);
		assertEquals(rangeInput.getLimit().intValue(), groupNamesInDb.size());
		assertEquals("Wrong groupName", groupName3, groupNamesInDb.get(0));
		
		assertNotNull(paginationHolder.value);
		assertNotNull(paginationHolder.value.getOrder());
		assertTrue(paginationHolder.value.getOrder().getField() == orderInput.getField());
		assertTrue(paginationHolder.value.getOrder().isAscending() == orderInput.isAscending());
	}
	
	private KernelManagementWs setupKernelManagementWs() throws Exception {
		KernelManagementWs kernelManagementWs = new KernelManagementWs();
		kernelManagementWs.userManager = userManager;
		kernelManagementWs.kernelGroupLogic = kernelGroupLogic;
		kernelManagementWs.kernelUserGroupLogic = kernelUserGroupLogic;
		kernelManagementWs.userSession = userSession;
		
		// JF does not know, why this is needed. If not used, constructor of JPAFilterColumnInfo receives KernelGroup_.groupName as null ???!!!
		em.getTransaction().begin();
		Map<String, JPAFilterColumnInfo> allowedGroupFilters = new HashMap<String, JPAFilterColumnInfo>();
		allowedGroupFilters.put("groupName", new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING));
		kernelManagementWs.allowedGroupFilters = allowedGroupFilters;
		em.getTransaction().commit();

		em.getTransaction().begin();
		Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<String, JPAFilterColumnInfo>();
		allowedFilters.put("userID", new JPAFilterColumnInfo(KernelUser_.userLoginId, FilterType.STRING));
		allowedFilters.put("groupName", new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING));
		kernelManagementWs.allowedFilters = allowedFilters;
		em.getTransaction().commit();

		return kernelManagementWs;
	}

	private void validateGroupDoesNotExist(String groupName, KernelManagementWs kernelManagementWs) throws KernelManagementWSFault {
		List<String> groups = kernelManagementWs.getGroups("(groupName=" + groupName + ")", null, null, null);
		assertNotNull(groups);
		assertEquals(0, groups.size());
	}

	private void validateGroupExists(String groupName, KernelManagementWs kernelManagementWs) throws KernelManagementWSFault {
		List<String> groups = kernelManagementWs.getGroups("(groupName=" + groupName + ")", null, null, null);
		assertNotNull(groups);
		assertEquals(1, groups.size());
		assertEquals(groupName, groups.get(0));
	}

	private String addGroupToDatabase(String groupName) throws KernelManagementWSFault, LogicLayerException {
		kernelManagementWs.addGroup(groupName);
		validateGroupExists(groupName, kernelManagementWs);

		KernelGroup kernelGroup = kernelGroupLogic.getGroup(groupName);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD,
				groupName,
				String.format("Group id: %d, Group name: %s, Auto grouping: false, tenantId: %s", kernelGroup.getGroupId(), groupName, tenantContext.getKsTenantId()),
				KernelModuleControl.ID, operatorName, operatorRoleId, null);

		return groupName;
	}

	private String addUserToDb(String userLoginId) throws KernelUserException {
		String uid = userManager.addUser(userLoginId);
		assertNotNull(uid);
		return uid;
	}
}
