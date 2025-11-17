package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserData;

/**
 * 
 * @author Tarana Desai / Joachim Frank
 *
 */
public class UserSyncTaskHandlerTest {

	UserSyncTaskHandler userSyncTaskHandler = new UserSyncTaskHandler();
	
	private final static String USER_ID = "user1";
	
	@Test
	public void postAtABS_wrongUsage() {

		UserDataSyncTask task = null;
		UserData userData = new UserData();
		String taskId = SyncServiceUtils.getUniqueId();

		/**
		 * case : task is null
		 */
		try {
			userSyncTaskHandler.postAddAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, null, null, null);
		try {
			userSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "", null, null);
		try {
			userSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", null, null);
		try {
			userSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", "", null);
		try {
			userSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, null);
		try {
			userSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, userData);
		try {
			userSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}	

	@Test
	public void putAtSsms_wrongUsage() {

		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.putAtSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, null);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is empty
		 */
		UserData userData = new UserData();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, userData);
		try {
			userSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}
	
	@Test
	public void deleteFromSsms_wrongUsage() {
		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.deleteFromSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			userSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}
	
	@Test
	public void putAtABS_wrongUsage() throws SecurityException, IllegalArgumentException {
		
		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.putAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : userData is null
		 */
		String userId = "user1";
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", userId, null);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userData is empty
		 */
		UserData userData = new UserData();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", userId, userData);
		try {
			userSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}
	
	@Test
	public void deleteFromABS_wrongUsage() throws SecurityException, IllegalArgumentException {

		/**
		 * case : task is null
		 */
		UserDataSyncTask task = null;

		try {
			userSyncTaskHandler.deleteFromABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			userSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}
}
