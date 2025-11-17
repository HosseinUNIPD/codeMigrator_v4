package com.kobil.ssms.kernel.logic.logic.dbenc;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.InvalidKeySpecException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceManagementLogic;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.logic.util.ByteUtils;
import com.kobil.ssms.kernel.logic.logic.x509.X509CertificateLogic;
import com.kobil.utils.ValidationUtils;

/**
 *  
 * @author Alberstadt, Emanuel Galea
 * 
 */
public class DatabaseEncryption {

	public static final String ENCRYPTION_ALGORITHM = "AES";
	public static final String ENCRYPTION_CRYPTOMODE = "CBC";
	public static final String ENCRYPTION_PADDING = "PKCS5PADDING";
	public static final byte[] ENCRYPTION_ALGORITHM_IV = { (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x01,
			(byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x01,
			(byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x01 };

	/**
	 * "TODO out POC-JGROUPS"
	 * CODE_KEY_PART3 is a copy of class KernelCommunicationLogic which was removed.
	 * This is a part of the encryption key, used by {@link}DatabaseEncryption.java.
	 * This key is distributed and hidden in some non related classes for security reasons.
	 */
	private static final String CODE_KEY_PART3 = "61737465724B6579";

	public static final byte[] ENCRYPTION_KEY = ByteUtils.hexStringToByteArray(KernelCVCertificateLogic.getPart1()
			+ X509CertificateLogic.getPart2() + CODE_KEY_PART3
			+ LicenceManagementLogic.getPart4());

	private static final String DB_KEY_ALGORITHM = "AES";
	private static final String DB_KEY_CRYPTO_MODE = "CBC";
	private static final String DB_KEY_PADDING = "PKCS5PADDING";
	private static final int DB_KEY_LENGTH = 256;
	
	private static final AlgorithmParameterSpec spec = new IvParameterSpec(ENCRYPTION_ALGORITHM_IV);

	private static Cipher dataEncryptionCipher;
	private static Cipher dataDecryptionCipher;
	
	private DatabaseEncryption() {
	}

	public static String getPart3() {
		// "TODO out POC-JGROUPS"
		return CODE_KEY_PART3;
	}

	/**
	 * 
	 * @author Alberstadt, Galea
	 *
	 */
	public static class DatabaseDecryptionException extends Exception {
		private static final long serialVersionUID = 1L;

		public DatabaseDecryptionException(String msg) {
			super(msg);
		}
		
		public DatabaseDecryptionException(String msg, Throwable t) {
			super(msg, t);
		}
	}

	/**
	 * ATTENTION: Do not use this at runtime. i.e. during encryption and decryption
	 * 
	 * @param localConfig
	 * @throws DatabaseDecryptionException
	 */
	public static void createDbCiphers(LocalConfig localConfig) throws DatabaseDecryptionException {

		ValidationUtils.validateNotNull(localConfig, "localConfig must not be null");
		ValidationUtils.validateNotNull(localConfig.getDatabase(), "databaseConfig must not be null");
		
		String databaseEncryptionKey = localConfig.getDatabase().getDatabaseEncryptionKey();
		if (databaseEncryptionKey == null || databaseEncryptionKey.trim().isEmpty()) {
			throw new DatabaseDecryptionException("No Database Encryption key found in config.xml");
		}

		byte[] encryptedDbKey;
		try {
			encryptedDbKey = Base64.decode(databaseEncryptionKey);
			DatabaseEncryption.createDbCiphers(encryptedDbKey);

		} catch (CorruptedCodeException e) {
			String msg = "Invalid Database Encrption key format";
			throw new DatabaseDecryptionException(msg, e);
		}
	}

	/**
	 * ATTENTION: Do not use this at runtime. i.e. during encryption and decryption
	 * 
	 * @param encryptedDbKey
	 * @throws DatabaseDecryptionException
	 */
	public static void createDbCiphers(byte[] encryptedDbKey) throws DatabaseDecryptionException {

		ValidationUtils.validateNotNull(encryptedDbKey, "encryptedDbKey must not be null");

		// decrypting dbKey
		byte[] localDbKey;
		Cipher dbKeyDecryptionCipher = null;
		try {
			dbKeyDecryptionCipher = Cipher.getInstance(ENCRYPTION_ALGORITHM + "/" + ENCRYPTION_CRYPTOMODE + "/"
					+ ENCRYPTION_PADDING);
		} catch (NoSuchAlgorithmException e) {
			throw new DatabaseDecryptionException("No algorithm for code key.", e);
		} catch (NoSuchPaddingException e) {
			throw new DatabaseDecryptionException("Padding for codeKey is not available: " + ENCRYPTION_PADDING, e);
		}

		try {
			dbKeyDecryptionCipher.init(Cipher.DECRYPT_MODE,
					generateKeyFromByteArray(ENCRYPTION_KEY, ENCRYPTION_ALGORITHM), spec);
		} catch (InvalidKeyException e) {
			throw new DatabaseDecryptionException("Invalid code key.", e);
		} catch (InvalidAlgorithmParameterException e) {
			throw new DatabaseDecryptionException("Invalid code key algorithm.", e);
		}

		try {
			localDbKey = dbKeyDecryptionCipher.doFinal(encryptedDbKey);
		} catch (IllegalArgumentException e) {
			throw new DatabaseDecryptionException("Illegal argument for encrypted dbKey.", e);
		} catch (IllegalBlockSizeException e) {
			throw new DatabaseDecryptionException("Illegal block size for encrypted dbKey.", e);
		} catch (BadPaddingException e) {
			throw new DatabaseDecryptionException("Bad padding for encrypted dbKey.", e);
		}

		// creating dataEncryptionCipher
		try {
			dataEncryptionCipher = Cipher.getInstance(DB_KEY_ALGORITHM + "/" + DB_KEY_CRYPTO_MODE + "/"
					+ DB_KEY_PADDING);
		} catch (NoSuchAlgorithmException e) {
			throw new DatabaseDecryptionException("No algorithm for db key.", e);
		} catch (NoSuchPaddingException e) {
			throw new DatabaseDecryptionException("Padding for dbKey is not available: " + DB_KEY_PADDING, e);
		}

		try {
			dataEncryptionCipher
					.init(Cipher.ENCRYPT_MODE, generateKeyFromByteArray(localDbKey, DB_KEY_ALGORITHM), spec);
		} catch (InvalidKeyException e) {
			throw new DatabaseDecryptionException("Invalid db key.", e);
		} catch (InvalidAlgorithmParameterException e) {
			throw new DatabaseDecryptionException("Invalid db key algorithm.", e);
		}

		// creating dataDecryptionCipher
		try {
			dataDecryptionCipher = Cipher.getInstance(DB_KEY_ALGORITHM + "/" + DB_KEY_CRYPTO_MODE + "/"
					+ DB_KEY_PADDING);
		} catch (NoSuchAlgorithmException e) {
			throw new DatabaseDecryptionException("No algorithm for db key.", e);
		} catch (NoSuchPaddingException e) {
			throw new DatabaseDecryptionException("Padding for dbKey is not available: " + DB_KEY_PADDING, e);
		}

		try {
			dataDecryptionCipher
					.init(Cipher.DECRYPT_MODE, generateKeyFromByteArray(localDbKey, DB_KEY_ALGORITHM), spec);
		} catch (InvalidKeyException e) {
			throw new DatabaseDecryptionException("Invalid db key.", e);
		} catch (InvalidAlgorithmParameterException e) {
			throw new DatabaseDecryptionException("Invalid db key algorithm.", e);
		}
	}

	/**
	 * Encrypt the data with the decrypted dbKey
	 * 
	 * @param data
	 * @return Encrypted data
	 * @throws DatabaseDecryptionException
	 */
	public static byte[] encryptDbData(byte[] data) throws DatabaseDecryptionException {

		ValidationUtils.validateNotNull(data, "data must not be null");

		synchronized (dataEncryptionCipher) {
			try {
				return dataEncryptionCipher.doFinal(data);
			} catch (IllegalBlockSizeException e) {
				throw new DatabaseDecryptionException("Illegal block size for data.", e);
			} catch (BadPaddingException e) {
				throw new DatabaseDecryptionException("Bad padding for data.", e);
			}
		}
	}

	/**
	 * Decrypt the data with the decrypted dbKey
	 * 
	 * @param data
	 * @return Decrypted data
	 * @throws DatabaseDecryptionException 
	 */
	public static byte[] decryptDbData(byte[] data) throws DatabaseDecryptionException {

		ValidationUtils.validateNotNull(data, "data must not be null");

		synchronized (dataDecryptionCipher) {
			try {
				return dataDecryptionCipher.doFinal(data);
			} catch (IllegalBlockSizeException e) {
				throw new DatabaseDecryptionException("Illegal block size for data.", e);
			} catch (BadPaddingException e) {
				throw new DatabaseDecryptionException("Bad padding for data.", e);
			}
		}
	}

	/**
	 * Generate a key from a given byte array and algorithm
	 * 
	 * @param keyAsByteArray
	 * @param keyAlgorithm
	 * @return A key
	 * @throws DatabaseDecryptionException
	 */
	private static Key generateKeyFromByteArray(byte[] keyAsByteArray, String keyAlgorithm)
			throws DatabaseDecryptionException {

		ValidationUtils.validateNotNull(keyAsByteArray, "keyAsByteArray must not be null");
		ValidationUtils.validateNonEmptyString(keyAlgorithm, "keyAlgorithm must not be null or empty");

		SecretKeyFactory keyFactory = null;
		try {
			keyFactory = SecretKeyFactory.getInstance(keyAlgorithm);
		} catch (NoSuchAlgorithmException e) {
			throw new DatabaseDecryptionException("No algorithm for key: " + keyAlgorithm, e);
		}

		SecretKey aKey = null;
		SecretKeySpec keySpec = new SecretKeySpec(keyAsByteArray, keyAlgorithm);
		try {
			aKey = keyFactory.generateSecret(keySpec);
		} catch (InvalidKeySpecException e) {
			throw new DatabaseDecryptionException("Invalid key spec for key=" + keyAlgorithm, e);
		}

		return aKey;
	}

	/**
	 * Create a new dbKey and encrypt him with the codeKey
	 * 
	 * @return The encrypted dbKey
	 * @throws DatabaseDecryptionException 
	 */
	public static byte[] createNewEncryptedDbKey() throws DatabaseDecryptionException {
		
		// create new dbKey
		SecretKey dbKey;
		KeyGenerator kgen = null;
		try {
			kgen = KeyGenerator.getInstance(DB_KEY_ALGORITHM);
		} catch (NoSuchAlgorithmException e) {
			throw new DatabaseDecryptionException("No algorithm for db key.", e);
		}
		kgen.init(DB_KEY_LENGTH);
		dbKey = kgen.generateKey();

		// create encryption Cipher
		Cipher dbKeyEncryptionCipher = null;
		try {
			dbKeyEncryptionCipher = Cipher.getInstance(ENCRYPTION_ALGORITHM + "/" + ENCRYPTION_CRYPTOMODE + "/"
					+ ENCRYPTION_PADDING);
		} catch (NoSuchAlgorithmException e) {
			throw new DatabaseDecryptionException("No algorithm for code key.", e);
		} catch (NoSuchPaddingException e) {
			throw new DatabaseDecryptionException("Padding for codeKey is not available: " + ENCRYPTION_PADDING, e);
		}

		try {
			dbKeyEncryptionCipher.init(Cipher.ENCRYPT_MODE,
					generateKeyFromByteArray(ENCRYPTION_KEY, ENCRYPTION_ALGORITHM), spec);
		} catch (InvalidKeyException e) {
			throw new DatabaseDecryptionException("Invalid code key.", e);
		} catch (InvalidAlgorithmParameterException e) {
			throw new DatabaseDecryptionException("Invalid code key algorithm.", e);
		}

		byte[] encryptedDbKey = null;
		try {
			encryptedDbKey = dbKeyEncryptionCipher.doFinal(dbKey.getEncoded());
		} catch (IllegalBlockSizeException e) {
			throw new DatabaseDecryptionException("Illegal block size for dbKey.", e);
		} catch (BadPaddingException e) {
			throw new DatabaseDecryptionException("Bad padding for dbKey.", e);
		}

		return encryptedDbKey;
	}
}
