package com.kobil.ssms.kernel.logic.logic.userrolemgt;

/**
 * 
 * @author Roman Trenda
 */
public class UserRoleMgtLogicException extends Exception {

	private static final long serialVersionUID = 1L;

	public static enum UserRoleMgtErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		ROLE_DOES_NOT_EXIST(2),
		FAILED_GETTING_ROLE(3),
		USER_DOES_NOT_EXIST(4),
		FAILED_GETTING_USER_ROLES(5),
		USER_ALREADY_HAS_NO_ACCESS_AUTH(6),
		ROLEID_INVALID(7),
		USERID_INVALID(8)
		;

		private int id;

		private UserRoleMgtErrorCode(int id) {
			this.id=id;
		}
		
		public int getID() {
			return id;
		}
	}
	
	private UserRoleMgtErrorCode errorCode;

	public UserRoleMgtLogicException(UserRoleMgtErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public UserRoleMgtLogicException(UserRoleMgtErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public UserRoleMgtErrorCode getErrorCode() {
		return errorCode;
	}
}
