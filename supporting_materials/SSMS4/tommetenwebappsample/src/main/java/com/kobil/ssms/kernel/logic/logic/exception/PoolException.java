package com.kobil.ssms.kernel.logic.logic.exception;

/**
 * This exception is thrown when a problem occurred while working the pool.
 * 
 * @author Jens Zoerkler
 * 
 */
public class PoolException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message
     * @param cause
     */
    public PoolException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * @param message
     */
    public PoolException(String message) {
        super(message);
    }

}
