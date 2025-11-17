package com.kobil.ssms.kernel.logic.logic.tenant.exception;

public class KernelTenantCertificateException extends Exception {

	private static final long serialVersionUID = 1L;

	public enum ErrorCode {
		INTERNAL_SERVER_ERROR,
		INVALID_ROLE_NAME,
		P12_DECRYPT_FAILED
	}

	private final ErrorCode errorCode;

	public KernelTenantCertificateException(ErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public KernelTenantCertificateException(ErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}
}
