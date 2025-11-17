package com.kobil.ssms.kernel.logic.logic.codec;


/**
 * Thrown if a code is recognized as being corrupted for instance
 * due to transmission errors.
 *
 * @author Volker Roth
 * @see Base64
 */
public class CorruptedCodeException extends Exception {
	private static final long serialVersionUID = 6814689227366705578L;

	/**
      * Creates an exception instance with no particular message.
      */
     public CorruptedCodeException() {
    	 super();
     }
     
     /**
      * Creates an exception instance with the given message.
      *
      * @param message The message string describing the reason for
      *   this exception.
      */
     CorruptedCodeException(String message, Throwable e) {
    	 super(message, e);
     }     


 }
