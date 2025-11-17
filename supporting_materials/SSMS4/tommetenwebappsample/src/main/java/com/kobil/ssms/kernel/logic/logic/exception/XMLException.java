package com.kobil.ssms.kernel.logic.logic.exception;

/**
 * This exception is thrown when a problem occurred while working with an XML
 * file.
 * 
 * @author Lucas Satabin
 * 
 */
public class XMLException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message
     * @param cause
     */
    public XMLException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * @param message
     */
    public XMLException(String message) {
        super(message);
    }

}
