package com.kobil.ssms.kernel.logic.logic.exception;

/**
 * Exception class for the controller module 
 * 
 * @author Simon Kulessa
 *
 */
public class ControllerException extends Exception {

	private static final long serialVersionUID = 1L;

	public ControllerException(final String message){
		super(message);
	}
	
	public ControllerException(final Throwable e){
		super(e);
	}

	public ControllerException(final String message, final Throwable e){
		super(message, e);
	}
}
