package com.kobil.ssms.kernel.logic.logic.exception;

/**
 * This exception is thrown if a function argument
 * is out of the expected range (null, to large, to small etc.)
 * 
 * @author Christian Valentin
 *
 */
public class WrongArgumentException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message
     * @param cause
     */
    public WrongArgumentException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * @param message
     */
    public WrongArgumentException(String message) {
        super(message);
    }
}
