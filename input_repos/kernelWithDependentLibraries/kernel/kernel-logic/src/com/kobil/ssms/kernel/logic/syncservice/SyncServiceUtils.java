package com.kobil.ssms.kernel.logic.syncservice;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import com.kobil.ssms.kernel.logic.syncservice.error.SyncServiceResultCodes;
import com.kobil.ssms.kernel.logic.syncservice.exception.SyncServiceException;

/**
 * @author Tarana Desai
 */
public class SyncServiceUtils {

    public static final long SYNC_RESPONSE_WAIT_TIME = (new Long(20000)).longValue(); // this initialization allows unit-tests to decrease the value, so the tests can be run faster.
    public static final String CANT_ENQUEUE_TASK_ABS_DISABLED_MSG = "can't enqueue task. AddressBook Synchronization is disabled.";
    public static final String CANT_ENQUEUE_RESPONSE_ABS_DISABLED_MSG = "can't enqueue response. AddressBook Synchronization is disabled.";
    public static final String ABS_SYNC_DISABLED_MSG = "AddressBook Synchronization is disabled. Enable it by providing AddressBook Server Configuration in Administration -> Advanced Settings tab.";

    /**
     * generate unique identification.
     *
     * @return
     */
    public static final String getUniqueId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    public static final boolean isNullOrEmpty(String param) throws SyncServiceException {
        if (param == null || param.trim().isEmpty()) {
        	return true;
        } else {
        	return false;
        }
    }
    
    public static final boolean isNotNullAndEmpty(String param) throws SyncServiceException {
        if (param != null && !param.trim().isEmpty()) {
        	return true;
        } else {
        	return false;
        }
    }

    public static final void validateNotNull(Object param, String errorMessage, SyncServiceResultCodes errorCode) throws SyncServiceException {
        if (param == null) {
            throw new SyncServiceException(errorCode, errorMessage);
        }
    }

    public static final void validateNotNull(Object param, String paramName) throws SyncServiceException {
        if (param == null) {
            throw new SyncServiceException(SyncServiceResultCodes.INVALID_DATA, "Error, " + paramName + " is null");
        }
    }

    public static final void validateNotNullEmpty(String param, String paramName) throws SyncServiceException {
        if (param == null || param.isEmpty()) {
            throw new SyncServiceException(SyncServiceResultCodes.INVALID_DATA, "Error, " + paramName + " is null or empty");
        }
    }

    public static final void validateNotNullEmpty(Map<?, ?> param, String paramName) throws SyncServiceException {
        if (param == null || param.isEmpty()) {
            throw new SyncServiceException(SyncServiceResultCodes.INVALID_DATA, "Error, " + paramName + " is null or empty");
        }
    }

    public static void validateNotEmpty(Collection<?> collection, String collectionName) throws SyncServiceException {
        if (collection == null || collection.isEmpty()) {
            throw new SyncServiceException(SyncServiceResultCodes.INTERNAL_SERVER_ERROR,
                    "Error, collection " + collectionName + " list is null or empty");
        }
    }
}
