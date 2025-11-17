package com.kobil.ssms.kernel.logic.logic.exception;

import com.kobil.ssms.kernel.logic.logic.errors.SSMSErrorCodes;

/**
 * 
 * @author Simon Kulessa
 *
 */
public class LogicLayerException extends Exception {

    private static final long serialVersionUID = 1L;

	private SSMSErrorCodes errorCode;    

	
    public LogicLayerException(SSMSErrorCodes err, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = err;
    }

       
    public LogicLayerException(SSMSErrorCodes err, String message) {
        super(message);
        this.errorCode = err;
    }
    
	
	public SSMSErrorCodes getErrorCode() {
		return this.errorCode;
	}    
}
