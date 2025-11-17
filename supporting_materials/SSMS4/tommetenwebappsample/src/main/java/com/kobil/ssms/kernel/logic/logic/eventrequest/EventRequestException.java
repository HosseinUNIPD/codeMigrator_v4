package com.kobil.ssms.kernel.logic.logic.eventrequest;

public class EventRequestException extends Exception {

	private static final long serialVersionUID = 1L;

	public enum ErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		NOT_FOUND(2),
		ASM_CA_ERROR(3);

		private int id;

		ErrorCode(int id) {
			this.id = id;
		}

		public int getID() {
			return id;
		}
	}

	private final EventRequestException.ErrorCode errorCode;
	
	private String localizedMessage;

	public EventRequestException(String message) {
		super(message);
		this.errorCode = EventRequestException.ErrorCode.GENERAL_ERROR;
	}

	public EventRequestException(EventRequestException.ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public EventRequestException(EventRequestException.ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}
	
	public EventRequestException(EventRequestException.ErrorCode errorCode, String message, String localizedMessage, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
		this.localizedMessage = localizedMessage;
	}

	public EventRequestException.ErrorCode getErrorCode() {
		return errorCode;
	}
	
	public String getLocalizedMessage() {
		return localizedMessage;
	}	
}