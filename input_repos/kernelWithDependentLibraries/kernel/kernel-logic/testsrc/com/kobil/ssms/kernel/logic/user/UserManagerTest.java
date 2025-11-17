package com.kobil.ssms.kernel.logic.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.LinkedHashSet;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.user.KernelUserException.ErrorCode;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Joachim Frank
 *
 */
public class UserManagerTest {

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	UserManager userManager = new UserManager();
	
	@Test
	public void addUser_wrongUsage() throws Exception {
		
		// case : user-ID is null.
		try {
			userManager.addUser(null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userLoginId null", e.getMessage());
		}		

		// case : user-ID is empty.
		try {
			userManager.addUser("");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userLoginId empty", e.getMessage());
		}

		// case : user-ID only spaces.
		try {
			userManager.addUser("  ");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userLoginId empty", e.getMessage());
		}
		
		// case : user-ID more than 64 character.
		try {
			userManager.addUser("01234567890123456789012345678901234567890123456789012345678901234");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userLoginId exceeds maximum limit of 64 characters", e.getMessage());
		}
	}
	
	@Test
	public void renameUser_wrongUsage() throws Exception {
		
		// case : user-ID is null.
		try {
			userManager.renameUser(null, null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId null", e.getMessage());
		}		

		// case : user-ID is empty.
		try {
			userManager.renameUser("", null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId empty", e.getMessage());
		}

		// case : user-ID only spaces.
		try {
			userManager.renameUser("  ", null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "userId empty", e.getMessage());
		}

		// case : new user-ID is null.
		try {
			userManager.renameUser("testuser", null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "New userLoginId null", e.getMessage());
		}

		// case : new user-ID is empty.
		try {
			userManager.renameUser("testuser", "");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "New userLoginId empty", e.getMessage());
		}

		// case : new user-ID only spaces.
		try {
			userManager.renameUser("testuser", "   ");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "New userLoginId empty", e.getMessage());
		}

		// case : new user-ID more than 64 character.
		try {
			userManager.renameUser("testuser", "01234567890123456789012345678901234567890123456789012345678901234");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "New userLoginId exceeds maximum limit of 64 characters", e.getMessage());
		}
	}
	
	@Test
	public void deleteUser_wrongUsage() throws KernelUserException {
		
		// case : userId null
		try {
			userManager.deleteUser(null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "UserId for deletion must not be null", e.getMessage());
		}
		
		// empty uid is allowed !!
	}
	
	@Test
	public void removeUserByLoginId_wrongUsage() throws KernelUserException {
		
		// case : userId null
		try {
			userManager.removeUserByLoginId(null);
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "UserId must not be null or empty.", e.getMessage());
		}
		
		// case : userId empty
		try {
			userManager.removeUserByLoginId("");
			fail("Exception Expected");
		} catch (KernelUserException e) {
			assertEquals(ErrorCode.USERID_INVALID, e.getErrorCode());
			assertEquals("Wrong error message", "UserId must not be null or empty.", e.getMessage());
		}
	}
	
	@Test
	public void deleteUsers_wrongUsage() throws Exception {
		
		// case : list of userIds is null
		List<UserDeletionResult> userDeletionResults = userManager.deleteUsers(null);
		assertNotNull(userDeletionResults);
		assertEquals(0, userDeletionResults.size());
		
		// case : list of userIds is empty
		LinkedHashSet<String> userIds = new LinkedHashSet<String>();
		userDeletionResults = userManager.deleteUsers(userIds);
		assertNotNull(userDeletionResults);
		assertEquals(0, userDeletionResults.size());
	}
}
