package com.kobil.ssms.kernel.logic.syncservice.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;

/**
 * 
 * @author Tarana Desai / Joachim Frank
 *
 */
public class UserAttributesSyncTaskHandlerTest {
	
	@Inject
	UserAttributesSyncTaskHandler userAttributesSyncTaskHandler = new UserAttributesSyncTaskHandler();
	
	private final static String USER_ID = "user1";
	
	
	@Test
	public void postAtABS_wrongUsage() {
		UserAttributesSyncTask task = null;
		String taskId = SyncServiceUtils.getUniqueId();
		Map<String, String> attributeData = new HashMap<>();
		
		/**
		 * case : task is null
		 */
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, null, USER_ID, "static", attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "", USER_ID, "static", attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", null, "static", attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", "", "static", attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeType is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, null, attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeType is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, "", attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : attributeData is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, "static", null);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeData is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", USER_ID, "static", attributeData);
		try {
			userAttributesSyncTaskHandler.postAddAtABS(task);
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
		UserAttributesSyncTask task = null;

		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null, null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null, null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null, null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null, null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeType is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, null, null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeType is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, "", null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : attributeData is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, "static", null);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeData is empty
		 */
		Map<String, String> attributeData = new HashMap<>();
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, "static", attributeData);
		try {
			userAttributesSyncTaskHandler.putAtSsms(task);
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
		UserAttributesSyncTask task = null;

		try {
			userAttributesSyncTaskHandler.putAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null, null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null, null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null, null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null, null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : attributeType is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, null, null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeType is empty
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, "", null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
		/**
		 * case : attributeData is null
		 */
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, "static", null);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : attributeData is empty
		 */
		Map<String, String> attributeData = new HashMap<>();
		task = new UserAttributesSyncTask(SsmsDataSyncAction.PUT, taskId, "master", USER_ID, "static", attributeData);
		try {
			userAttributesSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}

}
