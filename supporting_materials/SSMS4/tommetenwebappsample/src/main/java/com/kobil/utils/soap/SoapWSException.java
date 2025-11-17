package com.kobil.utils.soap;

public class SoapWSException extends Exception {

	private static final long serialVersionUID = 1L;
	
	ErrorCode errorCode;

	public enum ErrorCode {
		GENERAL
		,UNSUPPORTED_JAVA_VERSION
	}

	public SoapWSException(ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}
}
