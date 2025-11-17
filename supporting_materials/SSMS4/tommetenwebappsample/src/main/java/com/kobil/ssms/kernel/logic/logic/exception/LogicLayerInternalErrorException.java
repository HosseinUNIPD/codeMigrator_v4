package com.kobil.ssms.kernel.logic.logic.exception;


/**
 * This exception should not be thrown outside the server. It is a severe error that
 * must be encapsulated by services like web services etc. that provide client
 * information about this error. 
 * 
 * 
 * @author Christian Valentin
 *
 */
public class LogicLayerInternalErrorException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param message
     * @param cause
     */
    public LogicLayerInternalErrorException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * @param message
     */
    public LogicLayerInternalErrorException(String message) {
        super(message);
    }
}
