package com.kobil.ssms.utilities.tests;

import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.util.Arrays;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;

import iaik.security.provider.IAIK;
import junit.framework.TestCase;

/**
 * 
 * @author Alberstadt
 *
 */
public class DatabaseEncryptionTest extends TestCase {
	
	public void setUp() {
		Security.insertProviderAt(new IAIK(), 2);
	}
	
	public void createNewEncryptedDbKey_NoProvider() {
		// Remove provider IAIK, then no algorithms will be found anymore.
		Security.removeProvider("IAIK");

		try {
			DatabaseEncryption.createNewEncryptedDbKey();
			fail("Exception expected.");
		} catch (DatabaseDecryptionException e) {
			assertEquals("No algorithm for key.", e.getMessage());
		}
	}
	
	public void encryptAndDecryptAesDeviceUniqueKeyWithValidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		byte[] encryptedDbKey = DatabaseEncryption.createNewEncryptedDbKey();
		byte[] deviceUniqueKey = create256BitAESKey().getEncoded();
		DatabaseEncryption.createDbCiphers(encryptedDbKey);
		byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
		byte[] decryptedDeviceUniqueKey = DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
		assertTrue("encryption/decryption AES does not deliver same result", Arrays.equals(deviceUniqueKey, decryptedDeviceUniqueKey));
	}
	
	public void encryptAndDecryptAesDeviceUniqueKeyWithInvalidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		byte[] encryptedDbKey = null;
		
		// no encryptedDbKey set 
		try {
			DatabaseEncryption.createDbCiphers(encryptedDbKey);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
		}	
		
		// wrong encryptedDbKey
		encryptedDbKey = create256BitAESKey().getEncoded();
		byte[] deviceUniqueKey = create256BitAESKey().getEncoded();
		try {
			DatabaseEncryption.createDbCiphers(encryptedDbKey);
			byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
			DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
			fail("Exception expected.");
		} catch (DatabaseDecryptionException e) {
			assertEquals("Wrong error message", "Bad padding for encrypted dbKey.", e.getMessage());
		}
	}

	public void encryptAndDecrypt3DesDeviceUniqueKeyWithValidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		byte[] encryptedDbKey = DatabaseEncryption.createNewEncryptedDbKey();
		byte[] deviceUniqueKey = create192Bit3DESKey().getEncoded();
		DatabaseEncryption.createDbCiphers(encryptedDbKey);
		byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
		byte[] decryptedDeviceUniqueKey = DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
		assertTrue("encryption/decryption 3DES does not deliver same result", Arrays.equals(deviceUniqueKey, decryptedDeviceUniqueKey));
	}
	
	public void testEncryptAndDecrypt3DesDeviceUniqueKeyWithInvalidKey() throws DatabaseDecryptionException, NoSuchAlgorithmException {
		byte[] encryptedDbKey = null;
		
		// no encryptedDbKey set 
		try {
			DatabaseEncryption.createDbCiphers(encryptedDbKey);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong error message", "encryptedDbKey must not be null", e.getMessage());
		}	
		
		// wrong encryptedDbKey
		encryptedDbKey = create256BitAESKey().getEncoded();
		byte[] deviceUniqueKey = create192Bit3DESKey().getEncoded();
		try {
			DatabaseEncryption.createDbCiphers(encryptedDbKey);
			byte[] encryptedDeviceUniqueKey = DatabaseEncryption.encryptDbData(deviceUniqueKey);
			DatabaseEncryption.decryptDbData(encryptedDeviceUniqueKey);
			fail("Exception expected.");
		} catch (DatabaseDecryptionException e) {
			assertEquals("Wrong error message", "Bad padding for encrypted dbKey.", e.getMessage());
		}
	}
	
	
	/**
	 * Creates an 256 bit AES key.
	 * 
	 * @return SecretKey, 256 bit AES key
	 * @throws NoSuchAlgorithmException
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
	 * @throws NoSuchAlgorithmException
	 */
	private static SecretKey create192Bit3DESKey() throws NoSuchAlgorithmException {
		 KeyGenerator kgen = KeyGenerator.getInstance("3DES");
	     kgen.init(192); 
	     return kgen.generateKey();
	}
}
