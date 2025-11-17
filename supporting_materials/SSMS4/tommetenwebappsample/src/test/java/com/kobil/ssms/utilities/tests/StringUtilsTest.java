package com.kobil.ssms.utilities.tests;

import com.kobil.ssms.kernel.logic.logic.util.StringUtils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Simon Kulessa / Joachim Frank
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class StringUtilsTest {

	@Test
	public void replacePathSlashes() {
		String path = StringUtils.replacePathSlashes("S:/Workspace_SSMS/\\ssms-dist\\testdata\\config\\");
		assertEquals("S:/Workspace_SSMS/ssms-dist/testdata/config/", path);
	}

	@Test
	public void containsOnlyDigits() {
		assertTrue(StringUtils.containsOnlyDigits(""));
		assertTrue(StringUtils.containsOnlyDigits("0"));
		assertTrue(StringUtils.containsOnlyDigits("192382"));
		assertFalse(StringUtils.containsOnlyDigits("-192382"));
		assertFalse(StringUtils.containsOnlyDigits("192 382"));
		assertFalse(StringUtils.containsOnlyDigits("FFEB"));
	}

	@Test
	public void hexStringToByteArray() {
		byte[] b = { (byte) 0xFF };
        assertArrayEquals(b, StringUtils.hexStringToByteArray("FF"));

		byte[] c = { (byte) 0x01 };
        assertArrayEquals(c, StringUtils.hexStringToByteArray("01"));

		byte[] d = { (byte) 0x00, (byte) 0x01, (byte) 0x78 };
        assertArrayEquals(d, StringUtils.hexStringToByteArray("000178"));

		assertNull(StringUtils.hexStringToByteArray(null));
	}

	@Test
	public void toBit() {
		assertEquals('0', StringUtils.toBit(false));

		assertEquals('1', StringUtils.toBit(true));
	}

	@Test
	public void invertedSubstring() {
		String authentication = "ABCDEF123456";

        assertNull(StringUtils.invertedSubstring(authentication, 24, 0, true));
        assertNull(StringUtils.invertedSubstring(authentication, 13, true));

		// only start parameters
		assertEquals("ABCDEF123456", StringUtils.invertedSubstring(authentication, 0, true));
		assertEquals("ABCDEF1234", StringUtils.invertedSubstring(authentication, 2, true));
		assertEquals("ABCDEF", StringUtils.invertedSubstring(authentication, 6, true));

		// start and end parameters
		assertEquals("123456", StringUtils.invertedSubstring(authentication, 0, 6, true));
		assertEquals("EF123456", StringUtils.invertedSubstring(authentication, 0, 8, true));

		authentication = "ABCDEF12345678";

		// only start parameters
		assertEquals("ABCDEF12345678", StringUtils.invertedSubstring(authentication, 0, true));
		assertEquals("ABCDEF123456", StringUtils.invertedSubstring(authentication, 2, true));

		// start and end parameters
		assertEquals("345678", StringUtils.invertedSubstring(authentication, 0, 6, true));
		assertEquals("12345678", StringUtils.invertedSubstring(authentication, 0, authentication.length() - 6, true));
		assertEquals("12345678", StringUtils.invertedSubstring(authentication, 0, 8, true));
	}
}