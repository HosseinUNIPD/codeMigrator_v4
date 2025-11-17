package com.kobil.ssms.kernel.logic.logic.role;

/**
 * 
 * @author Roman Trenda
 * 
 * Exception is thrown, if an error occurs directly in the kernel user logic. 
 *
 */
public class KernelRoleException extends Exception {
	
	private static final long serialVersionUID = 1L;

	public static enum ErrorCode {
		OK(0), // No error.
		GENERAL_ERROR(1), // General error.
		ORDER_FIELD_INVALID(2);

		private int id;

		private ErrorCode(int id) {
			this.id = id;
		}

		public int getID() {
			return id;
		}
	}

	private ErrorCode errorCode;

	public KernelRoleException(ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public KernelRoleException(ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}
}