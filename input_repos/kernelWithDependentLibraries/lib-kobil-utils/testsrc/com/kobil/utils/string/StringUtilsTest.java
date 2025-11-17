package com.kobil.utils.string;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class StringUtilsTest  {

	@Test
	public void testFilenameToClassname() {
		assertEquals("com.kobil.ssms.logic", StringUtils.filenameToClassname("com/kobil/ssms/logic.class"));
		assertEquals("com.kobil.ssms.logic", StringUtils.filenameToClassname("com/kobil\\ssms\\logic.class"));
		assertEquals("com.kobil.ssms.logic", StringUtils.filenameToClassname("com\\kobil/ssms/logic.class"));
		
		try {
			StringUtils.filenameToClassname("com\\kobil/ssms/logic");
			fail("Should have failed with exception, if path does not end with '.class'");
		} catch (StringIndexOutOfBoundsException e) {
			// expected
		}
		
		assertEquals("Also irrelevant matches count as success.",
				"com.kobbil.ssms.logic.class#internalFoo.logic.someother",
				StringUtils.filenameToClassname("com/kobbil/ssms/logic.class#internalFoo/logic/someother.class"));
	}

	@Test
	public void toHex_ByteArrayIsNull() {
		assertNull("wrong value", StringUtils.toHex(null));
	}

	@Test
	public void toHex_ByteArrayIsEmpty() {
		assertEquals("wrong value", "", StringUtils.toHex(new byte[0]));
	}

	@Test
	public void toHex_ByteArrayIsOK() {
		assertEquals("wrong value", "41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7d", StringUtils.toHex("ApnToken1234567890abcdefg$%&/{[]}".getBytes()));
	}

	@Test
	public void toHex_withLen_ByteArrayIsNull() {
		assertNull("wrong value", StringUtils.toHex(null, 1));
	}

	@Test
	public void toHex_withLen_ByteArrayIsEmpty() {
		assertEquals("wrong value", "", StringUtils.toHex(new byte[0], 0));
	}

	@Test
	public void toHex_withLen_LenIsNegative() {
		try {
			StringUtils.toHex("abc".getBytes(), -1);
			fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			assertEquals("wrong message", "Invalid length parameter: -1", e.getMessage());
		}
	}

	@Test
	public void toHex_withLen_LenIsTooGreat() {
		try {
			StringUtils.toHex("abc".getBytes(), "abc".length()+1);
			fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			assertEquals("wrong message", "Invalid length parameter: 4", e.getMessage());
		}
	}

	@Test
	public void toHex_withOffset_ByteArrayIsNull() {
		assertNull("wrong value", StringUtils.toHex(null, 2, 1));
	}

	@Test
	public void toHex_withOffset_ByteArrayIsEmpty() {
		try {
			StringUtils.toHex(new byte[0], 1, 0);
			fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			assertEquals("wrong message", "Invalid offset: 0", e.getMessage());
		}
	}

	@Test
	public void toHex_withOffset_OffsetNegative() {
		try {
			StringUtils.toHex(new byte[1], 1, -1);
			fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			assertEquals("wrong message", "Invalid offset: -1", e.getMessage());
		}
	}

	@Test
	public void toHex_withOffset_complete_ByteArrayIsOK() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		assertEquals("wrong value", "41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7d", StringUtils.toHex(b, b.length, 0));
	}

	@Test
	public void toHex_withOffset_ByteArrayIsOK_OffsetTooLong() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		try {
			StringUtils.toHex(b, b.length, 10);
			fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			assertEquals("wrong message", "Index 33 is greater than length 33", e.getMessage());
		}
	}

	@Test
	public void toHex_withOffset_ByteArrayIsOK() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		assertEquals("wrong value", "33343536", StringUtils.toHex(b, 4, 10));
	}

	@Test
	public void toHex_withOffset_ByteArrayIsOK_LenNegative() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		assertEquals("wrong value", "3334353637383930616263646566672425262f7b5b5d7d", StringUtils.toHex(b, -1, 10));
	}

	@Test
	public void isStringEmpty_StringIsNull() {
		assertTrue("wrong value", StringUtils.isStringEmpty(null));
	}

	@Test
	public void isStringEmpty_StringIsEmpty() {
		assertTrue("wrong value", StringUtils.isStringEmpty(""));
	}

	@Test
	public void isStringEmpty_StringIsBlank() {
		assertFalse("wrong value", StringUtils.isStringEmpty(" "));
	}

	@Test
	public void isStringEmpty_StringIsOk() {
		assertFalse("wrong value", StringUtils.isStringEmpty("hallo"));
	}

	@Test
	public void isNonEmptyAsciiString_StringIsNull() {
		assertFalse("wrong value", StringUtils.isNonEmptyAsciiString(null));
	}

	@Test
	public void isNonEmptyAsciiString_StringIsEmpty() {
		assertFalse("wrong value", StringUtils.isNonEmptyAsciiString(""));
	}

	@Test
	public void isNonEmptyAsciiString_StringIsBlank() {
		assertTrue("wrong value", StringUtils.isNonEmptyAsciiString(" "));
	}

	@Test
	public void isNonEmptyAsciiStringy_StringIsOk() {
		assertTrue("wrong value", StringUtils.isNonEmptyAsciiString("hallo"));
	}

	@Test
	public void isNonEmptyAsciiStringy_StringContainsNonAscii() {
		assertFalse("wrong value", StringUtils.isNonEmptyAsciiString("Müll"));
	}

	@Test
	public void isNonEmptyAsciiStringy_StringContainsAscii() {
		// Attention: § is not ASCII !!
		assertTrue("wrong value", StringUtils.isNonEmptyAsciiString("Muell!\"$%&/()=?\\*+~'#_-.:,;|[]{}"));
	}

	@Test
	public void hexStringToByteArray_StringIsNull() {
		assertNull("should be null", StringUtils.hexStringToByteArray(null));
	}

	@Test
	public void hexStringToByteArray_NotEvenLength() {
		String hexStringNotEvenLength = "41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7";  // d at the end is missing !
		
		try {
			StringUtils.hexStringToByteArray(hexStringNotEvenLength);
			fail("exception expected");
		} catch (RuntimeException e) {
			assertEquals("wrong message", "string has not an even length: 41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7", e.getMessage());
		}
	}

	@Test
	public void hexStringToByteArray_success() {
		String hexString = "41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7d";
		
		byte[] expected = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		assertArrayEquals("wrong value", expected, StringUtils.hexStringToByteArray(hexString));
	}

	@Test
	public void hexStringToByteArray_withBlanks_success() {
		String hexString = "4 1706e546 f6b656e3132  33343536373839306162636465666724 25262f7b5b5d7d ";
		
		byte[] expected = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		assertArrayEquals("wrong value", expected, StringUtils.hexStringToByteArray(hexString));
	}

	@Test
	public void addLeadingZeros_success() {
		int value = 123;

		assertEquals("wrong value", "0123", StringUtils.addLeadingZeros(value, 4));
		assertEquals("wrong value", "00123", StringUtils.addLeadingZeros(value, 5));
		assertEquals("wrong value", "000123", StringUtils.addLeadingZeros(value, 6));
	}

	@Test
	public void addLeadingZeros_success_lenAlreadyReached() {
		int value = 123;

		assertEquals("wrong value", "123", StringUtils.addLeadingZeros(value, 0));
		assertEquals("wrong value", "123", StringUtils.addLeadingZeros(value, 1));
		assertEquals("wrong value", "123", StringUtils.addLeadingZeros(value, 2));
		assertEquals("wrong value", "123", StringUtils.addLeadingZeros(value, 3));
	}

	@Test
	public void cutStringBasedOnChars_NullOrEmpty() {
		int maxLength = 4;

		// method returns delivered string, when delivered string is null or empty
		String s = null;
		String r = StringUtils.cutStringBasedOnChars(s, maxLength);
		assertTrue(r == null);

		s = "";
		r = StringUtils.cutStringBasedOnChars(s, maxLength);
		assertTrue(r.isEmpty());
	}

	@Test
	public void cutStringBasedOnChars_SmallerThanCutComment() {

		// method returns empty string, when requested maximum length is smaller than StringUtils.CUTCOMMENT
		int maxLength = 4;
		assertTrue(maxLength < StringUtils.CUTCOMMENT.length());
		String s = "string";

		String r = StringUtils.cutStringBasedOnChars(s, maxLength);
		assertEquals("stri", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCutMin() {

		int maxLength = 5;
		String s = "hallo";

		String r = StringUtils.cutStringBasedOnChars(s, maxLength);
		assertEquals(s, r);
	}

	@Test
	public void cutStringBasedOnChars_MinimumCut() {

		int maxLength = 4;
		String string = createTestString(7, 'a');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertEquals("aaaa", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCut_Ascii() {
		int maxLength = 256;
		String string = createTestString(maxLength, 'a');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertEquals(string, r);
	}

	@Test
	public void cutStringBasedOnChars_Cut_Ascii() {
		int maxLength = 256;
		String string = createTestString(257, 'a');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertEquals(string.substring(0, 251) + "[CUT]", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCut_2ByteChars() {
		int maxLength = 256;
		String string = createTestString(maxLength, '\u00FC');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertTrue(r.getBytes(StandardCharsets.UTF_8).length == maxLength*2);
		assertEquals(string, r);
	}

	@Test
	public void cutStringBasedOnChars_Cut_2ByteChars() {
		int maxLength = 256;
		String string = createTestString(257, '\u00FC');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertTrue(r.getBytes(StandardCharsets.UTF_8).length == 251*2 + 5);
		assertEquals(string.substring(0, 251) + "[CUT]", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCut_3ByteChars() {
		int maxLength = 256;
		String string = createTestString(maxLength, '\u6671');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertTrue(r.getBytes(StandardCharsets.UTF_8).length == maxLength*3);
		assertEquals(string, r);
	}

	@Test
	public void cutStringBasedOnChars_Cut_3ByteChars() {
		int maxLength = 256;
		String string = createTestString(257, '\u6671');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		assertTrue(r.getBytes(StandardCharsets.UTF_8).length == 251*3 + 5);
		assertEquals(string.substring(0, 251) + "[CUT]", r);
	}

	private String createTestString(int length, char c) {
		StringBuilder builder = new StringBuilder(length);

		int i = 0;
		while (i++ < length) {
			builder.append(c);
		}
		String s = builder.toString();
		assertEquals(length, s.length());
		return s;
	}
}
