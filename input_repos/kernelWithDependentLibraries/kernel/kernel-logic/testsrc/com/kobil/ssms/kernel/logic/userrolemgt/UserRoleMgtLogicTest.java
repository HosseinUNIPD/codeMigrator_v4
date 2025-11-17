package com.kobil.ssms.kernel.logic.userrolemgt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogicException.UserRoleMgtErrorCode;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Joachim Frank
 *
 */
public class UserRoleMgtLogicTest {

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	UserRoleMgtLogic userRoleMgtLogic = new UserRoleMgtLogic();
	
	@Test
	public void userRoleAccessAuthorization_wrongUsage() throws Exception {
		
		// case : user-ID is null.
		try {
			userRoleMgtLogic.userRoleAccessAuthorization(null, null);
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "UserId must not be null or empty.", e.getMessage());
		}		

		// case : user-ID is empty.
		try {
			userRoleMgtLogic.userRoleAccessAuthorization("", null);
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "UserId must not be null or empty.", e.getMessage());
		}

		// case : user-ID only spaces.
		try {
			userRoleMgtLogic.userRoleAccessAuthorization("  ", null);
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "UserId must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isUserAccessibleViaRole_wrongUsage() throws Exception {
		
		Integer roleId=1;
		
		// case : user-ID is null.
		try {
			userRoleMgtLogic.isUserAccessibleViaRole(roleId, null);
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId must not be null or empty.", e.getMessage());
		}		

		// case : user-ID is empty.
		try {
			userRoleMgtLogic.isUserAccessibleViaRole(roleId, "");
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId must not be null or empty.", e.getMessage());
		}

		// case : user-ID only spaces.
		try {
			userRoleMgtLogic.isUserAccessibleViaRole(roleId, "  ");
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isUserLoginIdAccessibleViaRole_wrongUsage() throws Exception {
		
		// case : roleId is null.
		Integer roleId = null;
		try {
			userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId, null);
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.ROLEID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "Role ID must not be null.", e.getMessage());
		}

		roleId = 1;
		
		// case : userLoginId is null.
		try {
			userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId, null);
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId must not be null or empty.", e.getMessage());
		}		

		// case : userLoginId is empty.
		try {
			userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId, "");
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId must not be null or empty.", e.getMessage());
		}

		// case : userLoginId only spaces.
		try {
			userRoleMgtLogic.isUserLoginIdAccessibleViaRole(roleId, "  ");
			fail("Exception Expected");
		} catch (UserRoleMgtLogicException e) {
			assertEquals("wrong error code", UserRoleMgtErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId must not be null or empty.", e.getMessage());
		}
	}
}
