package com.kobil.ssms.pam;

public class PamLogicException extends Exception {

	private static final long serialVersionUID = 1L;

	public static enum PamErrorCode {
		OK(0) // No error.
		, GENERAL_ERROR(1) // General error.
		, USER_ALREADY_EXISTS_PAM(2) // User exists already in PAM.
		, USER_ALREADY_EXISTS_KERNEL(3) // User exists already in kernel.
		, USER_NOT_FOUND(4) // User not found kernel.
		, LOCKED(5) // User is locked.
		, UNLOCKED(6) // User is unlocked.
		, RETRIES_EXCEEDED(7) // Wrong password was entered too many times.
		, CRYPTING_ERROR(8) // An error occurred while crypting data.
		, HASHING_ERROR(9) // An error occurred while hashing data.
		, FILTER_INVALID(10) // The filter is invalid.
		, GENERATING_PASSWORD_FAILED(11) // The generating of a random password failed.
		, ERROR_ACCESSING_CA(12)
		, COMPILING_SDK_CONFIG_FAILED(13)
		, INVALID_PIN_FOR_CA(14)
		, COULD_NOT_DELETE_USER(15) // The user could not be deleted.
		, NOT_PAM_USER(17) // The user is not a PAM user.
		, INVALID_PASSWORD(18)  // The password is not valid.
		, USER_DELETION_PROHIBITED(19) // The deletion of the user is prohibited.
		, MISSING_PARAMETER_UID(20)  // parameter user id is missing
		, USERID_INVALID(21)
		, ORDER_FIELD_INVALID(22); //order field is invalid

		private int id;

		private PamErrorCode(int id) {
			this.id = id;
		}

		public int getID() {
			return id;
		}
	}

	private PamErrorCode errorCode;

	public PamLogicException(PamErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public PamLogicException(PamErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public PamErrorCode getErrorCode() {
		return errorCode;
	}

}
