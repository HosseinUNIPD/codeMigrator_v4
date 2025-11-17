package com.kobil.ssms.kernel.logic.syncservice.list;

import java.io.UnsupportedEncodingException;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.syncservice.user.commands.ABSv3Command;
import com.kobil.ssms.kernel.logic.util.UriUtils;

@ApplicationScoped
public class ListAccessorsSyncTaskHandler extends SsmsDataSyncTaskHandler<ListAccessorsSyncTask, ListAccessorsSyncTaskHandler> {

    static final String ACCESSORS = "accessors";
    static final String DATA_KEY = "data";

    @Override
    public String getNamespace() {
        return ListDataSyncTaskHandler.LIST_NAMESPACE;
    }

    @Override
    public AddressBookResponse putAtABS(ListAccessorsSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotNull(task.getAccessors(), "acessors");
        SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");

        String listId;
		try {
			listId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot put List Accessors to ABS for task[%s]", task.toString()), e);
		}
		
        List<UserID> accessors = task.getAccessors();

        return ABSv3Command.with(addressBookSettings, task)
                .put(addressBookClient,
                        servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId + Constants.FORWARD_SLASH + ACCESSORS,
                        null,
                        accessors);
    }

    @Override
    public AddressBookResponse postAddAtABS(ListAccessorsSyncTask task) throws SyncServiceException {
        return postAtABS(task, OP_ADD);
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(ListAccessorsSyncTask task) throws SyncServiceException {
    	return postAtABS(task, OP_REMOVE);
    }
    
    private AddressBookResponse postAtABS(ListAccessorsSyncTask task, String operation) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getTenantId(), "ksTid");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotNull(task.getAccessors(), "acessors");
        SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");

        String listId;
		try {
			listId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot post List Accessors to ABS for task[%s]", task.toString()), e);
		}
		
        List<UserID> accessors = task.getAccessors();

        return ABSv3Command.with(addressBookSettings, task)
                .post(addressBookClient,
                        servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId + Constants.FORWARD_SLASH + ACCESSORS,
                        operation,
                        accessors);
    }

    @Override
    public AddressBookResponse deleteFromABS(ListAccessorsSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot delete List Accessors from ABS for task[%s]", task.toString()), e);
        }
        
        return ABSv3Command.with(addressBookSettings, task)
                .delete(addressBookClient,
                        servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId + Constants.FORWARD_SLASH + ACCESSORS);
    }

    @Override
    public void putAtSsms(ListAccessorsSyncTask task) {
        fillTenantLoginId(task);
    }

    @Override
    public void deleteFromSsms(ListAccessorsSyncTask task) {
        // NO NEED TO IMPLEMENT THIS
    }

    @Override
    public void postAtSsms(ListAccessorsSyncTask task) {
        fillTenantLoginId(task);
    }

	@Override
	public AddressBookResponse getFromABS(ListAccessorsSyncTask task) throws SyncServiceException {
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

		String path = userLoginId + Constants.FORWARD_SLASH + ACCESSORS;
        String query = null;
        
		MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
		headers.add("prefer", "return=minimal");

        return ABSv3Command.with(addressBookSettings, task)
                .get(addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        path,
                        query,
                        headers);
	}

    private void fillTenantLoginId(ListAccessorsSyncTask task) {
        if (task != null) {
            List<UserID> accessors = task.getAccessors();
            if (accessors != null) {
                accessors.forEach(accessor -> accessor.setEcoId(task.getTenantId()));
            }
        }
    }
}