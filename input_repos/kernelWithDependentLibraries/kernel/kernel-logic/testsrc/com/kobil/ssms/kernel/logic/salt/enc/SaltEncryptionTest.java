package com.kobil.ssms.kernel.logic.salt.enc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.security.Security;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.util.SaltEncryption;

import iaik.security.provider.IAIK;

/**
 * 
 * This class contains test cases for {@link SaltEncryption}.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public class SaltEncryptionTest {

	static {
		Security.insertProviderAt(new IAIK(), 2);
	}

	@Test
	public void encryptData_wrongUsage() throws LogicLayerInternalErrorException {

		/**
		 * Data null.
		 */
		try {
			SaltEncryption.encryptData(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			// nothing to do
		}

		/**
		 * Data empty.
		 */
		try {
			SaltEncryption.encryptData("");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			// nothing to do
		}

	}

	@Test
	public void decryptData_wrongUsage() throws LogicLayerInternalErrorException {

		/**
		 * Data null.
		 */
		try {
			SaltEncryption.decryptData(null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			// nothing to do
		}

		/**
		 * Data empty.
		 */
		try {
			SaltEncryption.decryptData("");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			// nothing to do
		}

	}

	@Test
	public void encryptAndDecryptSaltedData() throws LogicLayerInternalErrorException {

		String data = "1234567890abcdefghijklnmopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

		String encryptedSaltedData = SaltEncryption.encryptData(data);
		assertNotNull(encryptedSaltedData);
		assertFalse(data.equals(encryptedSaltedData));

		String decryptedData = SaltEncryption.decryptData(encryptedSaltedData);
		assertNotNull(decryptedData);
		assertEquals(data, decryptedData);

	}
}
