package com.kobil.ssms.kernel.logic.syncservice.user;

import java.io.UnsupportedEncodingException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceUtils;
import com.kobil.ssms.kernel.logic.syncservice.client.AddressBookResponse;
import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;
import com.kobil.ssms.kernel.logic.syncservice.user.commands.ABSv3Command;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.util.UriUtils;

/**
 * @author Tarana Desai
 */
@ApplicationScoped
public class UserAttributesSyncTaskHandler
        extends SsmsDataSyncTaskHandler<UserAttributesSyncTask, UserAttributesSyncTaskHandler> {

    public static final String ATTRIBUTE_SUFFIX = "Attributes";

    public static final String ATTRIBUTES = "attributes";

    public static final String ATTRIBUTE_TYPE = "attributeType";

    @Inject
    UserManager userManager;

    @Override
    public String getNamespace() {
        return UserSyncTaskHandler.USER_NAMESPACE;
    }

    @Override
	public boolean isABSSyncNeedToSkip(UserAttributesSyncTask task, SyncServiceException ex) throws SyncServiceException {
    	//if the user does not exist in SSMS, handler should send OK success response and skip deletion of user attributes from ABS
    	if (SyncServiceResultCodes.NOT_FOUND == ex.getErrorCode()) {
    		this.sendSuccessResponse(task, SyncServiceResultCodes.OK);
    		return true;
    	} else {
    		throw ex;
    	}
	}

	@Override
	public void putAtSsms(UserAttributesSyncTask task) throws SyncServiceException {

    	SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNullEmpty(task.getAttributeType(), "attribute type");
        SyncServiceUtils.validateNotNullEmpty(task.getUserAttributes(), "attribute data");

        String userLoginId = task.getResourceId();

        KernelUser user = null;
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

	@Override
	public void deleteFromSsms(UserAttributesSyncTask task) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
		
		String userLoginId = task.getResourceId();
		KernelUser user = null;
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

	@Override
	public void postAtSsms(UserAttributesSyncTask task) throws SyncServiceException {
		// NO NEED TO IMPLEMENT THIS
	}

    @Override
    public AddressBookResponse putAtABS(UserAttributesSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNullEmpty(task.getAttributeType(), "attribute type");
        SyncServiceUtils.validateNotNullEmpty(task.getUserAttributes(), "attribute data");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot put User Attributes to ABS for task[%s]", task.toString()), e);
		}
		
        String path = userLoginId + "/" + ATTRIBUTES;
        String query = ATTRIBUTE_TYPE + "=" + task.getAttributeType();

        return ABSv3Command.with(addressBookSettings, task)
                .put(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        path,
                        query,
                        task.getUserAttributes());
    }
    
    @Override
    public AddressBookResponse postAddAtABS(UserAttributesSyncTask task) throws SyncServiceException {
    	return  postAtABS(task, OP_ADD);
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(UserAttributesSyncTask task) throws SyncServiceException {
    	return  postAtABS(task, OP_REMOVE);
    }

    private AddressBookResponse postAtABS(UserAttributesSyncTask task, String operation) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNullEmpty(task.getAttributeType(), "attribute type");
        SyncServiceUtils.validateNotNullEmpty(task.getUserAttributes(), "attribute data");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot post User Attributes to ABS for task[%s]", task.toString()), e);
		}
		
        String path = userLoginId + "/" + ATTRIBUTES;
        String query = String.format("%s=%s&%s", ATTRIBUTE_TYPE, task.getAttributeType(), operation);

        return ABSv3Command.with(addressBookSettings, task)
                .post(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        path,
                        query,
                        task.getUserAttributes());
    }

    @Override
    public AddressBookResponse deleteFromABS(UserAttributesSyncTask task) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot delete User Attributes from ABS for task[%s]", task.toString()), e);
		}

		return ABSv3Command.with(addressBookSettings, task).delete(this.addressBookClient, this.servers, getNamespace(),
				task.getTenantId(), userLoginId + "/" + ATTRIBUTES + "?" + ATTRIBUTE_TYPE + "=" + task.getAttributeType());
    }

	@Override
	public AddressBookResponse getFromABS(UserAttributesSyncTask task) throws SyncServiceException {
		SyncServiceUtils.validateNotNull(task, "task");
		SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
		SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

		String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot get user attributes from ABS for task[%s]", task.toString()), e);
		}

		String path = userLoginId + "/" + ATTRIBUTES;
		String query = ATTRIBUTE_TYPE + "=" + task.getAttributeType();

		return ABSv3Command.with(addressBookSettings, task)
				.get(addressBookClient,
						this.servers,
						getNamespace(),
						task.getTenantId(),
						path,
						query);
	}
}
