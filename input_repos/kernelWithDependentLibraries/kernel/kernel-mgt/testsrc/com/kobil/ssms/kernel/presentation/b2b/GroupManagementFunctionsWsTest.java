package com.kobil.ssms.kernel.presentation.b2b;

import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import org.junit.Before;
import org.junit.Test;

import java.security.Permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * This class contains test cases for {@link KernelManagementWs}.
 * 
 * @author Joachim Frank
 *
 */
public class GroupManagementFunctionsWsTest {

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void addGroup_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, false);

		try {
			kernelManagementWs.addGroup("groupName");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void addGroup_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, true);

		// case: groupName is null.
		try {
			kernelManagementWs.addGroup(null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add group. ", e.getMessage());
		}

		// case: groupName is empty.
		try {
			kernelManagementWs.addGroup("");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add group. ", e.getMessage());
		}

		// case: groupName starts with "AUTO_GROUP"
		try {
			kernelManagementWs.addGroup("AUTO_GROUP_1");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
				assertEquals(ErrorCodes.GROUP_NAME_NOT_START_WITH_AUTO_GROUP, e.getErrorCode());
				assertEquals("wrong error message", "Error, cannot add group. ", e.getMessage());
		}
	}

	@Test
	public void getGroups_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, false);

		try {
			kernelManagementWs.getGroups("(groupName=test*)", null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getGroups_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_VIEW, true);

		// case: filter is null.
		try {
			kernelManagementWs.getGroups(null, null, null, null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "getGroups: Error, the filter is null or empty.", e.getMessage());
		}

		// case: filter is empty.
		try {
			kernelManagementWs.getGroups("", null, null, null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "getGroups: Error, the filter is null or empty.", e.getMessage());
		}
	}

	@Test
	public void modifyGroup_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, false);

		try {
			kernelManagementWs.modifyGroup("old", "new", false);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void modifyGroup_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, true);

		// case: old groupName is null.
		try {
			kernelManagementWs.modifyGroup(null, "new", false);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot modify group. ", e.getMessage());
		}

		// case: old groupName is empty.
		try {
			kernelManagementWs.modifyGroup("", "new", false);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot modify group. ", e.getMessage());
		}

		// case: new groupName is null.
		try {
			kernelManagementWs.modifyGroup("old", null, false);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot modify group. ", e.getMessage());
		}

		// case: new groupName is empty.
		try {
			kernelManagementWs.modifyGroup("old", "", false);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot modify group. ", e.getMessage());
		}
	}

	@Test
	public void assignGroupToUser_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, false);

		try {
			kernelManagementWs.assignGroupToUser("old", "new");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void assignGroupToUser_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, true);

		// case: groupName is null.
		try {
			kernelManagementWs.assignGroupToUser(null, "userLoginId");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot assign group to user. ", e.getMessage());
		}

		// case: groupName is empty.
		try {
			kernelManagementWs.assignGroupToUser("", "userLoginId");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot assign group to user. ", e.getMessage());
		}

		// case: userLoginId is null.
		try {
			kernelManagementWs.assignGroupToUser("groupName", null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot assign group to user. ", e.getMessage());
		}

		// case: userLoginId is empty.
		try {
			kernelManagementWs.assignGroupToUser("groupName", "");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot assign group to user. ", e.getMessage());
		}
	}

	@Test
	public void unassignGroupFromUser_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, false);

		try {
			kernelManagementWs.unassignGroupFromUser("userLoginId");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void unassignGroupFromUser_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, true);

		// case: userLoginId is null.
		try {
			kernelManagementWs.unassignGroupFromUser(null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot unassign user from group. ", e.getMessage());
		}

		// case: userLoginId is empty.
		try {
			kernelManagementWs.unassignGroupFromUser("");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot unassign user from group. ", e.getMessage());
		}
	}

	@Test
	public void removeGroup_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, false);

		try {
			kernelManagementWs.removeGroup("userLoginId");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void removeGroup_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_MANAGE, true);

		// case: groupName is null.
		try {
			kernelManagementWs.removeGroup(null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot remove group. ", e.getMessage());
		}

		// case: groupName is empty.
		try {
			kernelManagementWs.removeGroup("");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot remove group. ", e.getMessage());
		}
	}

	@Test
	public void getUsers_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW, false);

		try {
			kernelManagementWs.getUsers("filter", null, null, null);
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getUsers_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.KERNEL_USER_VIEW, true);

		// case: filter is null.
		try {
			kernelManagementWs.getUsers(null, null, null, null);
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "getUsers: Error, the filter is null or empty.", e.getMessage());
		}

		// case: filter is empty.
		try {
			kernelManagementWs.getUsers("", null, null, null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.FILTER_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "getUsers: Error, the filter is null or empty.", e.getMessage());
		}
	}

	@Test
	public void getUserGroup_NoPermission() throws Exception {

		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_VIEW, false);

		try {
			kernelManagementWs.getUserGroup("userLoginId");
			fail("Exception expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.PERMISSION_DENIED, e.getErrorCode());
			assertEquals("wrong message", "Permission denied.", e.getMessage());
		}
	}

	@Test
	public void getUserGroup_wrongUsage() throws Exception {
		
		KernelManagementWs kernelManagementWs = prepareKernelManagementWs(KernelPermissions.SSMS_GROUP_VIEW, true);

		// case: userLoginId is null.
		try {
			kernelManagementWs.getUserGroup(null);
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot get group of user [userId: null].", e.getMessage());
		}

		// case: userLoginId is empty.
		try {
			kernelManagementWs.getUserGroup("");
			fail("Exception Expected");
		} catch (KernelManagementWSFault e) {
			assertEquals(ErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong error message", "Error, cannot get group of user [userId: ].", e.getMessage());
		}
	}

	private static KernelManagementWs prepareKernelManagementWs(Permission permission, boolean userHasPermission)
			throws Exception {
		KernelManagementWs kernelManagementWs = new KernelManagementWs();
		kernelManagementWs.userSession = mock(UserSession.class);
		when(kernelManagementWs.userSession.isUserinRole(permission)).thenReturn(userHasPermission);
		kernelManagementWs.userManager = new UserManager();
		kernelManagementWs.kernelCommunicationInterface = mock(KernelCommunicationInterface.class);
		kernelManagementWs.roleCertificateManager = mock(RoleCertificateManager.class);
		kernelManagementWs.kernelGroupLogic = new KernelGroupLogic();
		kernelManagementWs.kernelUserGroupLogic = new KernelUserGroupLogic();
		ReflectionUtils.setPrivateField(kernelManagementWs.kernelUserGroupLogic, "userManager", new UserManager());
		return kernelManagementWs;
	}
}
