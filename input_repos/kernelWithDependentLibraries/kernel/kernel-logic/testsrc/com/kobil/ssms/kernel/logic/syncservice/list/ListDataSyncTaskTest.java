package com.kobil.ssms.kernel.logic.syncservice.list;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListData;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.test.UnitTestUtils;

public class ListDataSyncTaskTest {

	ListDataSyncTaskHandler listDataSyncTaskHandler = new ListDataSyncTaskHandler();

	private String listId = "list1";

	@BeforeClass
	public static void setUpEnvironment() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Test
	public void postAtABS_wrongUsage() throws Exception {
		
		ListDataSyncTask task = null;
		String taskId = SyncServiceUtils.getUniqueId();
		ListData listData = null;
		
		/**
		 * case : task is null
		 */
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, null, listId, listData);		
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "", listId, listData);
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", null, listData);
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", "", listData);
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listData is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", listId, null);
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listData is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", listId, listData);
		try {
			listDataSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}
	
	
	@Test
	public void putAtSsms_wrongUsage() throws Exception {

		/**
		 * case : task is null
		 */
		ListDataSyncTask task = null;

		try {
			listDataSyncTaskHandler.putAtSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			listDataSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			listDataSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			listDataSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			listDataSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listData is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, null);
		try {
			listDataSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listData is empty
		 */
		ListData listData = null;
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, listData);
		try {
			listDataSyncTaskHandler.putAtSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}

	@Test
	public void putAtABS_wrongUsage() throws Exception {
		/**
		 * case : task is null
		 */
		ListDataSyncTask task = null;

		try {
			listDataSyncTaskHandler.putAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
		try {
			listDataSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
		try {
			listDataSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
		try {
			listDataSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
		try {
			listDataSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listData is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, null);
		try {
			listDataSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listData is empty
		 */
		ListData listData = null;
		task = new ListDataSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, listData);
		try {
			listDataSyncTaskHandler.putAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}

	@Test
	public void deleteFromSsms_wrongUsage() throws SyncServiceException, KernelUserException {

		/**
		 * case : task is null
		 */
		ListDataSyncTask task = null;

		try {
			listDataSyncTaskHandler.deleteFromSsms(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, null, null, null);
		try {
			listDataSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "", null, null);
		try {
			listDataSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", null, null);
		try {
			listDataSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", "", null);
		try {
			listDataSyncTaskHandler.deleteFromSsms(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}

	@Test
	public void deleteFromABS_wrongUsage() throws SyncServiceException, KernelUserException {

		/**
		 * case : task is null
		 */
		ListDataSyncTask task = null;

		try {
			listDataSyncTaskHandler.deleteFromABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		String taskId = SyncServiceUtils.getUniqueId();

		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, null, null, null);
		try {
			listDataSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "", null, null);
		try {
			listDataSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is null
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", null, null);
		try {
			listDataSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : listId is empty
		 */
		task = new ListDataSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", "", null);
		try {
			listDataSyncTaskHandler.deleteFromABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
	}
}
