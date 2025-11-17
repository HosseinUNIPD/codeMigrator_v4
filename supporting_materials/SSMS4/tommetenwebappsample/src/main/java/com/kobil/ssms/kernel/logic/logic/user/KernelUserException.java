package com.kobil.ssms.kernel.logic.logic.user;

/**
 * 
 * @author Roman Trenda
 * 
 * Exception is thrown, if an error occurs directly in the kernel user logic. 
 *
 */
public class KernelUserException extends Exception {
	
	private static final long serialVersionUID = 1L;

	public static enum ErrorCode {
		OK(0), // No error.
		GENERAL_ERROR(1), // General error.
		ADDING_USER_FAILED(2), // Adding a user failed.
		DELETING_USER_FAILED(3), // Deleting a user failed.
		USERID_INVALID(4), // Invalid user.
		USER_NOT_FOUND(5),
		USERID_CHANGE_NOT_ALLOWED(6),
		USER_ALREADY_EXISTS(7), 
		USER_DELETION_PROHIBITED(8),
		FILTER_INVALID(9),
		ORDER_FIELD_INVALID(10);

		private int id;

		private ErrorCode(int id) {
			this.id = id;
		}

		public int getID() {
			return id;
		}
	}

	private ErrorCode errorCode;

	public KernelUserException(ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public KernelUserException(ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}
}