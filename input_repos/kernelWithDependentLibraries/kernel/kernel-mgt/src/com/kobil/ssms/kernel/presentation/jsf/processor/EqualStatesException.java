package com.kobil.ssms.kernel.presentation.jsf.processor;

/**
 * 
 * This exception is thrown, if a certificate state transition is requested
 * but the new and the old state are equal.
 * 
 * @author Christian Valentin
 */
public class EqualStatesException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 811268890211338736L;
	
	
	public EqualStatesException(final String message){
		super(message);
	}
	
	public EqualStatesException(final Throwable e){
		super(e);
	}

	public EqualStatesException(final String message, final Throwable e){
		super(message, e);
	}

}
