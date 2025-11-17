package com.kobil.ssms.kernel.logic.logic.dbresources;

/**
 * 
 * @author Roman Trenda
 */
public class TextResourceLogicException extends Exception {

	private static final long serialVersionUID = 1L;

	public enum TextResourceErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		NON_UNIQUE_RESULT(2),
		ENTITY_EXISTS(3);

		private int id;

		TextResourceErrorCode(int id) {
			this.id=id;
		}
		
		public int getID() {
			return id;
		}
	}
	
	private TextResourceErrorCode errorCode;

	public TextResourceLogicException(TextResourceErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public TextResourceLogicException(TextResourceErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public TextResourceErrorCode getErrorCode() {
		return errorCode;
	}
}