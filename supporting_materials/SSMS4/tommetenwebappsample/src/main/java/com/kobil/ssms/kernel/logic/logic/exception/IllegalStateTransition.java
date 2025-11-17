package com.kobil.ssms.kernel.logic.logic.exception;

import com.kobil.ssms.kernel.logic.logic.errors.SSMSErrorCodes;

/**
 * 
 * @author Simon Kulessa
 *
 */
public class IllegalStateTransition extends LogicLayerException {

    private static final long serialVersionUID = 1L;
	
	public IllegalStateTransition(String message, SSMSErrorCodes err, Throwable cause) {
		super(err, message, cause);
	}

	public IllegalStateTransition(String message, SSMSErrorCodes err) {
		super(err, message);
	}

}
