package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;

import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult;

public class ManagementLoginResult {

	private String principalName;
	
	private boolean successfulLogin;

	private KernelX509Certificate kernelX509Certificate;

	private String details;

	private VerifyLoginResult.ErrorCode errorCode;
	
	private String errorMessage;
	
	public boolean isSuccessfulLogin() {
		return successfulLogin;
	}
	
	public void setSuccessfulLogin(boolean successfulLogin) {
		this.successfulLogin = successfulLogin;
	}
	
	public void setPrincipalName(String principalName) {
		this.principalName = principalName;
	}
	
	public String getPrincipalName() {
		return principalName;
	}

	public void setKernelX509Certificate(KernelX509Certificate kernelX509Certificate) {
		this.kernelX509Certificate = kernelX509Certificate;
	}
	
	public KernelX509Certificate getKernelX509Certificate() {
		return kernelX509Certificate;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public String getDetails() {
		return details;
	}

	public void setDetails(String details) {
		this.details = details;
	}

	public VerifyLoginResult.ErrorCode getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(VerifyLoginResult.ErrorCode errorCode) {
		this.errorCode = errorCode;
	}

	
}
