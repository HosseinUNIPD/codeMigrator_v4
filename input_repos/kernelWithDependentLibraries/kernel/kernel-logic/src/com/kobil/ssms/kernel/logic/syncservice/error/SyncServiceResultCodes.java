package com.kobil.ssms.kernel.logic.syncservice.error;

import com.kobil.ssms.kernel.logic.errors.SSMSErrorCodes;

/**
 * 
 * @author Tarana Desai
 *
 */
public enum SyncServiceResultCodes implements SSMSErrorCodes {

	OK,
	CREATED,
	
	
	INVALID_DATA,
	NOT_FOUND,
	SERVICE_UNAVAILABLE,
	ABS_COMMUNICATION_ERROR,
	ABS_SYNC_NOT_ENABLED,
	INTERNAL_SERVER_ERROR

}