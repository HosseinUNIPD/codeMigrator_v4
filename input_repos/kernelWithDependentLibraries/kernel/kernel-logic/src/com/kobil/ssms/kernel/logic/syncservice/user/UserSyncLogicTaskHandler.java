package com.kobil.ssms.kernel.logic.syncservice.user;

import java.io.UnsupportedEncodingException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.commands.ABSv3Command;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.util.UriUtils;

/**
 * @author Tarana Desai
 */
@ApplicationScoped
public class UserSyncLogicTaskHandler extends SsmsDataSyncTaskHandler<UserDataSyncLogicTask, UserSyncLogicTaskHandler> {

    public static final String USER_NAMESPACE = "users";

    @Inject
    UserManager userManager;

    @Override
    public String getNamespace() {
        return USER_NAMESPACE;
    }

    @Override
    public AddressBookResponse deleteFromABS(UserDataSyncLogicTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot delete User Data from ABS for task[%s]", task.toString()), e);
		}

        return ABSv3Command.with(addressBookSettings, task)
                .delete(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        userLoginId);
    }

    @Override
    public AddressBookResponse putAtABS(UserDataSyncLogicTask task) throws SyncServiceException {
        return null;
    }

    @Override
    public AddressBookResponse postAddAtABS(UserDataSyncLogicTask task) throws SyncServiceException {
        return null;
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(UserDataSyncLogicTask task) throws SyncServiceException {
        return null;
    }

	@Override
	public void putAtSsms(UserDataSyncLogicTask task) throws SyncServiceException {
		// Do Nothing
	}

	@Override
	public void deleteFromSsms(UserDataSyncLogicTask task) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
	}

	@Override
	public void postAtSsms(UserDataSyncLogicTask task) throws SyncServiceException {
		// NO NEED TO IMPLEMENT THIS
		
	}

	@Override
	public AddressBookResponse getFromABS(UserDataSyncLogicTask task) throws SyncServiceException {
		return null;
	}
}
