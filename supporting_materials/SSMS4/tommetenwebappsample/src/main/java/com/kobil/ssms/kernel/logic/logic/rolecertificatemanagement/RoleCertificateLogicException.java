package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;


/**
 * 
 * @author Christian Valentin
 * @author Roman Trenda
 * 
 * Exception is thrown, if an error occurs in the role certificate logic. 
 *
 */
public class RoleCertificateLogicException extends Exception {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 370283758905684105L;

	public static enum RoleCertificateErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		WRONG_PASSWORD(2),
		CERTIFICATE_NOT_UNIQUE(3),
		CERTIFICATE_NOT_FOUND(4),
		DECRYPTING_FAILED(5),
		IS_USER_CERTIFICATE(6)		// session user is assigned to this certificate
		;

		private int id;

		private RoleCertificateErrorCode(int id) {
			this.id=id;
		}
		
		public int getID() {
			return id;
		}
	}
	
	private RoleCertificateErrorCode errorCode;
	
	public RoleCertificateLogicException(String message){
		super(message);
		errorCode = RoleCertificateErrorCode.OK;
	}
	
	public RoleCertificateLogicException(String message, Throwable e){
		super(message, e);
		errorCode = RoleCertificateErrorCode.OK;
	}
	
	public RoleCertificateLogicException(RoleCertificateErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public RoleCertificateLogicException(RoleCertificateErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public RoleCertificateErrorCode getErrorCode() {
		return errorCode;
	}
}
