package com.kobil.ssms.pam;

public interface PamInterface {

	/**
	 * validates that a password is correct with respect to not being null
	 * and not been too long (depending on CHAP compat flag.
	 * 
	 * @param pwd to check
	 * @throws PamLogicException in case validation fails.
	 */
	public void validatePassword(final char[] pwd) throws PamLogicException;

	/**
	 * Verifies a password for given userLoginId.
	 * 
	 * @param userLoginId
	 *            The user login id.
	 * @param pwdToVerify
	 *            The user password.
	 * 
	 * @return The verify result.
	 * 
	 * @throws PamLogicException<br>
	 *             {@link PamLogicException#USER_NOT_FOUND}, if the user does
	 *             not exist<br>
	 *             {@link PamLogicException#NOT_PAM_USER}, if the user does not
	 *             have a password assigned.<br>
	 * @throws IllegalArgumentException
	 *             if one of the parameters is null or empty
	 */
	public PamVerifyResult verifyPassword(final String userLoginId, final char[] pwdToVerify) throws PamLogicException;
	
	/**
	 * Verifies a password for given userLoginId.
	 * 
	 * ATTENTION: It does not handle database transaction so the calling method has to
	 * handle the transaction by itself.
	 * 
	 * @param userLoginId
	 *            The user login id.
	 * @param pwdToVerify
	 *            The user password.
	 * 
	 * @return The verify result.
	 * 
	 * @throws PamLogicException<br>
	 *             {@link PamLogicException#USER_NOT_FOUND}, if the user does
	 *             not exist<br>
	 *             {@link PamLogicException#NOT_PAM_USER}, if the user does not
	 *             have a password assigned.<br>
	 * @throws IllegalArgumentException
	 *             if one of the parameters is null or empty
	 */
	public PamVerifyResult verifyPasswordWithoutDBTransaction(final String userLoginId, final char[] pwdToVerify)
			throws PamLogicException;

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
	 * @throws PamLogicException<br>
	 *             {@link PamLogicException#USER_NOT_FOUND}, if the user does exist.<br>
	 *             {@link PamLogicException#NOT_PAM_USER}, if the user does not have an
	 *             assigned password.
	 */
	public PamVerifyResult changePassword(final String userLoginId, final char[] oldPwd, final char[] newPwd,
			final boolean validatePwdRestriction, final boolean mustBeChanged) throws PamLogicException;

	/**
	 * This is just calls
	 * {@link #setOrChangePasswordWithoutDBTransaction(String, char[], boolean, boolean, boolean)}.
	 * It does not handle database transaction so the calling method has to
	 * handle the transaction by itself.
	 * <p>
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
	 * @throws PamLogicException<br>
	 *             {@link PamLogicException#USER_NOT_FOUND}, if the user does
	 *             exist.<br>
	 *             {@link PamLogicException#INVALID_PASSWORD}, if the password
	 *             is not valid. <br>
	 *             {@link PamLogicException.GENERAL_ERROR}, if internal error
	 *             occurred.
	 */
	public boolean setOrChangePasswordWithoutDBTransaction(final String userLoginId, final char[] pwd, final boolean validatePwdRestriction,
			final boolean mustBeChanged, boolean doReport) throws PamLogicException;
	
	/**
	 * Generates a random password with respect to imposed generation pattern.
	 * 
	 * 
	 * @return random password; returns <code>null</code>, if no generation
	 *         pattern can be accessed.
	 * 
	 * @throws PamLogicException<br>
	 *             {@link PamLogicException#GENERATING_PASSWORD_FAILED}, if the
	 *             generation of a new password failed.
	 */
	public char[] getGeneratedPassword() throws PamLogicException;
	
	/**
	 * Checks whether an user id exists in PAM.
	 * 
	 * @param uid
	 *            The user login id.
	 * 
	 * @return True, if the user id exists, else false.
	 */
	public boolean userExists(final String uid);
}
