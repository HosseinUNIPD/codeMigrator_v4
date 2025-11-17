package com.kobil.ssms.pam;

public enum UserPasswordState {
	OK((byte) 1), // The password is ok.
	MUST_CHANGE((byte) 2); // The password has to be changed when logged in
							// the next time.

	private byte key;

	private UserPasswordState(final byte key) {
		this.key = key;
	}

	public byte getKey() {
		return key;
	}

	public static UserPasswordState valueOf(final byte key) {
		switch (key) {
		case 1:
			return OK;
		case 2:
			return MUST_CHANGE;
		default:
			throw new IllegalArgumentException("Unknown PasswordStates value received: " + key);
		}
	}
}
