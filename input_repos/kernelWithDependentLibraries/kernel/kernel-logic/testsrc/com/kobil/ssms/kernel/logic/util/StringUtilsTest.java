package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/**
 * This class contains test cases for {@link StringUtils}.
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 */
public class StringUtilsTest {

	private static final String ALLOWED_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-_";

	/**
	 * Tests the addLeadingZeros function with different parameters.
	 */
	@Test
	public void testAddLeadingZeros() {

		String result;

		result = StringUtils.addLeadingZeros(1, 3);
		assertEquals(3, result.length());
		assertEquals("001", result);

		result = StringUtils.addLeadingZeros(10, 2);
		assertEquals(2, result.length());
		assertEquals("10", result);

		result = StringUtils.addLeadingZeros(10, 4);
		assertEquals(4, result.length());
		assertEquals("0010", result);

		result = StringUtils.addLeadingZeros(10, 1);
		assertEquals(2, result.length());
		assertEquals("10", result);
	}
	
	@Test
	public void inputValid_allowedCharsNull() {
		try {
			StringUtils.inputValid(null, "teststring");
			fail("Exception expected.");
		} catch (AssertionError e) {
			assertEquals(StringUtils.ALLOWED_CHARS_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void inputValid_inputNull() {
		try {
			StringUtils.inputValid("0123456789", null);
			fail("Exception expected.");
		} catch (AssertionError e) {
			assertEquals(StringUtils.INPUT_MUST_NOT_BE_NULL, e.getMessage());
		}
	}

	@Test
	public void inputValid_inputInvalid() {
		assertFalse(StringUtils.inputValid("0123456789", "abcd"));
		assertFalse(StringUtils.inputValid("0123456789", "012345A6789"));
		assertFalse(StringUtils.inputValid("0123456789", "000111222333444555AAA666777888999"));
		assertFalse(StringUtils.inputValid("0123456789", "A0123456789"));
		assertFalse(StringUtils.inputValid("0123456789", "0123456789A"));
		assertFalse(StringUtils.inputValid("abcd", "0123456789"));
		assertFalse(StringUtils.inputValid("abcd", "ab1cd"));
		assertFalse(StringUtils.inputValid("abcd", "aaabbb111cccddd"));
		assertFalse(StringUtils.inputValid("abcd", "1abcd"));
		assertFalse(StringUtils.inputValid("abcd", "abcd1"));
		assertFalse(StringUtils.inputValid(ALLOWED_CHARS, "0123abcdd-_&"));
	}

	@Test
	public void inputValid_successful() {
		assertTrue(StringUtils.inputValid("0123456789", "1234"));
		assertTrue(StringUtils.inputValid("0123456789", "0123456789"));
		assertTrue(StringUtils.inputValid("0123456789", "000111222333444555666777888999"));
		assertTrue(StringUtils.inputValid("abcd", "ab"));
		assertTrue(StringUtils.inputValid("abcd", "abcd"));
		assertTrue(StringUtils.inputValid("abcd", "aaabbbcccddd"));
		assertTrue(StringUtils.inputValid(ALLOWED_CHARS, "0123abcdEFG-_"));
		assertTrue(StringUtils.inputValid(ALLOWED_CHARS, ALLOWED_CHARS + ALLOWED_CHARS + ALLOWED_CHARS));
	}
	
	@Test
	public void testReplaceMultipleRegexs_MatchFound() {
		
		String incoming = "<databaseEncryptionKey>SECRET_KEY</databaseEncryptionKey>" ;
		
		List<String> regexs = Arrays.asList("(<databaseEncryptionKey>).*?(</databaseEncryptionKey>)");

		String result = StringUtils.replaceMultipleRegexs(incoming, regexs, "$1*****$2");
		
		assertEquals("Secret data was not masked properly", "<databaseEncryptionKey>*****</databaseEncryptionKey>", result);
	}
	
	
	@Test
	public void testReplaceMultipleRegexs_MatchNotFound() {
		
		String incoming = "<notSecret>itDoesNotMatter</notSecret>" ;
		
		List<String> regexs = Arrays.asList("(<databaseEncryptionKey>).*?(</databaseEncryptionKey>)");

		String result = StringUtils.replaceMultipleRegexs(incoming, regexs, "$1*****$2");
		
		assertEquals("Incoming string should not be modified!!!", incoming, result);
	}

	@Test
	public void toHex_inputIsNull() {
		assertNull("toHex result is not null", StringUtils.toHex(null));
	}

	@Test
	public void toHex_inputIsEmpty() {
		byte[] emptyByteArray = "".getBytes(StandardCharsets.UTF_8);
		assertEquals("hexString must be empty", "", StringUtils.toHex(emptyByteArray));
	}

	@Test
	public void toHex_success() {
		byte[] input = "teststring".getBytes();
		String hexString = StringUtils.toHex(input);
		assertEquals("toHex result is wrong", "74657374737472696e67", hexString);

		byte[] inputReal = { 0x01, 0x1F, 0x07, (byte) 0xFD, 0x47, (byte) 0xa5, 0x12, 0x78 }; // JBreak(0x01) and Emulator(0x47)
		hexString = StringUtils.toHex(inputReal);
		assertEquals("toHex result is wrong", "011f07fd47a51278", hexString);
	}

	@Test
	public void hexStringToByteArray_inputIsNull() {
		assertNull("hexStringToByteArray result is not null", StringUtils.hexStringToByteArray(null));
	}

	@Test
	public void hexStringToByteArray_inputIsEmpty() {
		String emptyString = "";
		byte[] emptyByteArray = "".getBytes(StandardCharsets.UTF_8);
		assertArrayEquals("hexStringToByteArray result is not empty", emptyByteArray, StringUtils.hexStringToByteArray(emptyString));
	}

	@Test
	public void hexStringToByteArray_inputWrongLength() {
		try {
			StringUtils.hexStringToByteArray("123");
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals("string has not an even length", e.getMessage());
		}
	}

	@Test
	public void hexStringToByteArray_success() {
		byte[] input = "teststring".getBytes();
		String hexString = StringUtils.toHex(input);
		byte[] result = StringUtils.hexStringToByteArray(hexString);
		assertArrayEquals("hexStringToByteArray result is wrong", input, result);

		byte[] inputReal = { 0x01, 0x1F, 0x07, (byte) 0xFD, 0x47, (byte) 0xa5, 0x12, 0x78 }; // JBreak(0x01) and Emulator(0x47)
		hexString = StringUtils.toHex(inputReal);
		result = StringUtils.hexStringToByteArray(hexString);
		assertArrayEquals("hexStringToByteArray result is wrong", inputReal, result);
	}

	@Test
	public void isHexString_inputIsNull() {
		assertFalse("isHexString must return false for null input", StringUtils.isHexString(null));
	}

	@Test
	public void isHexString_inputIsEmpty() {
		assertFalse("isHexString must return false for empty input", StringUtils.isHexString(""));
	}

	@Test
	public void isHexString_inputWrongLength() {
		assertFalse("isHexString must return false for 0", StringUtils.isHexString("0"));
		assertFalse("isHexString must return false for 1A2", StringUtils.isHexString("1A2"));
		assertFalse("isHexString must return false for 1a2", StringUtils.isHexString("1a2"));
		assertFalse("isHexString must return false for 1A2B3", StringUtils.isHexString("1A2B3"));
		assertFalse("isHexString must return false for 1a2b3", StringUtils.isHexString("1a2b3"));
	}

	@Test
	public void isHexString_inputWrongCharacter() {
		assertFalse("isHexString must return false for 0G", StringUtils.isHexString("0G"));
		assertFalse("isHexString must return false for 0g", StringUtils.isHexString("0g"));
	}

	@Test
	public void isHexString_success() {
		assertTrue("isHexString must return true for 00", StringUtils.isHexString("00"));
		assertTrue("isHexString must return true for 7F", StringUtils.isHexString("7F"));
		assertTrue("isHexString must return true for 7f", StringUtils.isHexString("7f"));
		assertTrue("isHexString must return true for 007F", StringUtils.isHexString("007F"));
		assertTrue("isHexString must return true for 007f", StringUtils.isHexString("007f"));
		assertTrue("isHexString must return true for 001A2B3C4D5E7F", StringUtils.isHexString("001A2B3C4D5E7F"));
		assertTrue("isHexString must return true for 001a2b3c4d5e7f", StringUtils.isHexString("001a2b3c4d5e7f"));

		byte[] inputReal = { 0x01, 0x1F, 0x07, (byte) 0xFD, 0x47, (byte) 0xa5, 0x12, 0x78 }; // JBreak(0x01) and Emulator(0x47)
		String hexString = StringUtils.toHex(inputReal);
		assertTrue("isHexString must return true for " + hexString, StringUtils.isHexString(hexString));
	}

	@Test
	public void isHexString_ReturnFalse() {
		String oldFormatOfClientRisks = "JBreak[1](1f0283)";
		assertFalse("isHexString must return false for " + oldFormatOfClientRisks, StringUtils.isHexString(oldFormatOfClientRisks));
		oldFormatOfClientRisks = "[83](f36743)";
		assertFalse("isHexString must return false for " + oldFormatOfClientRisks, StringUtils.isHexString(oldFormatOfClientRisks));
		oldFormatOfClientRisks = "JBreak[1](1f0283),Manipulation[2](1f0284),[83](f36743)";
		assertFalse("isHexString must return false for " + oldFormatOfClientRisks, StringUtils.isHexString(oldFormatOfClientRisks));
	}

	@Test
	public void equalIgnoreCaseAndDelimiters() {
		String s1 = null;
		String s2 = null;
		assertTrue("StringUtils.equalIgnoreCaseAndDelimiters does not work properly", StringUtils.equalIgnoreCaseAndDelimiters(s1, s2));
		s1 = "";
		assertFalse("StringUtils.equalIgnoreCaseAndDelimiters does not work properly", StringUtils.equalIgnoreCaseAndDelimiters(s1, s2));
		s2 = s1;
		assertTrue("StringUtils.equalIgnoreCaseAndDelimiters does not work properly", StringUtils.equalIgnoreCaseAndDelimiters(s1, s2));
		s1 = null;
		assertFalse("StringUtils.equalIgnoreCaseAndDelimiters does not work properly", StringUtils.equalIgnoreCaseAndDelimiters(s1, s2));
		s1 = "test";
		s2 = new StringBuilder().append("test").toString();
		assertTrue("StringUtils.equalIgnoreCaseAndDelimiters does not work properly", StringUtils.equalIgnoreCaseAndDelimiters(s1, s2));

		assertTrue("StringUtils.equalIgnoreCaseAndDelimiters does not work properly", StringUtils.equalIgnoreCaseAndDelimiters("testVariable123", "Te St_va  riAb_le 1_2_3   "));
	}
	
	@Test
	public void testAppend() {
		StringBuilder sb = new StringBuilder("smth");
		
		StringUtils.append(sb, new Byte((byte) 1));
		assertEquals("Unexpected result", "smth,1", sb.toString());
		
		StringUtils.append(sb, new Short((short) 2));
		assertEquals("Unexpected result", "smth,1,2", sb.toString());
		
		StringUtils.append(sb, new Integer(3));
		assertEquals("Unexpected result", "smth,1,2,3", sb.toString());
		
		StringUtils.append(sb, "some string");
		assertEquals("Unexpected result", "smth,1,2,3,some string", sb.toString());
		
		StringUtils.append(sb, "");
		assertEquals("Unexpected result", "smth,1,2,3,some string,", sb.toString());
		
		StringUtils.append(sb, null);
		assertEquals("Unexpected result", "smth,1,2,3,some string,,", sb.toString());
	}
	
	@Test
	public void testAppendWithQuotes() {
		StringBuilder sb = new StringBuilder("smth");
		
		StringUtils.appendWithQuotes(sb, "simple");
		assertEquals("Unexpected result", "smth,\"simple\"", sb.toString());
		
		StringUtils.appendWithQuotes(sb, "with space");
		assertEquals("Unexpected result", "smth,\"simple\",\"with space\"", sb.toString());
		
		StringUtils.appendWithQuotes(sb, "");
		assertEquals("Unexpected result", "smth,\"simple\",\"with space\",\"\"", sb.toString());
		
		StringUtils.appendWithQuotes(sb, null);
		assertEquals("Unexpected result", "smth,\"simple\",\"with space\",\"\",", sb.toString());
		
		StringUtils.appendWithQuotes(sb, "he said \"Hello!\"");
		assertEquals("Unexpected result", "smth,\"simple\",\"with space\",\"\",,\"he said \"\"Hello!\"\"\"", sb.toString());
		
		
	}
	
}
