package com.kobil.ssms.kernel.logic.logic.permission;

import java.net.URI;

public class VerifyLoginResult {
	public enum ErrorCode {
		NO_ERROR,
		IAM_ERROR,
		IAM_URL_MISSING,
		IAM_CODE_ENDPOINT_MISSING,
		IAM_MISSING_AUTHORIZATION_CODE_ENDPOINT,
		IAM_MISSING_TOKEN_ENDPOINT,
		IAM_MISSING_JWT_TOKEN,
		IAM_TOKEN_NOT_JWT,
		IAM_MISSING_ID_TOKEN,
		IAM_INVALID_TOKEN_STRUCTURE,
		IAM_TOKEN_BODY_NOT_JSON,
		IAM_MISSING_EXPIRY,
		IAM_TOKEN_EXPIRED,
		IAM_MISSING_NONCE,
		IAM_INVALID_NONCE,
		IAM_MISSING_ISS,
		IAM_INVALID_ISS,
		IAM_MISSING_AUD,
		IAM_INVALID_AUD,
		IAM_MISSING_OPERATOR,
		IAM_INVALID_OPERATOR,
		IAM_MISSING_CLIENT_ID,
		IAM_INVALID_TENANT,
		CERTIFICATE_ERROR,
		HTTP_BASICAUTH_INVALID_DATA,
		OPERATOR_CREDENTIALS,
		IAM_UNKNOWN_STATE,
		IAM_MISSING_STATE,
		IAM_AUTH_RESPONSE_WITH_ERROR,
		IAM_MISSING_CLIENTSECRET,
		IAM_TOKEN_RESPONSE_PARSE,
		IAM_VERIFY_ACCESS_TOKEN,
		IAM_TOKEN_RESPONSE_ERROR,
		IAM_VERIFY_IDENTITY_TOKEN,
		IAM_REDIRECTION,
		IAM_AUTH_RESPONSE_EVALUATE,
		IAM_ORG_AUTH_REQUEST,
		IAM_CREATE_HTTP_REQUEST,
		IAM_SEND_HTTP_REQUEST,
		IAM_OIDC_PROVIDER_ERROR,
		IAM_CONFIG_DOES_NOT_EXIST,
		IAM_TOKEN_VERIFIER_DOES_NOT_EXIST,
		IAM_MISSING_ACCESS_TOKEN,
		IAM_MISSING_TENANT,
		IAM_RELATIVIZE_TARGET_URL
	}

	boolean verified;		// True, if login was successful
	String redirectUrl;		// When IAM login is done, and the first step needs to redirect to am IAM, the redirect URL is set here
	boolean iamLogin;		// True, if IAM login is done 
	ErrorCode errorCode;	// In error case, this code tells the reason for the error
	String errorDetails;	// For some error cases, there are more specific details
	boolean failureAudited; // Indicates whether failure was already audited to avoid double audits
	String operatorName = null;
	URI targetUri = null;   // Only for IAM-logins. URI, which was sent in first request by browser. SSMS will forward to this URI after a successful IAM-login.

	public VerifyLoginResult() {
		verified = false;
		redirectUrl = null;
		this.errorCode = ErrorCode.NO_ERROR;
		this.errorDetails = null;
	}

	public VerifyLoginResult(boolean verified) {
		this.verified = verified;
		this.redirectUrl = null;
		this.errorCode = ErrorCode.NO_ERROR;
		this.errorDetails = null;
	}

	public VerifyLoginResult(boolean iamLogin, boolean verified) {
		this.verified = verified;
		this.iamLogin = iamLogin;
		this.errorCode = ErrorCode.NO_ERROR;
		this.errorDetails = null;
	}

	public VerifyLoginResult(boolean iamLogin, boolean verified, URI targetUri) {
		this.verified = verified;
		this.iamLogin = iamLogin;
		this.errorCode = ErrorCode.NO_ERROR;
		this.errorDetails = null;
		this.targetUri = targetUri;
	}

	public VerifyLoginResult(boolean iamLogin, boolean verified, ErrorCode errorCode) {
		this.verified = verified;
		this.iamLogin = iamLogin;
		this.errorCode = errorCode;
		this.errorDetails = null;
	}

	public VerifyLoginResult(boolean iamLogin, boolean verified, String operatorName, ErrorCode errorCode) {
		this.verified = verified;
		this.iamLogin = iamLogin;
		this.operatorName = operatorName;
		this.errorCode = errorCode;
		this.errorDetails = null;
	}
	
	public VerifyLoginResult(boolean iamLogin, boolean verified, ErrorCode errorCode, String errorDetails) {
		this.verified = verified;
		this.iamLogin = iamLogin;
		this.errorCode = errorCode;
		this.errorDetails = errorDetails;
	}
	
	public VerifyLoginResult(boolean iamLogin, boolean verified, ErrorCode errorCode, String errorDetails, boolean failureAudited) {
		this.verified = verified;
		this.iamLogin = iamLogin;
		this.errorCode = errorCode;
		this.errorDetails = errorDetails;
		this.failureAudited = failureAudited;
	}

	public VerifyLoginResult(boolean iamLogin, boolean verified, String redirectUrl) {
		this.verified = verified;
		this.redirectUrl = redirectUrl;
		this.iamLogin = iamLogin;
		this.errorCode = ErrorCode.NO_ERROR;
	}
	
	public boolean isVerified() {
		return verified;
	}

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public boolean isIamLogin() {
		return iamLogin;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(ErrorCode errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorDetails() {
		return errorDetails;
	}

	public void setErrorDetails(String errorDetails) {
		this.errorDetails = errorDetails;
	}

	public boolean isFailureAudited() {
		return failureAudited;
	}

	public void setFailureAudited(boolean failureAudited) {
		this.failureAudited = failureAudited;
	}

	public String getOperatorName() {
		return operatorName;
	}

	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName;
	}

	public URI getTargetUri() {
		return targetUri;
	}
}
