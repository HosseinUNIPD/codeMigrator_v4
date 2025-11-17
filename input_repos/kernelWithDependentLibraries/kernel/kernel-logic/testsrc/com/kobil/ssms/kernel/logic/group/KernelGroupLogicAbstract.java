package com.kobil.ssms.kernel.logic.group;

import com.kobil.ssms.kernel.entity.*;
import com.kobil.ssms.kernel.logic.auditing.*;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.*;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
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
import com.kobil.ssms.kernel.logic.permission.*;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;

import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;

import static org.junit.Assert.*;

/**
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class KernelGroupLogicAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelSettingsProducer.class, KernelConfigLogic.class,
				EntityManagerProducerTest.class, EntityTransactionInterceptor.class,
				TransactionMethodStackProducer.class, KernelGroupLogic.class, GroupDeletionVeto.class,
				KernelNodeLogic.class, UserSession.class, RoleCertificateManager.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, TransactionLogic.class, RolePermissionLogic.class,
				KernelRoleLogic.class, InformationManager.class, UserPropertyLogic.class, LicenceLogic.class,
				UserRoleMgtLogic.class, UserManager.class, KernelCommunicationLogicFake.class, MembershipLogic.class,
				LocalConfigProvider.class, CommunicationManager.class, PathProvider.class, KernelRemoteLogic.class,
				ModuleManager.class, ServerLogic.class, LicenceService.class, KernelAuditingLogic.class,
				LocaleBean.class, KernelSettingsProducer.class, SsmsAudit.class, ITTestAuditingLogic.class,
				UpdateLoginDate.class, KernelUserGroupLogic.class, TestTraceManager.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelCVCertificateLogic.class,
				KernelTenantLogic.class, LocaleBean.class, SpanInformationLogicKernel.class, TenantContextMock.class,
				DefaultTenant.class, IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class,
				EventRequestLogic.class, IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class,
				TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	KernelGroupLogic kernelGroupLogic;

	@Inject
	KernelUserGroupLogic kernelUserGroupLogic;
	
	@Inject
	UserManager userManager;
	
	@Inject
	TenantContext tenantContext;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	EntityManager em;

	private static boolean firstTest = true;
	
	@BeforeClass
	public static void resetFirstTest() {
		firstTest = true;
	}
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
			SettingsProducer.setMgtRunning(true);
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
	public void autoGrouping() throws LogicLayerException, KernelUserException {
		int noOfUsers = 100;
		int noOfUserGroups = 10;
		String prefixUsername = "userAutoGrouping_";
		
		String[] userIds = new String[noOfUsers];
		for(int cnt = 0; cnt < noOfUsers; cnt++) {
			userIds[cnt] = userManager.addUser(prefixUsername + cnt);
		}
		List<String> notAssignedUser = kernelGroupLogic.getUsersNotAssignedToAnyGroup();
		assertEquals(noOfUsers, notAssignedUser.size());

		// assign 10 users
		em.getTransaction().begin();
		for(int cnt = 0; cnt < noOfUserGroups; cnt++) {
			KernelGroup group = new KernelGroup();
			group.setGroupName("autoGrouping_" + cnt);
			em.persist(group);

			KernelUserGroupPK pk = new KernelUserGroupPK();
			pk.setGroupId(group.getGroupId());
			pk.setUid(userIds[cnt]);
			KernelUserGroup usergroup = new KernelUserGroup(pk);
			em.persist(usergroup);
		}
		em.getTransaction().commit();
		notAssignedUser = kernelGroupLogic.getUsersNotAssignedToAnyGroup();
		assertEquals(90, notAssignedUser.size());

		/**
		 * assign all unassigned users
		 */
		kernelGroupLogic.autoGrouping();
		
		notAssignedUser = kernelGroupLogic.getUsersNotAssignedToAnyGroup();
		assertEquals(0, notAssignedUser.size());

		// a group AUTO_GROUP_1 was created
		// validate their members

		String groupName = "AUTO_GROUP_1";

		KernelGroup groupInDb = kernelGroupLogic.getGroup(groupName);
		int groupIdAutoGroup = groupInDb.getGroupId();
		compareNoOfUserAssignedToGroup(groupIdAutoGroup, 90);


		/**
		 * because all users are assigned to groups, a call to autoGrouping must fail
		 */
		AutoGroupingState state = kernelGroupLogic.autoGrouping();
		assertEquals("wrong result state", AutoGroupingState.USER_ALREADY_ASSIGNED_TO_GROUP, state);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD,
				groupName,
				String.format("Group id: %s, Group name: %s, Auto grouping: true, tenantId: %s", groupInDb.getGroupId(), groupName, tenantContext.getKsTenantId()),
				KernelModuleControl.ID);

		// Add some more Users
		int noOfNewUsers = 50;
		for(int cnt = noOfUsers; cnt < noOfUsers + noOfNewUsers; cnt++) {
			userManager.addUser(prefixUsername + cnt);
		}
		
		notAssignedUser = kernelGroupLogic.getUsersNotAssignedToAnyGroup();
		assertEquals(noOfNewUsers, notAssignedUser.size());
		
		kernelGroupLogic.autoGrouping();

		notAssignedUser = kernelGroupLogic.getUsersNotAssignedToAnyGroup();
		assertEquals(0, notAssignedUser.size());

		// a group AUTO_GROUP_2 was created
		// validate their members
		groupName = "AUTO_GROUP_2";
		groupInDb = kernelGroupLogic.getGroup(groupName);
		groupIdAutoGroup = groupInDb.getGroupId();
		compareNoOfUserAssignedToGroup(groupIdAutoGroup, noOfNewUsers);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD,
				groupName,
				String.format("Group id: %s, Group name: %s, Auto grouping: true, tenantId: %s", groupIdAutoGroup, groupName, tenantContext.getKsTenantId()),
				KernelModuleControl.ID);
	}
	
	@Test
	public void getGroup() throws LogicLayerException, KernelUserException {

		/**
		 * Group does not exist in SSMS Database.
		 */
		KernelGroup groupInDb = kernelGroupLogic.getGroup("notExistingGroup");
		assertNull(groupInDb);

		/**
		 * success
		 */
		String groupName1 = "getGroup1";
		String groupName2 = "getGroup2";
		int groupId1 = kernelGroupLogic.addGroup(groupName1);
		int groupId2 = kernelGroupLogic.addGroup(groupName2);

		groupInDb = kernelGroupLogic.getGroup(groupName1); // get via GroupName
		validateKernelGroup(groupInDb, groupName1, groupId1);
		groupInDb = kernelGroupLogic.getGroup(groupId1); // get via GroupId
		validateKernelGroup(groupInDb, groupName1, groupId1);
		
		groupInDb = kernelGroupLogic.getGroup(groupName2);
		validateKernelGroup(groupInDb, groupName2, groupId2);
		groupInDb = kernelGroupLogic.getGroup(groupInDb.getGroupId());
		validateKernelGroup(groupInDb, groupName2, groupId2);

		// Validation of audit data not needed here
	}
	
	/**Note: This method is not useful for performance measurement, because the method adds the users, so the users come from cache!
	 * Note2: For performance measurement I added the users, then changed this class to not setup new database tables and just called kernelGroupLogic.getGroup(GroupWithManyMembers).
	 * @throws Exception
	 */
	@Test
	public void getGroup_ManyGroupMembers() throws Exception {
		
		String Group1 = "group 1";
		String Group2 = "group 2";
		String Group3 = "group 3";
		String Group4 = "group 4";
		String GroupWithManyMembers = "GroupWithManyMembers";

		kernelGroupLogic.addGroup(Group1);
		kernelGroupLogic.addGroup(Group2);
		kernelGroupLogic.addGroup(Group3);
		kernelGroupLogic.addGroup(Group4);
		int idGroupWithManyMembers = kernelGroupLogic.addGroup(GroupWithManyMembers);
		
		int countUsers = 1000;
		em.getTransaction().begin();
		for (int i = 1; i <= countUsers; i++) {
			String uid = String.valueOf(i);
			String userloginId = "userloginId" + uid;

			KernelUser kernelUser = new KernelUser();
			kernelUser.setUid(uid);
			kernelUser.setUserLoginId(userloginId);
			kernelUser.setJpaVersion(0);
			em.persist(kernelUser);

			KernelUserGroup usergroup = new KernelUserGroup(new KernelUserGroupPK(uid, idGroupWithManyMembers));
			em.persist(usergroup);
		}
		em.getTransaction().commit();

		long start = System.currentTimeMillis();
		KernelGroup kernelgroup = kernelGroupLogic.getGroup(GroupWithManyMembers);
		System.out.println(System.currentTimeMillis()-start);
		
		assertEquals(idGroupWithManyMembers, kernelgroup.getGroupId());
		assertEquals(GroupWithManyMembers, kernelgroup.getGroupName());

		// Validation of audit data not needed here
	}

	@Test
	public void addGroup() throws LogicLayerException {	
		/**
		 * Success
		 */
		String groupName = "addGroup";
		int groupId = kernelGroupLogic.addGroup(groupName);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSADD,
				groupName,
				String.format("Group id: %s, Group name: %s, Auto grouping: false, tenantId: %s", groupId, groupName, tenantContext.getKsTenantId()),
				KernelModuleControl.ID);

		KernelGroup group = kernelGroupLogic.getGroup(groupName);
		validateKernelGroup(group, groupName, groupId);
		
		/**
		 * Group already exists
		 */
		try {
			kernelGroupLogic.addGroup(groupName);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_ALREADY_EXIST, e.getErrorCode());
			assertEquals("wrong message", "Group[addGroup] already exists in database.", e.getMessage());
		}
	}

	@Test
	public void updateGroup_OldGroupNotFound() throws LogicLayerException, KernelUserException {
		try {
			kernelGroupLogic.updateGroup("notExistingGroup", "testGroup1", false);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Group[notExistingGroup] does not exist in database.", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void updateGroup_NewGroupAlreadyExists() throws LogicLayerException, KernelUserException {
		String groupNameOld = "oldGroup";
		kernelGroupLogic.addGroup(groupNameOld);
		String groupNameNew = "newGroup";
		kernelGroupLogic.addGroup(groupNameNew);
		try {
			kernelGroupLogic.updateGroup(groupNameOld, groupNameNew, false);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_ALREADY_EXIST, e.getErrorCode());
			assertEquals("wrong message", "Group[newGroup] already exists in database.", e.getMessage());
		}

		// Validation of audit data not needed here
	}

	@Test
	public void updateGroup_Rename() throws LogicLayerException, KernelUserException {
		
		String oldGroupName = "rename_oldGroup";
		kernelGroupLogic.addGroup(oldGroupName);
		
		String newGroupName = "rename_newGroup";

		kernelGroupLogic.updateGroup(oldGroupName, newGroupName, false);
		KernelGroup groupInDB = kernelGroupLogic.getGroup(oldGroupName);
		assertNull(groupInDB);
		groupInDB = kernelGroupLogic.getGroup(newGroupName);
		assertNotNull(groupInDB);
		assertEquals(newGroupName, groupInDB.getGroupName());
		assertEquals(false, groupInDB.isAutoGroup());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSMODIFY,
				oldGroupName,
				String.format("groupName: new=%s, old=%s;  ", newGroupName, oldGroupName),
				KernelModuleControl.ID);
	}

	@Test
	public void updateGroup_RemoveGroupFromAutoGroup() throws LogicLayerException, KernelUserException {
		boolean removeAutoGroup = true;
		String autoGroupName = "removeAutoGroup";

		em.getTransaction().begin();
		KernelGroup group = new KernelGroup();
		group.setGroupName(autoGroupName);
		group.setAutoGroup(true);
		em.persist(group);
		em.getTransaction().commit();
		assertEquals(true, kernelGroupLogic.getGroup(autoGroupName).isAutoGroup()); // check, that autoGroup is active

		kernelGroupLogic.updateGroup(autoGroupName, autoGroupName, removeAutoGroup);
		KernelGroup groupInDB = kernelGroupLogic.getGroup(autoGroupName);
		assertNotNull(groupInDB);
		assertEquals(autoGroupName, groupInDB.getGroupName());
		assertEquals(false, groupInDB.isAutoGroup());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSMODIFY,
				autoGroupName,
				"autoGroup: new=false, old=true;  ",
				KernelModuleControl.ID);
	}
	
	@Test
	public void removeGroup() throws LogicLayerException, KernelUserException {
		
		/**
		 * case : Group not found
		 */
		try {
			kernelGroupLogic.removeGroup("notExistingGroup"); 
			fail("Exception expected.");
		} catch (LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NOT_FOUND, e.getErrorCode());
			assertEquals("wrong message", "Group[notExistingGroup] does not exist in database.", e.getMessage());
		}


		/**
		 * case : success
		 */
		// add a group
		String groupName = "removeGroup";
		kernelGroupLogic.addGroup(groupName);
		KernelGroup group = kernelGroupLogic.getGroup(groupName);
		assertNotNull(group);

		kernelGroupLogic.removeGroup(groupName);

		group = kernelGroupLogic.getGroup(groupName);
		assertNull("group was not removed", group);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSGROUP, KernelAuditingAction.SSMSREMOVE,
				groupName,
				KernelModuleControl.ID);
	}
	
	@Test
	public void getGroupList_getGroupListCount() throws LogicLayerException {
		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(
				LogicalOperators.OR);
		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<>(
				LogicalOperators.OR);
		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);

		/**
		 * case : filter does not match any item
		 */
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, "NoItemForThisFilter"));
		assertEquals(0, kernelGroupLogic.getGroupListCount(cFilters));
		List<KernelGroup> groups = kernelGroupLogic.getGroupList(cFilters, true);
		assertEquals(0, groups.size());


		// ensure, that at least 3 groups exist
		String groupName1 = "getGroupList_getGroupListCount1";
		String groupName2 = "getGroupList_getGroupListCount2";
		String groupName3 = "getGroupList_getGroupListCount3";
		kernelGroupLogic.addGroup(groupName1);
		int groupId2 = kernelGroupLogic.addGroup(groupName2);
		kernelGroupLogic.addGroup(groupName3);


		/**
		 * case : filter is wildcard
		 */		
		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, "*"));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		assertTrue(3 <= kernelGroupLogic.getGroupListCount(cFilters));
		groups = kernelGroupLogic.getGroupList(cFilters, true);
		assertTrue(3 <= groups.size());


		/**
		 * case : filter is wildcard with prefix
		 */	
		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, "getGroupList_*"));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		assertEquals(3, kernelGroupLogic.getGroupListCount(cFilters));
		groups = kernelGroupLogic.getGroupList(cFilters, true);
		assertEquals(3, groups.size());


		/**
		 * case : filter for certain groupName
		 */	
		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, groupName2));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		assertEquals(1, kernelGroupLogic.getGroupListCount(cFilters));
		groups = kernelGroupLogic.getGroupList(cFilters, true);
		assertEquals(1, groups.size());
		validateKernelGroup(groups.get(0), groupName2, groupId2);

		/**
		 * case : filter for AUTO_GROUP
		 */			
		em.getTransaction().begin();
		KernelGroup autoGroup1 = new KernelGroup();
		autoGroup1.setGroupName(KernelGroupLogic.AUTO_GROUP + "getGroupList");
		autoGroup1.setAutoGroup(true);
		em.persist(autoGroup1);
		em.getTransaction().commit();

		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createBooleanInternalSearchFilter(1, KernelGroup_.autoGroup,
				FilterConditionType.EQUALS, true));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		assertTrue(1 <= kernelGroupLogic.getGroupListCount(cFilters));
		groups = kernelGroupLogic.getGroupList(cFilters, true);
		assertTrue(1 <= groups.size());

		// Validation of audit data not needed here
	}

	@Test
	public void getGroupListWithUserCount() throws LogicLayerException, KernelUserException {
		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(
				LogicalOperators.OR);
		FilterCollection<InternalSearchFilter> userFilters = new FilterCollection<>(
				LogicalOperators.OR);
		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);

		/**
		 * case : filter does not match any item
		 */
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, "NoItemForThisFilter"));
		List<KernelGroupDto> groups = kernelGroupLogic.getGroupListWithUserCount(cFilters, null, null).getValues();
		assertEquals(0, groups.size());


		// ensure, that at least 3 groups exist (they contain 0,1,2 users)
		String groupName0 = "getGroupListWithUserCount0";
		String groupName1 = "getAGroupListWithUserCount1"; // note the A !
		String groupName2 = "getGroupListWithUserCount2";
		kernelGroupLogic.addGroup(groupName0);
		kernelGroupLogic.addGroup(groupName1);
		kernelGroupLogic.addGroup(groupName2);
		
		String userloginId1 = "userOfGroup1";
		String userloginId2_1 = "userOfGroup2_1";
		String userloginId2_2 = "userOfGroup2_2";
		userManager.addUser(userloginId1);
		userManager.addUser(userloginId2_1);
		userManager.addUser(userloginId2_2);
		
		kernelUserGroupLogic.assignGroupToUser(groupName1, userloginId1);
		kernelUserGroupLogic.assignGroupToUser(groupName2, userloginId2_1);
		kernelUserGroupLogic.assignGroupToUser(groupName2, userloginId2_2);


		/**
		 * case : filter is wildcard
		 */		
		JPASortingColumnInfo orderColumnInfo = new JPASortingColumnInfo( new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING), true);
		
		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, "*"));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		assertTrue(3 <= kernelGroupLogic.getGroupListCount(cFilters));
		groups = kernelGroupLogic.getGroupListWithUserCount(cFilters, null, orderColumnInfo).getValues();
		assertTrue(3 <= groups.size());
		for(KernelGroupDto dto : groups) {
			if(dto.getGroup().getGroupName().equals(groupName0)) {
				assertEquals(0, dto.getNoOfUsersInGroup());
			} else if(dto.getGroup().getGroupName().equals(groupName1)) {
				assertEquals(1, dto.getNoOfUsersInGroup());
			} else if(dto.getGroup().getGroupName().equals(groupName2)) {
				assertEquals(2, dto.getNoOfUsersInGroup());
			}
		}


		/**
		 * case : filter is wildcard with prefix
		 */	
		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, "getGroupListWith*"));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		assertEquals(2, kernelGroupLogic.getGroupListCount(cFilters));
		groups = kernelGroupLogic.getGroupListWithUserCount(cFilters, null, orderColumnInfo).getValues();
		assertEquals(2, groups.size());
		for(KernelGroupDto dto : groups) {
			if(dto.getGroup().getGroupName().equals(groupName0)) {
				assertEquals(0, dto.getNoOfUsersInGroup());
			} else if(dto.getGroup().getGroupName().equals(groupName2)) {
				assertEquals(2, dto.getNoOfUsersInGroup());
			} else {
				fail("getGroupListWithUserCount fetches data which are not expected. groupName=" + dto.getGroup().getGroupName());
			}
		}

		/**
		 * case : filter for certain groupName
		 */
		internalFilters = new FilterCollection<>(LogicalOperators.OR);
		internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(1, KernelGroup_.groupName,
				FilterConditionType.EQUALS, groupName2));
		cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilters);
		groups = kernelGroupLogic.getGroupListWithUserCount(cFilters, null, orderColumnInfo ).getValues();
		assertEquals(1, groups.size());
		for(KernelGroupDto dto : groups) {
			if(dto.getGroup().getGroupName().equals(groupName2)) {
				assertEquals(2, dto.getNoOfUsersInGroup());
			}else {
				fail("getGroupListWithUserCount fetches data which are not expected. groupName=" + dto.getGroup().getGroupName());
			}
		}

		// Validation of audit data not needed here
	}

	private void validateKernelGroup(KernelGroup groupInDb, String groupName, int groupId) {
		assertNotNull(groupInDb);
		assertEquals(groupName, groupInDb.getGroupName());
		assertEquals(groupId, groupInDb.getGroupId());
	}
	
	private void compareNoOfUserAssignedToGroup(int groupId, int expectedNoOfUsersAssignedToGroup) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<String> cQuery = cb.createQuery(String.class);
		Root<KernelUserGroup> root = cQuery.from(KernelUserGroup.class);
		
		cQuery.select(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.uid));
		cQuery.where(cb.equal(root.get(KernelUserGroup_.id).get(KernelUserGroupPK_.groupId), groupId));
		
		List<String> users = em.createQuery(cQuery).getResultList();
		assertNotNull(users);
		assertEquals(expectedNoOfUsersAssignedToGroup, users.size());
	}
}
