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
public class ListSendersSyncTaskHandlerTest {
    private ListSendersSyncTaskHandler listSendersSyncTaskHandler = new ListSendersSyncTaskHandler();

    private String listId = "list1";

    @BeforeClass
    public static void setUpEnvironment() {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
    }
    
	@Test
	public void postAtABS_wrongUsage() throws SyncServiceException, KernelUserException {
		
		ListSendersSyncTask task = null;
		String taskId = SyncServiceUtils.getUniqueId();
        List<UserID> memberData = null;
        
		/**
		 * case : task is null
		 */
		try {
			listSendersSyncTaskHandler.postAddAtABS(task);
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is null
		 */
		task = new ListSendersSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, null, listId, memberData);
		try {
			listSendersSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : ksTid is empty
		 */
		task = new ListSendersSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "", listId, memberData);
		try {
			listSendersSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is null
		 */
		task = new ListSendersSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", null, memberData);
		try {
			listSendersSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : userId is empty
		 */
		task = new ListSendersSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", "", memberData);
		try {
			listSendersSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}

		/**
		 * case : memberData is null
		 */
		task = new ListSendersSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", listId, null);
		try {
			listSendersSyncTaskHandler.postAddAtABS(task);
			fail("Exception expected");
		} catch (SyncServiceException e) {
			assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
		}
		
        /**
         * case : memberData is empty
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.POST_ADD_UPDATE_RESOURCE_DATA, taskId, "master", listId, memberData);
        try {
            listSendersSyncTaskHandler.postAddAtABS(task);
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
        ListSendersSyncTask task = null;

        try {
            listSendersSyncTaskHandler.putAtABS(task);
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is null
         */
        String taskId = SyncServiceUtils.getUniqueId();

        task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
        try {
            listSendersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is empty
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
        try {
            listSendersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is null
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
        try {
            listSendersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is empty
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
        try {
            listSendersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : members is null
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, null);
        try {
            listSendersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : members is empty
         */
        List<UserID> members = null;
        task = new ListSendersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, members);
        try {
            listSendersSyncTaskHandler.putAtABS(task);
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
        ListSendersSyncTask task = null;

        try {
            listSendersSyncTaskHandler.deleteFromABS(task);
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is null
         */
        String taskId = SyncServiceUtils.getUniqueId();

        task = new ListSendersSyncTask(SsmsDataSyncAction.DELETE, taskId, null, null, null);
        try {
            listSendersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is empty
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.DELETE, taskId, "", null, null);
        try {
            listSendersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is null
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", null, null);
        try {
            listSendersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is empty
         */
        task = new ListSendersSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", "", null);
        try {
            listSendersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }
    }

}
