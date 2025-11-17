package com.kobil.ssms.utilities.tests;

import java.util.Arrays;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.util.StringUtils;

import junit.framework.TestCase;

/**
 * @author Simon Kulessa / FlexSecure GmbH
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class StringUtilsTest extends TestCase {

	public void testReplacePathSlashes() {

		String path = StringUtils.replacePathSlashes("S:/Workspace_SSMS/\\ssms-dist\\testdata\\config\\");
		assertEquals("S:/Workspace_SSMS/ssms-dist/testdata/config/", path);
	}

	public void testContainsOnlyDigits() {
		assertTrue(StringUtils.containsOnlyDigits(""));
		assertTrue(StringUtils.containsOnlyDigits("0"));
		assertTrue(StringUtils.containsOnlyDigits("192382"));
		assertFalse(StringUtils.containsOnlyDigits("-192382"));
		assertFalse(StringUtils.containsOnlyDigits("192 382"));
		assertFalse(StringUtils.containsOnlyDigits("FFEB"));
	}

	// public void testToHex() {
	//
	// //test null case
	// assertNull(StringUtils.toHex(null));
	//
	// //test normal case
	// byte[] b = {(byte)0x01, (byte)0x02, (byte)0xFF};
	//
	// assertEquals("0102ff", StringUtils.toHex(b));
	//
	// //test one byte to hex
	// assertEquals("ff", StringUtils.toHex((byte)0xff));
	// assertEquals("01", StringUtils.toHex((byte)0x01));
	// }

	public void testHexStringToBinary() {

		byte[] b = { (byte) 0xFF };
		assertTrue(Arrays.equals(b, StringUtils.hexStringToByteArray("FF")));

		byte[] c = { (byte) 0x01 };
		assertTrue(Arrays.equals(c, StringUtils.hexStringToByteArray("01")));

		byte[] d = { (byte) 0x00, (byte) 0x01, (byte) 0x78 };
		assertTrue(Arrays.equals(d, StringUtils.hexStringToByteArray("000178")));

		assertNull(StringUtils.hexStringToByteArray(null));
	}

	public void testToBit() {

		assertEquals('0', StringUtils.toBit(false));

		assertEquals('1', StringUtils.toBit(true));
	}

	// public void testFillWith() {
	//
	// assertEquals("xxx", StringUtils.fillWith('x', 3));
	//
	// assertEquals("", StringUtils.fillWith('x', 0));
	// }

	@Test
	public void test_inverted_substring() {
		String authentication = "ABCDEF123456";

		assertEquals(null, StringUtils.invertedSubstring(authentication, 24, 0, true));
		assertEquals(null, StringUtils.invertedSubstring(authentication, 13, true));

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
