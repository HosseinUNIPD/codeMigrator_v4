package com.kobil.ssms.kernel.logic.syncservice.user;

import java.io.UnsupportedEncodingException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.log4j.Logger;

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
public class UserSyncTaskHandler extends SsmsDataSyncTaskHandler<UserDataSyncTask, UserSyncTaskHandler> {

    private static final Logger LOGGER = Logger.getLogger(UserSyncTaskHandler.class);

    public static final String USER_NAMESPACE = "users";

    @Inject
    UserManager userManager;

    @Override
    public String getNamespace() {
        return USER_NAMESPACE;
    }

	@Override
	public void putAtSsms(UserDataSyncTask task) throws SyncServiceException {

		SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNull(task.getUserData(), "userData");
        SyncServiceUtils.validateNotNullEmpty(task.getUserData().getUserType(), "userType");
	        
        String userLoginId = task.getResourceId();

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("putAtSsms: userLoginId=" + userLoginId);
        }

        try {
            KernelUser user = userManager.getUserByLoginId(userLoginId);

            if (user == null) {
                String uid = userManager.addUser(userLoginId);
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug("SSMS success: method=addUser, userId=" + userLoginId + ", uid=" + uid);
                }
            } else {
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug(
                        "SSMS success: method=addUser, userId=" + userLoginId + ", message=User already exist.");
                }
            }
        } catch (KernelUserException e) {
            throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR, "Error, adding User [ userId:" + userLoginId+"]", e);
        }
	}

	@Override
	public void deleteFromSsms(UserDataSyncTask task) throws SyncServiceException {
		
		 SyncServiceUtils.validateNotNull(task, "task");
		 SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");

        String userLoginId = task.getResourceId();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("deleteFromSsms: userLoginId=" + userLoginId);
        }

		try {
			boolean isUserDeleted = userManager.removeUserByLoginId(userLoginId, false);
	    	if(isUserDeleted == false) {
	            throw new SyncServiceException(SyncServiceResultCodes.NOT_FOUND,
	                    "Cannot delete User[userId: " + userLoginId + "].");
	    	}

		} catch (KernelUserException e) {
            throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
                    "Cannot delete User[userId: " + userLoginId + "].");
		}
    	
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("SSMS success: method=deleteUser, userId=" + userLoginId);
        }	   
	}
    
    @Override
	public void postAtSsms(UserDataSyncTask task) throws SyncServiceException {
    	// NO NEED TO IMPLEMENT THIS
		
	}

    @Override
    public AddressBookResponse putAtABS(UserDataSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNull(task.getUserData(), "userData");
        SyncServiceUtils.validateNotNullEmpty(task.getUserData().getUserType(), "userType");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot put User to ABS for task[%s]", task.toString()), e);
		}                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                
			
		String query = null;

        return ABSv3Command.with(addressBookSettings, task)
                .put(addressBookClient,
                        this.servers, 
                        getNamespace(),
                        task.getTenantId(),
                        userLoginId,
                        query,
                        task.getUserData());
    }

    @Override
    public AddressBookResponse postAddAtABS(UserDataSyncTask task) throws SyncServiceException {
        return postAtABS(task, OP_ADD);
    }
    
    @Override
    public AddressBookResponse postRemoveAtABS(UserDataSyncTask task) throws SyncServiceException {
    	return postAtABS(task, OP_REMOVE);
    }
    
    private AddressBookResponse postAtABS(UserDataSyncTask task, String operation) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotNull(task.getUserData(), "userData");
        SyncServiceUtils.validateNotNullEmpty(task.getUserData().getUserType(), "userType");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot post User to ABS for task[%s]", task.toString()), e);
		}                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                
			
        return ABSv3Command.with(addressBookSettings, task)
                .post(addressBookClient,
                        this.servers, 
                        getNamespace(),
                        task.getTenantId(),
                        userLoginId,
                        operation,
                        task.getUserData());
    }

    @Override
    public AddressBookResponse deleteFromABS(UserDataSyncTask task) throws SyncServiceException {

        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");
        SyncServiceUtils.validateNotEmpty(this.servers, "ABS Servers");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot delete User from ABS for task[%s]", task.toString()), e);
		}     

        return ABSv3Command.with(addressBookSettings, task)
                .delete(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        userLoginId);
    }

    @Override
    public AddressBookResponse getFromABS(UserDataSyncTask task) throws SyncServiceException {
        SyncServiceUtils.validateNotNull(task, "task");
        SyncServiceUtils.validateNotNullEmpty(task.getResourceId(), "userId");

        String userLoginId;
		try {
			userLoginId = UriUtils.urlEncode(task.getResourceId());
		} catch (UnsupportedEncodingException e) {
			throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
					String.format("Cannot get User from ABS for task[%s]", task.toString()), e);
		}   

        return ABSv3Command.with(addressBookSettings, task)
                .get(this.addressBookClient,
                        this.servers,
                        getNamespace(),
                        task.getTenantId(),
                        userLoginId, null);
    }
}
