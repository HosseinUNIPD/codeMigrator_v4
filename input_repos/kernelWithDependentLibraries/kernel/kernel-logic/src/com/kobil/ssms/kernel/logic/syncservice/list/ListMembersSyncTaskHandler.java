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
 * @author Dmitro Yakovenko
 *
 */
@ApplicationScoped
public class ListMembersSyncTaskHandler extends SsmsDataSyncTaskHandler<ListMembersSyncTask, ListMembersSyncTaskHandler> {

	static final String MEMBERS = "members";
	static final String DATA_KEY = "data";

	@Override
	public String getNamespace() {
		return ListDataSyncTaskHandler.LIST_NAMESPACE;
	}

	@Override
	public void putAtSsms(ListMembersSyncTask task) {
		fillTenantLoginId(task);
	}

	@Override
	public void postAtSsms(ListMembersSyncTask task) {
		fillTenantLoginId(task);
	}

	@Override
	public void deleteFromSsms(ListMembersSyncTask task) {
		// NO NEED TO IMPLEMENT THIS
	}

	@Override
	public AddressBookResponse putAtABS(ListMembersSyncTask task) throws SyncServiceException {

		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
		SyncServiceUtils.validateNotNull(task.getMembers(), "members");
		SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");
		
        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot put List Members to ABS for task[%s]", task.toString()), e);
        }
		
		List<UserID> members = task.getMembers();
		
		fillTenantLoginId(task);
				
		String path = listId + Constants.FORWARD_SLASH + MEMBERS;
		String query = null;
		
		return ABSv3Command.with(addressBookSettings, task)
				.put(addressBookClient,
						servers,
						getNamespace(),
						task.getTenantId(),
						path,
						query,
						members);
	}

	@Override
	public AddressBookResponse postAddAtABS(ListMembersSyncTask task) throws SyncServiceException {
		return postAtABS(task, OP_ADD);
	}
	
	@Override
	public AddressBookResponse postRemoveAtABS(ListMembersSyncTask task) throws SyncServiceException {
		return postAtABS(task, OP_REMOVE);
	}
	
	
	private AddressBookResponse postAtABS(ListMembersSyncTask task, String operation) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");
		SyncServiceUtils.validateNotNull(task.getMembers(), "members");
		SyncServiceUtils.validateNotEmpty(servers, "ABS Servers");
		
        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot post List Members to ABS for task[%s]", task.toString()), e);
        }
		
		List<UserID> members = task.getMembers();
		
		String path = listId + Constants.FORWARD_SLASH + MEMBERS;
		
		return ABSv3Command.with(addressBookSettings, task)
				.post(addressBookClient,
						servers,
						getNamespace(),
						task.getTenantId(),
						path,
						operation,
						members);
	}

	@Override
	public AddressBookResponse deleteFromABS(ListMembersSyncTask task) throws SyncServiceException {

		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "listId");

        String listId;
        try {
        	listId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
        	throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
        			String.format("Cannot delete List Members from ABS for task[%s]", task.toString()), e);
        }

		return ABSv3Command.with(addressBookSettings, task).delete(addressBookClient, servers, getNamespace(),
				task.getTenantId(), listId + Constants.FORWARD_SLASH + MEMBERS);
	}

	@Override
	public AddressBookResponse getFromABS(ListMembersSyncTask task) throws SyncServiceException {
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

		String path = userLoginId + Constants.FORWARD_SLASH + MEMBERS;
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

	private void fillTenantLoginId(ListMembersSyncTask task) {
		if (task != null) {
			List<UserID> members = task.getMembers();
			if (members != null) {
				members.forEach(member -> member.setEcoId(task.getTenantId()));
			}
		}
	}
}