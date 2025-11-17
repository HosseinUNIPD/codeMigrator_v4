package com.kobil.ssms.pam;

import java.io.Serializable;

/**
 * This class represents the result for a verify method. It contains the result and retriesLeft.
 * 
 * @author galea.FUERTH / Roman Trenda
 *
 */
public class PamVerifyResult implements Serializable {

	private static final long serialVersionUID = 1L;

	public static enum VerificationResultsCode {
		OK
		, MUST_CHANGE
		, TEMPORARY_LOCKED
		, LOCKED
		, PASSWORD_RESTRICTION_FAILED
		, WRONG_PASSWORD
		, NEW_PASSWORD_EQUALS_OLD
	}

	private VerificationResultsCode verifyResultsCode;
	/**
	 * In case of WRONG_PASSWORD, how many retries left.
	 */
	private int retriesLeft;
	/**
	 * time left (in seconds) for user to be unlocked again in case user is TEMPORARY_LOCKED
	 */
	private int temporaryLockedLeft;

	/**
	 * in Case of PASSWORD_RETRICTION_FAILED, this the the cause which the class returns.
	 */
	private int passwordRestrictionCause;

	public PamVerifyResult(VerificationResultsCode verifyResultsCode) {
		this.verifyResultsCode = verifyResultsCode;
	}

	public VerificationResultsCode getVerifyResultsCode() {
		return verifyResultsCode;
	}

	public void setVerifyResultsCode(VerificationResultsCode verifyResultsCode) {
		this.verifyResultsCode = verifyResultsCode;
	}

	public int getTemporaryLockedLeft() {
		return temporaryLockedLeft;
	}

	public void setTemporaryLockedLeft(int temporaryLockedLeft) {
		this.temporaryLockedLeft = temporaryLockedLeft;
	}

	public int getRetriesLeft() {
		return retriesLeft;
	}

	public void setRetriesLeft(int retriesLeft) {
		this.retriesLeft = retriesLeft;
	}

	public int getPasswordRestrictionCause() {
		return passwordRestrictionCause;
	}

	public void setPasswordRestrictionCause(int passwordRestrictionCause) {
		this.passwordRestrictionCause = passwordRestrictionCause;
	}
}