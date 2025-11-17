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

/**
 * 
 * @author Kostiantyn Shcheniatskyi
 *
 */
@ApplicationScoped
public class ListSendersSyncTaskHandler extends SsmsDataSyncTaskHandler<ListSendersSyncTask, ListSendersSyncTaskHandler> {
	
	static final String SENDERS = "senders";
	static final String DATA_KEY = "data";

    @Override
    public String getNamespace() {
        return ListDataSyncTaskHandler.LIST_NAMESPACE;
    }

    @Override
    public AddressBookResponse putAtABS(ListSendersSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotNull(task.getSenders(), "senders");
        SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot put List Senders to ABS for task[%s]", task.toString()), e);
        }
        
        List<UserID> senders = task.getSenders();

        String path = listId + Constants.FORWARD_SLASH + SENDERS;
        String query = null;

        return ABSv3Command.with(addressBookSettings, task)
				.put(addressBookClient,
					 servers,
					 getNamespace(),
					 task.getTenantId(),
					 path,
					 query,
					 senders);
    }

    @Override
    public AddressBookResponse postAddAtABS(ListSendersSyncTask task) throws SyncServiceException {
        return postAtABS(task, OP_ADD);
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(ListSendersSyncTask task) throws SyncServiceException {
    	return postAtABS(task, OP_REMOVE);
    }
    
    private AddressBookResponse postAtABS(ListSendersSyncTask task, String operation) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotNull(task.getSenders(), "senders");
        SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot post List Senders to ABS for task[%s]", task.toString()), e);
        }
        
        List<UserID> senders = task.getSenders();

        String path = listId + Constants.FORWARD_SLASH + SENDERS;

        return ABSv3Command.with(addressBookSettings, task)
				.post(addressBookClient,
					 servers,
					 getNamespace(),
					 task.getTenantId(),
					 path,
					 operation,
					 senders);
    }

    @Override
    public AddressBookResponse deleteFromABS(ListSendersSyncTask task) throws SyncServiceException {
        
    	SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
        SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");

    	String listId;
    	try {
    		listId = UriUtils.urlEncode(task.getResourceId());
    	} catch (UnsupportedEncodingException e) {
    		throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
    				String.format("Cannot delete List Senders from ABS for task[%s]", task.toString()), e);
    	}
    	
        return ABSv3Command.with(addressBookSettings, task)
                .delete(addressBookClient,
                        servers,
                        getNamespace(),
                        task.getTenantId(),
                        listId + Constants.FORWARD_SLASH + SENDERS);
    }

	@Override
	public void putAtSsms(ListSendersSyncTask task) {
		fillTenantLoginId(task);
	}

	@Override
	public void deleteFromSsms(ListSendersSyncTask task) {
		// NO NEED TO IMPLEMENT THIS
	}

	@Override
	public void postAtSsms(ListSendersSyncTask task) {
		fillTenantLoginId(task);
	}

	@Override
	public AddressBookResponse getFromABS(ListSendersSyncTask task) throws SyncServiceException {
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

		String path = userLoginId + Constants.FORWARD_SLASH + SENDERS;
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

	private void fillTenantLoginId(ListSendersSyncTask task) {
		if (task != null) {
			List<UserID> senders = task.getSenders();
			if (senders != null) {
				senders.forEach(sender -> sender.setEcoId(task.getTenantId()));
			}
		}
	}
}
