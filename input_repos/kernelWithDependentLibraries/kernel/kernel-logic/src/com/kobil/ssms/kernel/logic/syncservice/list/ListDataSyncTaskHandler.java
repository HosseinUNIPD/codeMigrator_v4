package com.kobil.ssms.kernel.logic.syncservice.list;

import java.io.UnsupportedEncodingException;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.commands.ABSv3Command;
import com.kobil.ssms.kernel.logic.util.UriUtils;

@ApplicationScoped
public class ListDataSyncTaskHandler extends SsmsDataSyncTaskHandler<ListDataSyncTask, ListDataSyncTaskHandler> {

    public static final String USER_NAMESPACE = "users";
    public static final String LIST_NAMESPACE = "lists";

    public void listenKernelSettings(@Observes KernelSettings kernelSettings) {
        init();
    }

    @Override
    public String getNamespace() {
        return LIST_NAMESPACE;
    }

    @Override
    public AddressBookResponse putAtABS(ListDataSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotNull(task.getListData(), "List Data");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot put List Data to ABS for task[%s]", task.toString()), e);
        }

        return ABSv3Command.with(addressBookSettings, task)
                .put(this.addressBookClient,
                        servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId,
                        null,
                        task.getListData());
    }

    @Override
    public AddressBookResponse postAddAtABS(ListDataSyncTask task) throws SyncServiceException {
        return postAtABS(task, OP_ADD);
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(ListDataSyncTask task) throws SyncServiceException {
    	return postAtABS(task, OP_REMOVE);
    }
    
    private AddressBookResponse postAtABS(ListDataSyncTask task, String operation) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotNull(task.getListData(), "List Data");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot post List Data to ABS for task[%s]", task.toString()), e);
        }

        return ABSv3Command.with(addressBookSettings, task)
                .post(this.addressBookClient,
                        servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId,
                        operation,
                        task.getListData());
    }

    @Override
    public AddressBookResponse deleteFromABS(ListDataSyncTask task) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot delete List Data from ABS for task[%s]", task.toString()), e);
        }

        return ABSv3Command.with(addressBookSettings, task)
                .delete(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId);
    }

	@Override
	public void putAtSsms(ListDataSyncTask task) throws SyncServiceException {
		 SyncServiceUtils.validateNotNull(task, "task");
    	 SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
         SyncServiceUtils.validateNotNull(task.getListData(), "List Data");
	}

	@Override
	public void deleteFromSsms(ListDataSyncTask task) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
	}

	@Override
	public void postAtSsms(ListDataSyncTask task) throws SyncServiceException {
		// NO NEED TO IMPLEMENT THIS
	}

	@Override
	public AddressBookResponse getFromABS(ListDataSyncTask task) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
        try {
            userLoginId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
            throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
                    String.format("Cannot get lists from ABS for task[%s]", task.toString()), e);
        }

        String namespace = task.isUserNamespace() ? USER_NAMESPACE : LIST_NAMESPACE;
        String path = task.isUserNamespace() ? userLoginId + "/" + LIST_NAMESPACE : userLoginId;
        String query = null;

        return ABSv3Command.with(addressBookSettings, task)
                .get(addressBookClient,
                        this.servers,
                        namespace,
                        task.getTenantId(),
                        path,
                        query);
	}
}
