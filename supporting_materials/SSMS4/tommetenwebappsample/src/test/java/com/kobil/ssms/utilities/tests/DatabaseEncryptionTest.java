package com.kobil.ssms.utilities.tests;

import java.security.NoSuchAlgorithmException;
import java.security.Security;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;

import iaik.security.provider.IAIK;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * 
 * @author Alberstadt/ Joachim Frank
 *
 */
public class DatabaseEncryptionTest {

	@BeforeEach
	public void setUp() {
		Security.insertProviderAt(new IAIK(), 2);
	}

	@Test
	public void createNewEncryptedDbKey_NoProvider() {
		// Remove provider IAIK, then no algorithms will be found anymore.
		Security.removeProvider("IAIK");

		try {
			DatabaseEncryption.createNewEncryptedDbKey();
			fail("Exception expected.");
		} catch (DatabaseDecryptionException e) {
			assertEquals("No algorithm for key: AES", e.getMessage());
		}
	}

	@Test
	public void encryptAndDecryptAesDeviceUniqueKeyWithValidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		byte[] encryptedDbKey = DatabaseEncryption.createNewEncryptedDbKey();
		byte[] deviceUniqueKey = create256BitAESKey().getEncoded();
		DatabaseEncryption.createDbCiphers(encryptedDbKey);
		byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
		byte[] decryptedDeviceUniqueKey = DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
        Assertions.assertArrayEquals(deviceUniqueKey, decryptedDeviceUniqueKey, "encryption/decryption AES does not deliver same result");
	}

	@Test
	public void encryptAndDecryptAesDeviceUniqueKeyWithInvalidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		// no encryptedDbKey set
		try {
			DatabaseEncryption.createDbCiphers((byte[]) null);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("encryptedDbKey must not be null", e.getMessage(), "Wrong error message");
		}	
		
		// wrong encryptedDbKey
		byte[] encryptedDbKey = create256BitAESKey().getEncoded();
		byte[] deviceUniqueKey = create256BitAESKey().getEncoded();
		try {
			DatabaseEncryption.createDbCiphers(encryptedDbKey);
			byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
			DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
			fail("Exception expected.");
		} catch (DatabaseDecryptionException e) {
			Assertions.assertEquals("Bad padding for encrypted dbKey.", e.getMessage(), "Wrong error message");
		}
	}

	@Test
	public void encryptAndDecrypt3DesDeviceUniqueKeyWithValidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		byte[] encryptedDbKey = DatabaseEncryption.createNewEncryptedDbKey();
		byte[] deviceUniqueKey = create192Bit3DESKey().getEncoded();
		DatabaseEncryption.createDbCiphers(encryptedDbKey);
		byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
		byte[] decryptedDeviceUniqueKey = DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
        Assertions.assertArrayEquals(deviceUniqueKey, decryptedDeviceUniqueKey, "encryption/decryption 3DES does not deliver same result");
	}

	@Test
	public void encryptAndDecrypt3DesDeviceUniqueKeyWithInvalidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		// no encryptedDbKey set
		try {
			DatabaseEncryption.createDbCiphers((byte[]) null);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("encryptedDbKey must not be null", e.getMessage(), "Wrong error message");
		}	
		
		// wrong encryptedDbKey
		byte[] encryptedDbKey = create256BitAESKey().getEncoded();
		byte[] deviceUniqueKey = create192Bit3DESKey().getEncoded();
		try {
			DatabaseEncryption.createDbCiphers(encryptedDbKey);
			byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
			DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
			fail("Exception expected.");
		} catch (DatabaseDecryptionException e) {
			Assertions.assertEquals("Bad padding for encrypted dbKey.", e.getMessage(), "Wrong error message");
		}
	}
	
	/**
	 * Creates an 256 bit AES key.
	 * 
	 * @return SecretKey, 256 bit AES key
     */
	private static SecretKey create256BitAESKey() throws NoSuchAlgorithmException {
		 KeyGenerator kgen = KeyGenerator.getInstance("AES");
	     kgen.init(256); 
	     return kgen.generateKey();
	}
	
	/**
	 * Creates an 192 bit 3DES key.
	 * 
	 * @return SecretKey, 192 bit 3DES key
     */
	private static SecretKey create192Bit3DESKey() throws NoSuchAlgorithmException {
		 KeyGenerator kgen = KeyGenerator.getInstance("3DES");
	     kgen.init(192);
	     return kgen.generateKey();
	}
}
