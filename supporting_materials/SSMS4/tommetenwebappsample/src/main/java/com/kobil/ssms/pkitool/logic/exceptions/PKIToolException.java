package com.kobil.ssms.pkitool.logic.exceptions;

/** PKI Tool Exception class
  * 
  * @author Simon Kulessa
  */
public class PKIToolException extends Exception {

	private static final long serialVersionUID = 1L;
	private ReturnValues error;
	private String message;
	
	
	public PKIToolException(final ReturnValues error, final String message){
		super(message);
		this.error = error;
		this.message = message;
	}

	public PKIToolException(final ReturnValues error, final Throwable e){
		super(e);
		this.error = error;
	}	

	public PKIToolException(final ReturnValues error, final String message, final Throwable e){
		super(message, e);
		this.error = error;
		this.message = message;
	}

	/** Returns the ReturnValue
	  *
	  * @return		ReturnValue
	  */
	public ReturnValues getReturnValue() {
		return this.error;
	}

	/** Returns the localized error message or 
	  * the enum name if no localization was found.
	  */
	public String getLocalizedMessage() {
		
		if (message == null) {
			return error.name();
		} else {
			return error.name() + ": " + message;			
		}
	}
}
