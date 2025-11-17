package com.kobil.ssms.kernel.logic.logic.user;

/**
 * 
 * @author Christian Valentin
 * @author Simon Kulessa
 * 
 * Exception is thrown, if an error occurs directly in the kernel user deletion logic
 * or if it fails deleting other things related to the user. 
 *
 */
public class KernelUserDeletionException extends Exception {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 7379582916605103356L;

	public KernelUserDeletionException(String message){
		super(message);
	}

	public KernelUserDeletionException(String message, Exception e){
		super(message, e);
	}
}