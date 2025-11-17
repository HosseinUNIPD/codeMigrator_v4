package com.kobil.ssms.utilities.tests;

import com.kobil.ssms.kernel.logic.logic.util.PKCS5Utilities;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * 
 * @author Christian Valentin, Joachim Frank
 *
 */
public class PKCS5UtilitiesTest {

	@Test
	public void generateSalt_MessageIsNull() {
		try {
			PKCS5Utilities.generateSalt(1, null);
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Parameter message must not be null/empty.", e.getMessage(), "Wrong error message");
		}
	}


	@Test
	public void generateSalt_MessageIsEmpty() {
		try {
			PKCS5Utilities.generateSalt(1, "");
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Parameter message must not be null/empty.", e.getMessage(), "Wrong error message");
		}
	}

	@Test
	public void generateSalt_InvalidSaltLength() {
		try {
			PKCS5Utilities.generateSalt(0, "some message");
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Parameter saltLength must be a positive number greater/equal one.", e.getMessage(), "Wrong error message");
		}
	}

	@Test
	public void generateSalt_MessageTooSmall() {
		try {
			PKCS5Utilities.generateSalt(10000, "some message");
			fail("IllegalArgumentException expected.");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Message to small for the saltLength value.", e.getMessage(), "Wrong error message");
		}
	}

	@Test
	public void generateSalt_success() {
		byte[] result = PKCS5Utilities.generateSalt(7, "some message");
        Assertions.assertArrayEquals("some me".getBytes(), result);
	}
}
