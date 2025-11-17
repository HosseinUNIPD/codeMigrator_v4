package com.kobil.ssms.kernel.logic.syncservice.user;

import java.io.UnsupportedEncodingException;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListID;
import com.kobil.ssms.kernel.logic.syncservice.user.commands.ABSv3Command;
import com.kobil.ssms.kernel.logic.syncservice.user.dto.UserAffiliations;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.util.UriUtils;

/**
 * @author Tarana Desai
 */
@ApplicationScoped
public class UserAffiliationsSyncTaskHandler
        extends SsmsDataSyncTaskHandler<UserAffiliationsSyncTask, UserAffiliationsSyncTaskHandler> {

    public static final String AFFILIATIONS = "affiliations";

    @Inject
    UserManager userManager;

    @Override
    public String getNamespace() {
        return UserSyncTaskHandler.USER_NAMESPACE;
    }

	@Override
	public void putAtSsms(UserAffiliationsSyncTask task) throws SyncServiceException {
		checkUserExist(task);
        fillTenantLoginId(task);
    }

    @Override
	public void deleteFromSsms(UserAffiliationsSyncTask task) throws SyncServiceException {
		
		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
	}

	@Override
	public void postAtSsms(UserAffiliationsSyncTask task) throws SyncServiceException {
		checkUserExist(task);
		fillTenantLoginId(task);
	}

    @Override
    public AddressBookResponse putAtABS(UserAffiliationsSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNull(task.getAffiliations(), "affiliations");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot put User Affiliations to ABS for task[%s]", task.toString()), e);
		}
        
        String path = userLoginId + Constants.FORWARD_SLASH + AFFILIATIONS;
        String query = null;

        return ABSv3Command.with(addressBookSettings, task)
                .put(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        path,
                        query,
                        task.getAffiliations());
    }

    @Override
    public AddressBookResponse postAddAtABS(UserAffiliationsSyncTask task) throws SyncServiceException {
    	return postAtABS(task, OP_ADD);
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(UserAffiliationsSyncTask task) throws SyncServiceException {
    	return postAtABS(task, OP_REMOVE);
    }
    
    private AddressBookResponse postAtABS(UserAffiliationsSyncTask task, String operation) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getTenantId(), "ksTid");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNull(task.getAffiliations(), "affiliations");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot post User Affiliations to ABS for task[%s]", task.toString()), e);
		}
        
        String path = userLoginId + Constants.FORWARD_SLASH + AFFILIATIONS;
        
        return ABSv3Command.with(addressBookSettings, task)
                .post(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        path,
                        operation,
                        task.getAffiliations());
    }

	@Override
	public AddressBookResponse deleteFromABS(UserAffiliationsSyncTask task) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot delete User Affiliations from ABS for task[%s]", task.toString()), e);
		}

		return ABSv3Command.with(addressBookSettings, task).delete(this.addressBookClient, this.servers, getNamespace(),
				task.getTenantId(), userLoginId + Constants.FORWARD_SLASH + AFFILIATIONS);
	}

	@Override
	public AddressBookResponse getFromABS(UserAffiliationsSyncTask task) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
        try {
            userLoginId = UriUtils.urlEncode(task.getResourceId());
        } catch (UnsupportedEncodingException e) {
            throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
                    String.format("Cannot get user affiliations from ABS for task[%s]", task.toString()), e);
        }

        String path = userLoginId + Constants.FORWARD_SLASH + AFFILIATIONS;
        String query = null;

        return ABSv3Command.with(addressBookSettings, task)
                .get(addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        path,
                        query);
	}

	private void checkUserExist(UserAffiliationsSyncTask task) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
		SyncServiceUtils.validateNotNull(task.getAffiliations(), "affiliations");

		String userLoginId = task.getResourceId();

		KernelUser user;
		try {
			user = userManager.getUserByLoginId(userLoginId);
		} catch (KernelUserException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INVALID_DATA, e.getMessage());
		}

		if (user == null) {
			throw new SyncServiceException(SyncServiceResultCodes.NOT_FOUND,
					"User does not exist [userId: " + userLoginId + "].");
		}
	}

	private void fillTenantLoginId(UserAffiliationsSyncTask task) {
		UserAffiliations userAffiliations = task.getAffiliations();

		fillTenantLoginId(userAffiliations.getBroadcastListsMember(), task.getTenantId());
		fillTenantLoginId(userAffiliations.getBroadcastListsSender(), task.getTenantId());
		fillTenantLoginId(userAffiliations.getChatGroupsMember(), task.getTenantId());
		fillTenantLoginId(userAffiliations.getContactListsAccessor(), task.getTenantId());
		fillTenantLoginId(userAffiliations.getContactListsMember(), task.getTenantId());
	}

	private void fillTenantLoginId(List<ListID> listIds, String tenantId) {
		if (listIds != null) {
			listIds.forEach(listId -> listId.setEcoId(tenantId));
		}
	}
}