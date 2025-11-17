package com.kobil.ssms.kernel.logic.logic.permission;

/**
 * 
 * @author Roman Trenda
 */
public class RolePermissionAssignmentException extends Exception {

	private static final long serialVersionUID = 1L;

	public static enum ErrorCode {
		GENERAL_ERROR(0),
		MISSING_ROLE_PERMISSIONS(1),
		SAVING_ROLE_PERMISSIONS_FAILED(2);

		private int id;

		private ErrorCode(int id) {
			this.id=id;
		}
		
		public int getID() {
			return id;
		}
	}
	
	private ErrorCode errorCode;

	public RolePermissionAssignmentException(ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public RolePermissionAssignmentException(ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}
}
