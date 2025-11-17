package com.kobil.ssms.kernel.logic.logic.util;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.utils.ValidationUtils;

/**
 * This class contains logic to encrypt and decrypt data. The data will be salted automatically.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public class SaltEncryption {

	private static final AlgorithmParameterSpec spec = new IvParameterSpec(DatabaseEncryption.ENCRYPTION_ALGORITHM_IV);

	private static final int SALT_SIZE = 20;

	public static String encryptData(final String data) throws LogicLayerInternalErrorException {

		ValidationUtils.validateNonEmptyString(data, "data must not be null or empty");

		byte[] rawData = data.getBytes(StandardCharsets.UTF_8);
		byte[] salt = RandomUtils.getRandom(SALT_SIZE);
		
		byte[] decryptedSaltedData = new byte[rawData.length + salt.length];
		System.arraycopy(rawData, 0, decryptedSaltedData, 0, rawData.length);
		System.arraycopy(salt, 0, decryptedSaltedData, rawData.length, salt.length);

		return Base64.encode(encryptData(decryptedSaltedData));

	}

	public static String decryptData(final String data) throws LogicLayerInternalErrorException {

		ValidationUtils.validateNonEmptyString(data, "data must not be null or empty");

		try {
			byte[] decryptedSaltedData = decryptData(Base64.decode(data));
			byte[] decryptedData = new byte[decryptedSaltedData.length - SALT_SIZE];
			System.arraycopy(decryptedSaltedData, 0, decryptedData, 0, decryptedData.length);
			return new String(decryptedData, "UTF-8");
		} catch (CorruptedCodeException e) {
			throw new LogicLayerInternalErrorException("Cannot decrypt data.", e);
		} catch (UnsupportedEncodingException e) {
			throw new LogicLayerInternalErrorException("Cannot decrypt data.", e);
		}

	}

	
	private static Cipher createCipher() throws LogicLayerInternalErrorException {

		Cipher dbKeyDecryptionCipher = null;
		try {
			dbKeyDecryptionCipher = Cipher.getInstance(DatabaseEncryption.ENCRYPTION_ALGORITHM + "/"
					+ DatabaseEncryption.ENCRYPTION_CRYPTOMODE + "/" + DatabaseEncryption.ENCRYPTION_PADDING);
		} catch (NoSuchAlgorithmException e) {
			throw new LogicLayerInternalErrorException("Failed to create cipher.", e);
		} catch (NoSuchPaddingException e) {
			throw new LogicLayerInternalErrorException("Failed to create cipher.", e);
		}

		return dbKeyDecryptionCipher;

	}

	private static byte[] encryptData(final byte[] data) throws LogicLayerInternalErrorException {

		Cipher encryptionCipher = createCipher();
		try {
			encryptionCipher
					.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(DatabaseEncryption.ENCRYPTION_KEY, DatabaseEncryption.ENCRYPTION_ALGORITHM)
							, spec);
		} catch (InvalidKeyException e) {
			throw new LogicLayerInternalErrorException("Failed to encrypt data.", e);
		} catch (InvalidAlgorithmParameterException e) {
			throw new LogicLayerInternalErrorException("Failed to encrypt data.", e);
		}

		try {
			return encryptionCipher.doFinal(data);
		} catch (IllegalBlockSizeException e) {
			throw new LogicLayerInternalErrorException("Failed to encrypt data.", e);
		} catch (BadPaddingException e) {
			throw new LogicLayerInternalErrorException("Failed to encrypt data.", e);
		}

	}

	private static byte[] decryptData(final byte[] data) throws LogicLayerInternalErrorException {

		Cipher decryptionCipher = createCipher();
		try {
			decryptionCipher
					.init(Cipher.DECRYPT_MODE,
							new SecretKeySpec(DatabaseEncryption.ENCRYPTION_KEY, DatabaseEncryption.ENCRYPTION_ALGORITHM), spec);
		} catch (InvalidKeyException e) {
			throw new LogicLayerInternalErrorException("Failed to decrypt data.", e);
		} catch (InvalidAlgorithmParameterException e) {
			throw new LogicLayerInternalErrorException("Failed to decrypt data.", e);
		}

		try {

			return decryptionCipher.doFinal(data);
		} catch (IllegalBlockSizeException e) {
			throw new LogicLayerInternalErrorException("Failed to decrypt data.", e);
		} catch (BadPaddingException e) {
			throw new LogicLayerInternalErrorException("Failed to decrypt data.", e);
		}

	}

	

}
