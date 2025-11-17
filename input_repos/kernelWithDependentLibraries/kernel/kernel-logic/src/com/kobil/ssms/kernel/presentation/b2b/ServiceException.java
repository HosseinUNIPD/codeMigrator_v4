package com.kobil.ssms.kernel.presentation.b2b;

/**
 * This exception indicates that the service could not be processed.
 * 
 * @author Jens Zoerkler
 * 
 */
public class ServiceException extends Exception {

	private static final long serialVersionUID = 1L;

	public static enum Reason {
		UNSPECIFIED, OVERLOAD, OFFLINE
	}

	private Reason reason = Reason.UNSPECIFIED;

	/**
	 * Creates a new {@link ServiceException}.
	 * 
	 * @param name
	 *            service name.
	 * @param message
	 *            error message.
	 */
	public ServiceException(String message) {
		super("Could not process the service: " + message);
	}

	public ServiceException(String message, Reason reason) {
		super("Could not process the service: " + message);
		this.reason = reason;
	}

	/**
	 * Creates a new {@link ServiceException}.
	 * 
	 * @param name
	 *            service name.
	 * @param message
	 *            error message.
	 * @param inner
	 *            inner exception
	 */
	public ServiceException(String message, Throwable inner) {
		super("Could not process the service: " + message, inner);
	}

	public ServiceException(String message, Throwable inner, Reason reason) {
		super("Could not process the service: " + message, inner);
		this.reason = reason;
	}
	
	public Reason getReason() {
		return reason;
	}	

}
