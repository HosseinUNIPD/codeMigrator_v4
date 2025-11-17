package com.kobil.ssms.kernel.logic.group;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.user.UserManager;


/**
 * @author Joachim Frank
 *
 */
public class KernelUserGroupLogicTest {
	
	KernelUserGroupLogic kernelUserGroupLogic = setup();

	private KernelUserGroupLogic setup() {
		KernelUserGroupLogic kernelUserGroupLogic = new KernelUserGroupLogic();
		kernelUserGroupLogic.userManager = new UserManager();
		return kernelUserGroupLogic;
	}


	@Test
	public void getUserGroup_wrongUsage() throws Exception {

		/**
		 * Group Name is null.
		 */
		try {
			kernelUserGroupLogic.getUserGroup(null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong message", "userId must not be null or empty.", e.getMessage());
		}

		/**
		 * Group Name is empty.
		 */
		try {
			kernelUserGroupLogic.getUserGroup("");
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong message", "userId must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void unassignGroupFromUser_wrongUsage() throws Exception {

		/**
		 * UserID is null.
		 */
		try {
			kernelUserGroupLogic.unassignGroupFromUser(null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong message", "UserId must not be null or empty.", e.getMessage());
		}

		/**
		 * UserID is empty.
		 */
		try {
			kernelUserGroupLogic.unassignGroupFromUser(null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong message", "UserId must not be null or empty.", e.getMessage());
		}
	}
	
	@Test
	public void assignGroupToUser_WithGroupName_wrongUsage() throws Exception {
		/**
		 * Group Name is null.
		 */
		try {
			kernelUserGroupLogic.assignGroupToUser(null, null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * Group Name is empty.
		 */
		try {
			kernelUserGroupLogic.assignGroupToUser("", null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.GROUP_NAME_INVALID, e.getErrorCode());
			assertEquals("wrong message", "Group name must not be null or empty.", e.getMessage());
		}

		/**
		 * userLoginId is null.
		 */
		try {
			kernelUserGroupLogic.assignGroupToUser("testGroup", null);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong message", "UserId must not be null or empty.", e.getMessage());
		}

		/**
		 * userLoginId is empty.
		 */
		try {
			kernelUserGroupLogic.assignGroupToUser("testGroup", "");
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
			assertEquals("wrong message", "UserId must not be null or empty.", e.getMessage());
		}
	}
	
	@Test
	public void assignGroupToUser_WithGroupID_wrongUsage() throws Exception {
		/**
		 * UserID is null.
		 */
		try {
			kernelUserGroupLogic.assignGroupToUser(null, 0);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
		}

		/**
		 * UserID is empty.
		 */
		try {
			kernelUserGroupLogic.assignGroupToUser("", 0);
			fail("Exception Expected");
		} catch(LogicLayerException e) {
			assertEquals(KernelErrorCodes.USERID_INVALID, e.getErrorCode());
		}
	}
}
