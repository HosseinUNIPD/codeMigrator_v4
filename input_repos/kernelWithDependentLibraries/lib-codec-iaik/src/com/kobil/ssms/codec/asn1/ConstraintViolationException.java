package com.kobil.ssms.codec.asn1;

/**
 * This exception is thrown if a constraint for a TLV structure was violated.
 * 
 * @author Christian Valentin
 * 
 */
public class ConstraintViolationException extends Exception {

	
	private static final long serialVersionUID = -8550294918471747642L;

	/**
	 * Creates an exception instance with no particular message.
	 */
	public ConstraintViolationException() {
		super();
	}

	/**
	 * Creates an exception instance with the given message.
	 * 
	 * @param message
	 *            The message string describing the reason for this exception.
	 */
	public ConstraintViolationException(String message) {
		super(message);
	}

}
