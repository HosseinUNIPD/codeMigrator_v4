package com.kobil.ssms.pam.impl;

import com.kobil.ssms.pam.PamInterface;
import com.kobil.ssms.pam.PamInterfaceChapCompatible;
import com.kobil.ssms.pam.PamLogicException;
import com.kobil.ssms.pam.PamVerifyResult;
import com.kobil.ssms.pam.UserPasswordDto;

/**
 * Default Implementation of {@linkplain PamInterface}
 * 
 * @author Tarana Desai
 *
 */
public class DefaultPamImpl implements PamInterfaceChapCompatible {
	
	private static final char[] EMPTY_PASSWORD = new char[0];
	
	@Override
	public void validatePassword(char[] pwd) throws PamLogicException {
		return;
	}

	@Override
	public PamVerifyResult verifyPassword(String userLoginId, char[] pwdToVerify) throws PamLogicException {
		return null;
	}
	
	@Override
	public PamVerifyResult verifyPasswordWithoutDBTransaction(String userLoginId, char[] pwdToVerify)
			throws PamLogicException {
		return null;
	}

	@Override
	public PamVerifyResult changePassword(String userLoginId, char[] oldPwd, char[] newPwd,
			boolean validatePwdRestriction, boolean mustBeChanged) throws PamLogicException {
		return null;
	}

	@Override
	public boolean setOrChangePasswordWithoutDBTransaction(String userLoginId, char[] pwd,
			boolean validatePwdRestriction, boolean mustBeChanged, boolean doReport) throws PamLogicException {
		return false;
	}

	@Override
	public char[] getGeneratedPassword() throws PamLogicException {
		return EMPTY_PASSWORD;
	}

	@Override
	public boolean userExists(String uid) {
		return false;
	}

	@Override
	public PamVerifyResult changePasswordChapCompatible(String userLoginId, char[] oldPwd, char[] newPwd,
			boolean validatePwdRestriction, boolean mustBeChanged) throws PamLogicException {
		return null;
	}

	@Override
	public boolean setOrChangePasswordChapCompatibleWithoutDBTransaction(String userLoginId, char[] pwd,
			boolean validatePwdRestriction, boolean mustBeChanged, boolean doReport) throws PamLogicException {
		return false;
	}

	@Override
	public UserPasswordDto getUserPasswordDto(String userLoginId) throws PamLogicException {
		return null;
	}
}
