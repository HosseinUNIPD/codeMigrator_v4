package com.kobil.ssms.kernel.logic.logic.ca;


/**
 *
 * @author Roman Trenda
 */
public class CACreationLogicException extends Exception {

	private static final long serialVersionUID = 1L;

	public enum CACreationLogicErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		CA_CREATION_FAILED(2),
		CA_ALREADY_EXIST(3);

		private int id;

		CACreationLogicErrorCode(int id) {
			this.id=id;
		}

		public int getID() {
			return id;
		}
	}

	private final CACreationLogicErrorCode errorCode;

	public CACreationLogicException(CACreationLogicErrorCode errorCode) {
		super();
		this.errorCode = errorCode;
	}

	public CACreationLogicException(CACreationLogicErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public CACreationLogicException(CACreationLogicErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public CACreationLogicErrorCode getErrorCode() {
		return errorCode;
	}
}
