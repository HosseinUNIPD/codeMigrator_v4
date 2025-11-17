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
public class ListMembersSyncTaskHandlerTest {

    private ListMembersSyncTaskHandler listMembersSyncTaskHandler = new ListMembersSyncTaskHandler();

    private String listId = "list1";

    @BeforeClass
    public static void setUpEnvironment() {
        UnitTestUtils.setSSMSInstallIfnotSet();
        UnitTestUtils.setSSMSHomeIfnotSet();
    }

    @Test
    public void putAtABS_wrongUsage() throws Exception {
        /**
         * case : task is null
         */
        ListMembersSyncTask task = null;

        try {
            listMembersSyncTaskHandler.putAtABS(task);
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is null
         */
        String taskId = SyncServiceUtils.getUniqueId();

        task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, null, null, null);
        try {
            listMembersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is empty
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, "", null, null);
        try {
            listMembersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is null
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", null, null);
        try {
            listMembersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is empty
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", "", null);
        try {
            listMembersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : memberData is null
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, null);
        try {
            listMembersSyncTaskHandler.putAtABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : memberData is empty
         */
        List<UserID> memberData = null;
        task = new ListMembersSyncTask(SsmsDataSyncAction.PUT, taskId, "master", listId, memberData);
        try {
            listMembersSyncTaskHandler.putAtABS(task);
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
        ListMembersSyncTask task = null;

        try {
            listMembersSyncTaskHandler.deleteFromABS(task);
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is null
         */
        String taskId = SyncServiceUtils.getUniqueId();

        task = new ListMembersSyncTask(SsmsDataSyncAction.DELETE, taskId, null, null, null);
        try {
            listMembersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : ksTid is empty
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.DELETE, taskId, "", null, null);
        try {
            listMembersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is null
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", null, null);
        try {
            listMembersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }

        /**
         * case : listId is empty
         */
        task = new ListMembersSyncTask(SsmsDataSyncAction.DELETE, taskId, "master", "", null);
        try {
            listMembersSyncTaskHandler.deleteFromABS(task);
            fail("Exception expected");
        } catch (SyncServiceException e) {
            assertEquals(SyncServiceResultCodes.INVALID_DATA, e.getErrorCode());
        }
    }

}
