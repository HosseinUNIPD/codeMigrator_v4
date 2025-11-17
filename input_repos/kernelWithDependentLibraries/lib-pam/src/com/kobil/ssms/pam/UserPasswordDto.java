package com.kobil.ssms.pam;

/**
 * 
 * @author Tarana Desai
 *
 */
public class UserPasswordDto {
	
	private String uid;

	private char[] cleartextPassword;

	private UserPasswordState passwordState;
	
	private UserPasswordLockState passwordLockState;
	
	public static enum UserPasswordLockState {
		LOCKED,
		TEMPORARY_LOCKED,
		LOCKED_WITH_RETRY_EXCEEDED
	}	
	
	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public char[] getCleartextPassword() {
		return cleartextPassword;
	}

	public void setCleartextPassword(char[] cleartextPassword) {
		this.cleartextPassword = cleartextPassword;
	}

	public UserPasswordState getPasswordState() {
		return passwordState;
	}

	public void setPasswordState(UserPasswordState passwordState) {
		this.passwordState = passwordState;
	}

	public UserPasswordLockState getPasswordLockState() {
		return passwordLockState;
	}

	public void setPasswordLockState(UserPasswordLockState passwordLockState) {
		this.passwordLockState = passwordLockState;
	}
}
