package com.kobil.ssms.kernel.logic.syncservice.list;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.util.List;

import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncAction;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.test.UnitTestUtils;

/**
 *
 * @author Dmitro Yakovenko
 *
 */
public class ListAccessorsSyncTaskHandlerTest {
    private ListAccessorsSyncTaskHandler listAccessorsSyncTaskHandler = new ListAccessorsSyncTaskHandler();

    private String listId = "list1";

    @BeforeClass
    public static void setUpEnvironment() {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
    }
    
	@Test
	public void postAtABS_wrongUsage() throws SyncServiceException, KernelUserException {
		
		ListAccessorsSyncTask task = null;
		String taskId = SyncServiceUtils.getUniqueId();
		List<UserID> memberData = null;
		
		/**
		 * case : task is null
		 */
		try {
			listAccessorsSyncTaskHandler.postAddAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		task = new ListAccessorsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, null, listId, memberData);
		try {
			listAccessorsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListAccessorsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "", listId, memberData);
		try {
			listAccessorsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new ListAccessorsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", null, memberData);
		try {
			listAccessorsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new ListAccessorsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", "", memberData);
		try {
			listAccessorsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : memberData is null
		 */
		task = new ListAccessorsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", listId, null);
		try {
			listAccessorsSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
        /**
         * case : memberData is empty
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", listId, memberData);
        try {
            listAccessorsSyncTaskHandler.postAddAtABS(task);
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
        ListAccessorsSyncTask task = null;

        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is null
         */
        String taskId = SyncServiceUtils.getUniqueId();

        task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is empty
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is null
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is empty
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : memberData is null
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, null);
        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : memberData is empty
         */
        List<UserID> memberData = null;
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, memberData);
        try {
            listAccessorsSyncTaskHandler.putAtABS(task);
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
        ListAccessorsSyncTask task = null;

        try {
            listAccessorsSyncTaskHandler.deleteFromABS(task);
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is null
         */
        String taskId = SyncServiceUtils.getUniqueId();

        task = new ListAccessorsSyncTask(SsmsDataSyncAction.DELETE, taskId, null, null, null);
        try {
            listAccessorsSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is empty
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.DELETE, taskId, "", null, null);
        try {
            listAccessorsSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is null
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", null, null);
        try {
            listAccessorsSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is empty
         */
        task = new ListAccessorsSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", "", null);
        try {
            listAccessorsSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }
    }

}
