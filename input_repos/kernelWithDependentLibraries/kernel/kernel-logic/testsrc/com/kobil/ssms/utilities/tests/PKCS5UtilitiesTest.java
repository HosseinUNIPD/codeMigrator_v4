package com.kobil.ssms.utilities.tests;

import java.util.Arrays;

import com.kobil.ssms.kernel.logic.util.PKCS5Utilities;

import junit.framework.TestCase;

/**
 * 
 * @author Christian Valentin, FlexSecure GmbH (Kobil Group)
 *
 */
public class PKCS5UtilitiesTest extends TestCase{

	public void testGenerateSalt() {

		//invalid message
		try {
			PKCS5Utilities.generateSalt(1, null);
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			//expected
		}

		//invalid salt length
		try {
			PKCS5Utilities.generateSalt(0, "some message");
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			//expected
		}

		//salt length > message length
		try {
			PKCS5Utilities.generateSalt(10000, "some message");
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			//expected
		}
		
		//valid
		assertTrue(Arrays.equals("some ".getBytes(), PKCS5Utilities.generateSalt(5, "some message")));
	}
}
