package com.kobil.ssms.kernel.logic.logic.property;

/**
 * 
 * @author Simon Kulessa
 */
public class PropertyLogicException extends Exception {

	private static final long serialVersionUID = 1L;

	/**These errors reside under SubSystem 501.
	 *<br>This enum is associated to com.kobil.ssms.asm.presentation.b2b.ASMServicesWS.ErrorCodes.<br>
	 * If you want to give one of these AsmLogicException.ErrorCode to the SOAP client, then you have to add it to ASMServicesWS.ErrorCodes, too.
	 * @author Joachim Frank, KOBIL Systems.
	 */
	public static enum ErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		FILTER_INVALID(2),  // JF+SK
		PROPERTY_ALREADY_EXIST(48),
		GROUP_DOES_NOT_EXIST(121),
		USER_DOES_NOT_EXIST(122),
		PROPERTY_READ_ONLY(96),
		REQUESTED_PROPERTY_NOT_FOUND(46),
		KEY_INVALID(45),
		FLAGS_INVALID(125),
		TYPE_INVALID(126),
		BINARY_VALUE_INVALID(98),
		/**
		 * @deprecated 
		 * It was decided (SSMSMAINT-1570) to NOT throw an exception in case the incoming flag of a property is not equal to the flag in the database.
		 * It is still NOT allowed / possible to change the flag of an existing property! 
		 * According to the new behavior we just ignore the difference of the flag.
		 */
		@Deprecated
		PROPERTY_FLAG_MUST_NOT_CHANGE(99),
		NO_ACCESS_TO_PROPERTY(127);

		private int id;

		private ErrorCode(int id) {
			this.id = id;
		}

		public int getID() {
			return id;
		}
	}

	private ErrorCode errorCode;

	public PropertyLogicException(ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public PropertyLogicException(ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}
}
