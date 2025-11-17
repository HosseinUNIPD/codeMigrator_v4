package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Tarana Desai / Joachim Frank
 *
 */
public class UserAffiliationsSyncTaskHandlerTest {

	UserAffiliationsSyncTaskHandler userAffiliationsSyncTaskHandler = new UserAffiliationsSyncTaskHandler();
	
	private final String USER_ID = "user1";

	@BeforeClass
	public static void setUpEnvironment() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Test
	public void postAtABS_wrongUsage() {
		
		UserAffiliationsSyncTask task = null;
		String taskId = SyncServiceUtils.getUniqueId();
		UserAffiliations affiliationData = new UserAffiliations();
		
		/**
		 * case : task is null
		 */
		try {
			userAffiliationsSyncTaskHandler.postAddAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, null, USER_ID, affiliationData);
		try {
			userAffiliationsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "", USER_ID, affiliationData);
		try {
			userAffiliationsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", null, affiliationData);
		try {
			userAffiliationsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", "", affiliationData);
		try {
			userAffiliationsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : affiliationData is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, null);
		try {
			userAffiliationsSyncTaskHandler.postAddAtABS(task);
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
		UserAffiliationsSyncTask task = null;

		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : affiliationData is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, null);
		try {
			userAffiliationsSyncTaskHandler.putAtSsms(task);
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
		UserAffiliationsSyncTask task = null;

		try {
			userAffiliationsSyncTaskHandler.putAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			userAffiliationsSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			userAffiliationsSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			userAffiliationsSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			userAffiliationsSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : affiliationData is null
		 */
		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, null);
		try {
			userAffiliationsSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : affiliationData is empty
		 */
//		UserAffiliations affiliationData = new UserAffiliations();
//		task = new UserAffiliationsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", userId, UserAffiliationsSyncTaskHandler.class, affiliationData);
//		try {
//			userAffiliationsSyncTaskHandler.putAtABS(task);
//			fail("Exception expected");
//		} catch (SyncServiceException e) {
//			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
//		}

	}
}
