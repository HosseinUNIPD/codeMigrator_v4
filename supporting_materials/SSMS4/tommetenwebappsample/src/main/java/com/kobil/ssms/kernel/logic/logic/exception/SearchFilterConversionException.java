package com.kobil.ssms.kernel.logic.logic.exception;

public class SearchFilterConversionException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message
     * @param cause
     */
    public SearchFilterConversionException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * @param message
     */
    public SearchFilterConversionException(String message) {
        super(message);
    }
}
