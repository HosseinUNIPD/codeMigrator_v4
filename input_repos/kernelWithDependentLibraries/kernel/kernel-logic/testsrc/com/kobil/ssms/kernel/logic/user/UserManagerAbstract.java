package com.kobil.ssms.kernel.logic.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;

import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import org.jboss.arquillian.junit.Arquillian;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.auditing.AuditingTestUtils;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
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
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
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
import com.kobil.ssms.kernel.logic.user.KernelUserException.ErrorCode;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.veto.VetoState;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

/**
 * @author Tarana Desai / Joachim Frank
 *
 */
@RunWith(Arquillian.class)
public abstract class UserManagerAbstract {

	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, CommunicationManager.class, EntityTransactionInterceptor.class,
				InformationManager.class, KernelAuditingLogic.class, KernelAuthorizationRequirements.class,
				KernelCommunicationLogic.class, KernelConfigLogic.class, ITTestAuditingLogic.class,
				KernelNodeLogic.class, KernelRemoteLogic.class, KernelRoleLogic.class, KernelSettingsProducer.class,
				LicenceLogic.class, LicenceService.class, LocalConfigProvider.class, LocaleBean.class,
				MembershipLogic.class, ModuleManager.class, PathProvider.class, RoleCertificateManager.class,
				RolePermissionAssignment.class, RolePermissionLogic.class, ServerLogic.class,
				TransactionMethodStackProducer.class, UserManager.class, UserRoleMgtLogic.class, UserSession.class,
				X509CertificateLogic.class, UpdateLoginDate.class, TestTraceManager.class, TenantSessionContext.class,
				MasterTenant.class, ReadonlyEntityManager.class, KernelTenantLogic.class,
				KernelCVCertificateLogic.class, SpanInformationLogicKernel.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class };
	}

	@Inject
	UserManager userManager;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	EntityManager em;

	private static boolean firstTest = true;
	
	 @BeforeClass
     public static void setupClass() {
         firstTest = true;
     }
	
	@Before
	public void setUp() throws Exception {
		if (firstTest == true) {
			firstTest = false;
		}
		kernelSettings.setAllowToChangeUserID(true);
	}

	@After
	public void tearDown() {
		EntityTransaction transaction = em.getTransaction();
		transaction.begin();
		em.createQuery("delete from KernelUser").executeUpdate();
		transaction.commit();
		
		EntityManagerHelper.close(em);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void addUser() throws Exception {
		String userLoginId = "addUser";
		String userId = userManager.addUser(userLoginId);

		assertNotNull(userId);
		assertTrue("User not added.", userManager.userExists(userId));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);
	}

	@Test
	public void addUser_Twice() throws Exception {
		String userLoginId = "addUser_Twice";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));
		
		// when we add the same user, null should be returned
		assertNull("Adding user " + userLoginId + " twice did not fail.", userManager.addUser(userLoginId));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);
	}

	@Test
	public final void deleteUser() throws Exception {
		String userLoginId = "deleteUser";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		List<VetoRequirement<VetoState>> deletionComments = userManager.deleteUser(uid);
		assertNotNull(deletionComments);
		assertEquals(0, deletionComments.size());
		assertNull(userManager.getUser(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);
	}

	@Test
	public final void deleteUser_Twice() throws Exception {
		String userLoginId = "deleteUser_Twice";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		List<VetoRequirement<VetoState>> list = userManager.deleteUser(uid);
		assertEquals(0, list.size());

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		// deleting the same user again, should throw KernelUserException
		try {
			userManager.deleteUser(userLoginId);
			fail("Exception expected");
		} catch (KernelUserException e) {
			assertEquals("Wrong error code.", KernelUserException.ErrorCode.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message.", "User scheduled for deletion not found in database: " + userLoginId, e.getMessage());
		}
	}
	
	@Test
	public void deleteUser_UserNotFound() {
		String userLoginId = "notExistingUser";
		try {
			userManager.deleteUser(userLoginId);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message.", "User scheduled for deletion not found in database: " + userLoginId, e.getMessage());
		}
	}

	@Test
	public final void removeUserByLoginId() throws Exception {
		String userLoginId = "removeUserByLoginId";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		boolean deleted = userManager.removeUserByLoginId(userLoginId);
		assertTrue("wrong boolean", deleted);
		assertNull(userManager.getUser(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);
	}

	@Test
	public final void removeUserByLoginId_Twice() throws Exception {
		String userLoginId = "removeUserByLoginId_Twice";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		boolean deleted = userManager.removeUserByLoginId(userLoginId);
		assertTrue("wrong boolean", deleted);
		assertNull(userManager.getUser(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		// deleting the same user again, should return false
		deleted = userManager.removeUserByLoginId(userLoginId);
		assertFalse("wrong boolean", deleted);
	}
	
	@Test
	public void removeUserByLoginId_UserNotFound() throws KernelUserException {
		String userLoginId = "notExistingUser";
		boolean deleted = userManager.removeUserByLoginId(userLoginId);
		assertFalse("wrong boolean", deleted);
	}

	@Test
	public void renameUser_ChangeNotAllowed() {

		kernelSettings.setAllowToChangeUserID(false);

		try {
			userManager.renameUser("testuser", "testuser1");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_CHANGE_NOT_ALLOWED, e.getErrorCode());
			assertEquals("Wrong error message.", "userId is not allowed to change.", e.getMessage());
		} finally {
			kernelSettings.setAllowToChangeUserID(true);
		}
	}

	@Test
	public void renameUser_UserNotFound() {
		
		// case : user not found
		try {
			userManager.renameUser("notExistingUser", "testuser1");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USER_NOT_FOUND, e.getErrorCode());
			assertEquals("Wrong error message.", "User [userId: notExistingUser] not found in database.", e.getMessage());
		}
	}

	@Test
	public void renameUser() throws Exception {
		String userLoginId = "renameUser";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		String userLoginIdNew = "renameUserNew";
		userManager.renameUser(userLoginId, userLoginIdNew);
		assertTrue("uid must be unchanged.", userManager.userExists(uid));
		assertNull("User must be renamed: " + userLoginId, userManager.getUserByLoginId(userLoginId));
		assertNotNull("User was not renamed.", userManager.getUserByLoginId(userLoginIdNew));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSMODIFY,
				userLoginIdNew,
				"userLoginId: new=renameUserNew, old=renameUser;  ",
				KernelModuleControl.ID);
	}

	@Test
	public void renameUser_UserAlreadyExists() throws Exception {
		String userLoginId = "renameUser_UserAlreadyExists";
		String uid = userManager.addUser(userLoginId);
		assertTrue("User not added.", userManager.userExists(uid));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);


		String userLoginIdNew = "renameUser_UserAlreadyExistsNew";
		String uidNew = userManager.addUser(userLoginIdNew);
		assertTrue("User not added.", userManager.userExists(uidNew));

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginIdNew,
				userLoginIdNew,
				KernelModuleControl.ID);


		// case : user already exist
		try {
			userManager.renameUser(userLoginId, userLoginIdNew);
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USER_ALREADY_EXISTS, e.getErrorCode());
			assertEquals("Wrong error message.", "New User [userId: renameUser_UserAlreadyExists] already exists.", e.getMessage());
		}
	}

	@Test
	public void deleteUsers() throws KernelUserException {

		LinkedHashSet<String> userIds = new LinkedHashSet<>();
		
		// case success
		String userLoginId = "deleteUsers1";
		String userId1 = userManager.addUser(userLoginId);
		assertNotNull(userId1);
		userIds.add(userId1);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		String userLoginId2 = "deleteUsers2";
		String userId2 = userManager.addUser(userLoginId2);
		assertNotNull(userId2);
		userIds.add(userId2);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSADD,
				userLoginId2,
				userLoginId2,
				KernelModuleControl.ID);

		userIds.add("XYZ");
		userIds.add(null);
		
		List<UserDeletionResult> userDeletionResults = userManager.deleteUsers(userIds);
		assertNotNull(userDeletionResults);
		assertEquals(3, userDeletionResults.size());


		AuditingTestUtils.verifyLastButOneAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				userLoginId,
				userLoginId,
				KernelModuleControl.ID);

		AuditingTestUtils.verifyAudit(em,
				KernelAuditingSubject.SSMSUSER, KernelAuditingAction.SSMSREMOVE,
				userLoginId2,
				userLoginId2,
				KernelModuleControl.ID);

		UserDeletionResult result = userDeletionResults.get(0);
		assertEquals(userId1, result.getUserId());
		assertNull(result.getUserDeletionException());
		List<VetoRequirement<VetoState>> vetos = result.getDeletionComments();
		assertNotNull(vetos);
		assertEquals(0, vetos.size());
		
		result = userDeletionResults.get(1);
		assertEquals(userId2, result.getUserId());
		assertNull(result.getUserDeletionException());
		vetos = result.getDeletionComments();
		assertNotNull(vetos);
		assertEquals(0, vetos.size());
		
		result = userDeletionResults.get(2);
		assertEquals("XYZ", result.getUserId());
		assertNotNull(result.getUserDeletionException());
		assertEquals(ErrorCode.USER_NOT_FOUND, result.getUserDeletionException().getErrorCode());
		assertNull(userManager.getUser(userId1));
		assertNull(userManager.getUser(userId2));
	}
	
	@Test
	public void getUserLoginIdsList_AllowedFiltersNull() {

		String filter = "(userID=getUserLoginIdsList)";

		try {
			userManager.getUserLoginIdsList(null, filter, new RangeParams(1, 25), null);
			fail("Exception expected");
		} catch (KernelUserException e) {
			assertEquals("Wrong error code", ErrorCode.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "There are no allowed filters defined", e.getMessage());
		}
	}
	
	@Test
	public void getUserLoginIdsList_FilterIncorrect() {

		Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<>();

		try {
			userManager.getUserLoginIdsList(allowedFilters, null, new RangeParams(1, 25), null);
			fail("Exception expected");
		} catch (KernelUserException e) {
			assertEquals("Wrong error code", ErrorCode.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the filter is null or empty.", e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, "",new RangeParams(1, 25), null);
			fail("Exception expected");
		} catch (KernelUserException e) {
			assertEquals("Wrong error code", ErrorCode.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the filter is null or empty.", e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, " ", new RangeParams(1, 25), null);
			fail("Exception expected");
		} catch (KernelUserException e) {
			assertEquals("Wrong error code", ErrorCode.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Error, the filter is null or empty.", e.getMessage());
		}

		try {
			userManager.getUserLoginIdsList(allowedFilters, "(userIDIncorrect=test)", new RangeParams(1, 25), null);
			fail("Exception expected");
		} catch (KernelUserException e) {
			assertEquals("Wrong error code", ErrorCode.FILTER_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Syntax error in (userIDIncorrect=test).", e.getMessage());
		}
	}
	
	@Test
	public void getUserLoginIdsList_success() throws KernelUserException {
		
		Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<>();
		allowedFilters.put("userID", new JPAFilterColumnInfo(KernelUser_.userLoginId, FilterType.STRING));

		String filter = "(userID=getUserLoginIdsList_success)";

		RangeResponse<String> usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(0, 25), null);
		assertEquals("List must be empty, because user does not exist.", 0, usersPageableResponse.getValues().size());
		
		for (int i = 0; i<100; i++) {
			userManager.addUser("getUserLoginIdsList_success" + i);
		}
		
		filter = "(userID=getUserLoginIdsList_success0)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(0, 10), null);
		assertEquals("List must not be empty, because user exists.", 1, usersPageableResponse.getValues().size());
		assertEquals("Wrong userLoginId", "getUserLoginIdsList_success0", usersPageableResponse.getValues().get(0));

		filter = "(userID=getUserLoginIdsList_success*)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(0, 10), null);
		assertEquals("Wrong list size", 10, usersPageableResponse.getValues().size());
		
		filter = "(userID=getUserLoginIdsList_success*)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(10, 10), null);
		assertEquals("Wrong list size", 10, usersPageableResponse.getValues().size());
		
		filter = "(userID=getUserLoginIdsList_success*)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(0, 50), null);
		assertEquals("Wrong list size", 50, usersPageableResponse.getValues().size());
		
		filter = "(userID=getUserLoginIdsList_success*)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(60, 60), null);
		assertEquals("Wrong list size", 40, usersPageableResponse.getValues().size());
		
		filter = "(userID=getUserLoginIdsList_success*)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(100, 50), null);
		assertEquals("Wrong list size", 0, usersPageableResponse.getValues().size());
		
		filter = "(userID=getUserLoginIdsList_success*)";
		usersPageableResponse = userManager.getUserLoginIdsList(allowedFilters, filter,  null, null);
		assertEquals("Wrong list size", 100, usersPageableResponse.getValues().size());
	}
	
	@Test
	public void getUserLoginIdsList_IncorrectRange() throws KernelUserException {
		
		String expectedMsg = null;

		Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<>();
		allowedFilters.put("userID", new JPAFilterColumnInfo(KernelUser_.userLoginId, FilterType.STRING));

		String filter = "(userID=getUserLoginIdsList_IncorrectPagination)";
		RangeParams rangeParams = null;
		try {
			rangeParams = new RangeParams(null, 25);
			userManager.getUserLoginIdsList(allowedFilters, filter, rangeParams, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			expectedMsg = ReflectionUtils.getPrivateField(rangeParams, "INVALID_PARAMS_MESSAGE"); 
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(null, 0), null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(-5, 25), null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(-5, 0), null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(-5, null), null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(25, 0), null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
		
		try {
			userManager.getUserLoginIdsList(allowedFilters, filter, new RangeParams(25, null), null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", expectedMsg, e.getMessage());
		}
	}
}
