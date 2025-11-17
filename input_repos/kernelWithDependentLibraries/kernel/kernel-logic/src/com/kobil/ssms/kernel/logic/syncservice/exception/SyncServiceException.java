package com.kobil.ssms.kernel.logic.syncservice.exception;

import com.kobil.ssms.kernel.logic.errors.SSMSErrorCodes;

public class SyncServiceException extends Exception {

    private static final long serialVersionUID = 1L;

	private SSMSErrorCodes errorCode;    

	public SyncServiceException(SSMSErrorCodes err, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = err;
    }

       
    public SyncServiceException(SSMSErrorCodes err, String message) {
        super(message);
        this.errorCode = err;
    }
    
	
	public SSMSErrorCodes getErrorCode() {
		return this.errorCode;
	}    
}
