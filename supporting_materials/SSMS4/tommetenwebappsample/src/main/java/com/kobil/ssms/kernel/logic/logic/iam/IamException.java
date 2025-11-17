package com.kobil.ssms.kernel.logic.logic.iam;

import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult.ErrorCode;

public class IamException extends Exception {
	private static final long serialVersionUID = 41134226877722966L;
	private ErrorCode errorCode;
	private String operatorName;

	public IamException(ErrorCode errorCode) {
		this.errorCode = errorCode;
	}

	public IamException(ErrorCode errorCode, String operatorName) {
		this.errorCode = errorCode;
		this.operatorName = operatorName;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}

	public String getOperatorName() {
		return operatorName;
	}
}
