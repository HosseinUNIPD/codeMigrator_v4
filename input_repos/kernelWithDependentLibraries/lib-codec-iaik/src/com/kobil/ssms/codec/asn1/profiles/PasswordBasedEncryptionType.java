package com.kobil.ssms.codec.asn1.profiles;

/**
 * The possible types to encrypt a PasswordBasedEncryptionContainer.
 * 
 * @author Jens Zoerkler
 *
 */
public enum PasswordBasedEncryptionType {

	UNENCRYPTED(0), //PasswordBasedEncryptionContainerTLV.S_UNENCRYPTED (only for the response)
	USERPWD(1);//PasswordBasedEncryptionContainerTLV.USERPWD (only for the response)

	private int value;

	private PasswordBasedEncryptionType(final int value) {
		this.value = value;
	}
	
	public int getValue() {
		return this.value;
	}
}
