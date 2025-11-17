package com.kobil.ssms.pam;

import com.kobil.ssms.pam.PamLogicException.PamErrorCode;

public interface PamInterfaceChapCompatible extends PamInterface {
	
	/**
	 * Changes the password of the user with given userLoginId.
	 * 
	 * @param userLoginId
	 *            The user id.
	 * @param oldPwd
	 *            The old password.
	 * @param newPwd
	 *            The new password.
	 * @param validatePwdRestriction
	 *            If true, the password is checked for restriction validity.
	 * @param mustBeChanged
	 *            If true, the password must be changed the next time.
	 * 
	 * @return The password verification result.
	 * 
	 * @throws PamLogicException
	 *             {@link PamErrorCode#USER_NOT_FOUND}, if the user does
	 *             exist.<br>
	 *             {@link PamErrorCode#NOT_PAM_USER}, if the user does not have	
	 *             an assigned password.
	 */
	public PamVerifyResult changePasswordChapCompatible(final String userLoginId, final char[] oldPwd, final char[] newPwd,
			final boolean validatePwdRestriction, final boolean mustBeChanged) throws PamLogicException;

	/**
	 * This is just calls {@link #setOrChangePassword(String, char[], boolean,
	 * boolean, boolean, boolean)}. It does not handle database transaction so
	 * the calling method has to handle the transaction by itself.
	 * 
	 * This method is called from Secovid Token Import process, where we are
	 * doing batch processing and we don't what that transaction is being manage
	 * here, if this method throws Exception, the surrounded Interceptor rolls
	 * back the batch processing transaction. So you might loss the other tokens
	 * being imported in same transaction.
	 * 
	 * @param userLoginId
	 *            The user login id.
	 * @param pwd
	 *            The new password.
	 * @param validatePwdRestriction
	 *            If true, the password is checked for restriction validity.
	 * @param mustBeChanged
	 *            If true, the password must be changed the next time.
	 * 
	 * @return true, if password was set or changed, false if password could not
	 *         be changed.
	 * 
	 * @throws PamLogicException
	 *             {@link PamErrorCode#USER_NOT_FOUND}, if the user does
	 *             exist.<br>
	 *             {@link PamErrorCode#INVALID_PASSWORD}, if the password is
	 *             not<br>
	 *             valid. {@link PamErrorCode#GENERAL_ERROR}, if an unexpected
	 *             error was encountered.
	 */
	public boolean setOrChangePasswordChapCompatibleWithoutDBTransaction(final String userLoginId, final char[] pwd, final boolean validatePwdRestriction,
			final boolean mustBeChanged, boolean doReport) throws PamLogicException;
	
	/**
	 * returns cleartext password for given userLoginId
	 * 
	 * @param userLoginId
	 *            of user to retrieve password for
	 * @return stored password or <code>null</code>
	 *         {@link PamErrorCode#USERID_INVALID}, if the userLoginId is not
	 *         valid.<br>
	 *         {@link PamErrorCode#USER_NOT_FOUND}, if the user does exist.<br>
	 *         {@link PamErrorCode#NOT_PAM_USER}, if the user does not have a
	 *         password assigned.
	 */
	public UserPasswordDto getUserPasswordDto(final String userLoginId) throws PamLogicException;
}
