package com.kobil.ssms.kernel.logic.logic.util;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

/**
 * 
 * @author Simon Kulessa
 * @version 04.12.2009
 *
 */
public class PublicKeyUtilities {

	/** No object
	 */
	private PublicKeyUtilities() {
	}

	/**
	 * Decrypts the encrypted message given by @param encryptedData using the
	 * RSA decryption key given by @param decryptionKey.
	 * 
	 * @param encryptedData
	 * @param decryptionKey
	 * @return byte[] the decrypted data
	 * @throws NoSuchAlgorithmException
	 * @throws NoSuchPaddingException
	 * @throws InvalidKeyException
	 * @throws IllegalStateException
	 * @throws IllegalBlockSizeException
	 * @throws BadPaddingException
	 */
	public static byte[] rSADecrypt(byte[] encryptedData, PrivateKey decryptionKey)
			throws NoSuchPaddingException, NoSuchAlgorithmException,
			InvalidKeyException, BadPaddingException,
			IllegalBlockSizeException, IllegalStateException {

		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		cipher.init(Cipher.DECRYPT_MODE, decryptionKey);
		cipher.update(encryptedData);
		return cipher.doFinal();
	}
	
	// TODO this should be done in a better way
	public static byte[] rSADecrypt_OAEP(byte[] encryptedData, PrivateKey decryptionKey)
			throws NoSuchPaddingException, NoSuchAlgorithmException,
			InvalidKeyException, BadPaddingException,
			IllegalBlockSizeException, IllegalStateException {

		Cipher cipher = Cipher.getInstance("RSA/NONE/OAEPWithSHA256AndMGF1Padding");
		cipher.init(Cipher.DECRYPT_MODE, decryptionKey);
		cipher.update(encryptedData);
		return cipher.doFinal();
	}

	/**
	 * Encrypts the given data with RSA/ECB/PKCS1PADDING using the RSA public key given as second parameter.
	 * @param data
	 * @param publicRSAKey
	 * @return
	 * @throws NoSuchAlgorithmException
	 * @throws NoSuchPaddingException
	 * @throws InvalidKeyException
	 * @throws IllegalBlockSizeException
	 * @throws BadPaddingException
	 */
	public static byte[] rsaEncrypt(byte[] data, PublicKey publicRSAKey) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {

		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1PADDING");
		cipher.init(Cipher.ENCRYPT_MODE, publicRSAKey);
		return cipher.doFinal(data);
	}
	
	// TODO this should be done in a better way
	public static byte[] rsaEncrypt_OAEP(byte[] data, PublicKey publicRSAKey) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {

		Cipher cipher = Cipher.getInstance("RSA/NONE/OAEPWithSHA256AndMGF1Padding");
		cipher.init(Cipher.ENCRYPT_MODE, publicRSAKey);
		return cipher.doFinal(data);
	}
}
