package com.kobil.ssms.kernel.logic.logic.licencing;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Alberstadt
 * @author Christian Valentin, FlexSecure GmbH (Kobil Group)
 *
 */
public class LicenceException extends RuntimeException {

	public enum LicenceErrorCode {
		
		ERROR_CUSTOMER_MISMATCH,
		ERROR_INVALID_SIGNATURE,
		ERROR_GENERAL_ERROR
	}
	
	private LicenceErrorCode errorCode;
	
	private static final long serialVersionUID = 1L;
	
	public LicenceException(String s) {
		super(s);
		this.errorCode = LicenceErrorCode.ERROR_GENERAL_ERROR;
	}
	
	public LicenceException(String s, LicenceErrorCode ec) {
		super(s);
		this.errorCode = ec;
	}
	
	public LicenceException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = LicenceErrorCode.ERROR_GENERAL_ERROR;
    }
	
	public LicenceException(String message, LicenceErrorCode ec, Throwable cause) {
		 super(message, cause);
	     this.errorCode = ec;
	}
	
	public LicenceErrorCode getErrorCode() {
		return this.errorCode;
	}
}
