package com.kobil.utils.string;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class StringUtilsTest  {

	@Test
	public void filenameToClassname() {
		Assertions.assertEquals("com.kobil.ssms.logic", StringUtils.filenameToClassname("com/kobil/ssms/logic.class"));
		Assertions.assertEquals("com.kobil.ssms.logic", StringUtils.filenameToClassname("com/kobil\\ssms\\logic.class"));
		Assertions.assertEquals("com.kobil.ssms.logic", StringUtils.filenameToClassname("com\\kobil/ssms/logic.class"));
		
		try {
			StringUtils.filenameToClassname("com\\kobil/ssms/logic");
			Assertions.fail("Should have failed with exception, if path does not end with '.class'");
		} catch (StringIndexOutOfBoundsException e) {
			// expected
		}
		
		Assertions.assertEquals("com.kobbil.ssms.logic.class#internalFoo.logic.someother", StringUtils.filenameToClassname("com/kobbil/ssms/logic.class#internalFoo/logic/someother.class"), "Also irrelevant matches count as success.");
	}

	@Test
	public void toHex_ByteArrayIsNull() {
		Assertions.assertNull(StringUtils.toHex(null), "wrong value");
	}

	@Test
	public void toHex_ByteArrayIsEmpty() {
		Assertions.assertEquals("", StringUtils.toHex(new byte[0]), "wrong value");
	}

	@Test
	public void toHex_ByteArrayIsOK() {
		Assertions.assertEquals("41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7d", StringUtils.toHex("ApnToken1234567890abcdefg$%&/{[]}".getBytes()), "wrong value");
	}

	@Test
	public void toHex_withLen_ByteArrayIsNull() {
		Assertions.assertNull(StringUtils.toHex(null, 1), "wrong value");
	}

	@Test
	public void toHex_withLen_ByteArrayIsEmpty() {
		Assertions.assertEquals("", StringUtils.toHex(new byte[0], 0), "wrong value");
	}

	@Test
	public void toHex_withLen_LenIsNegative() {
		try {
			StringUtils.toHex("abc".getBytes(), -1);
			Assertions.fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			Assertions.assertEquals("Invalid length parameter: -1", e.getMessage(), "wrong message");
		}
	}

	@Test
	public void toHex_withLen_LenIsTooGreat() {
		try {
			StringUtils.toHex("abc".getBytes(), "abc".length()+1);
			Assertions.fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			Assertions.assertEquals("Invalid length parameter: 4", e.getMessage(), "wrong message");
		}
	}

	@Test
	public void toHex_withOffset_ByteArrayIsNull() {
		Assertions.assertNull(StringUtils.toHex(null, 2, 1), "wrong value");
	}

	@Test
	public void toHex_withOffset_ByteArrayIsEmpty() {
		try {
			StringUtils.toHex(new byte[0], 1, 0);
			Assertions.fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			Assertions.assertEquals("Invalid offset: 0", e.getMessage(), "wrong message");
		}
	}

	@Test
	public void toHex_withOffset_OffsetNegative() {
		try {
			StringUtils.toHex(new byte[1], 1, -1);
			Assertions.fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			Assertions.assertEquals("Invalid offset: -1", e.getMessage(), "wrong message");
		}
	}

	@Test
	public void toHex_withOffset_complete_ByteArrayIsOK() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		Assertions.assertEquals("41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7d", StringUtils.toHex(b, b.length, 0), "wrong value");
	}

	@Test
	public void toHex_withOffset_ByteArrayIsOK_OffsetTooLong() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		try {
			StringUtils.toHex(b, b.length, 10);
			Assertions.fail("exception expected");
		} catch (IndexOutOfBoundsException e) {
			Assertions.assertEquals("Index 33 is greater than length 33", e.getMessage(), "wrong message");
		}
	}

	@Test
	public void toHex_withOffset_ByteArrayIsOK() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		Assertions.assertEquals("33343536", StringUtils.toHex(b, 4, 10), "wrong value");
	}

	@Test
	public void toHex_withOffset_ByteArrayIsOK_LenNegative() {
		byte[] b = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		Assertions.assertEquals("3334353637383930616263646566672425262f7b5b5d7d", StringUtils.toHex(b, -1, 10), "wrong value");
	}

	@Test
	public void isStringEmpty_StringIsNull() {
		Assertions.assertTrue(StringUtils.isStringEmpty(null), "wrong value");
	}

	@Test
	public void isStringEmpty_StringIsEmpty() {
		Assertions.assertTrue(StringUtils.isStringEmpty(""), "wrong value");
	}

	@Test
	public void isStringEmpty_StringIsBlank() {
		Assertions.assertFalse(StringUtils.isStringEmpty(" "), "wrong value");
	}

	@Test
	public void isStringEmpty_StringIsOk() {
		Assertions.assertFalse(StringUtils.isStringEmpty("hallo"), "wrong value");
	}

	@Test
	public void isNonEmptyAsciiString_StringIsNull() {
		Assertions.assertFalse(StringUtils.isNonEmptyAsciiString(null), "wrong value");
	}

	@Test
	public void isNonEmptyAsciiString_StringIsEmpty() {
		Assertions.assertFalse(StringUtils.isNonEmptyAsciiString(""), "wrong value");
	}

	@Test
	public void isNonEmptyAsciiString_StringIsBlank() {
		Assertions.assertTrue(StringUtils.isNonEmptyAsciiString(" "), "wrong value");
	}

	@Test
	public void isNonEmptyAsciiStringy_StringIsOk() {
		Assertions.assertTrue(StringUtils.isNonEmptyAsciiString("hallo"), "wrong value");
	}

	@Test
	public void isNonEmptyAsciiStringy_StringContainsNonAscii() {
		Assertions.assertFalse(StringUtils.isNonEmptyAsciiString("Müll"), "wrong value");
	}

	@Test
	public void isNonEmptyAsciiStringy_StringContainsAscii() {
		// Attention: § is not ASCII !!
		Assertions.assertTrue(StringUtils.isNonEmptyAsciiString("Muell!\"$%&/()=?\\*+~'#_-.:,;|[]{}"), "wrong value");
	}

	@Test
	public void hexStringToByteArray_StringIsNull() {
		Assertions.assertNull(StringUtils.hexStringToByteArray(null), "should be null");
	}

	@Test
	public void hexStringToByteArray_NotEvenLength() {
		String hexStringNotEvenLength = "41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7";  // d at the end is missing !
		
		try {
			StringUtils.hexStringToByteArray(hexStringNotEvenLength);
			Assertions.fail("exception expected");
		} catch (RuntimeException e) {
			Assertions.assertEquals("string has not an even length: 41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7", e.getMessage(), "wrong message");
		}
	}

	@Test
	public void hexStringToByteArray_success() {
		String hexString = "41706e546f6b656e31323334353637383930616263646566672425262f7b5b5d7d";
		
		byte[] expected = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		Assertions.assertArrayEquals(expected, StringUtils.hexStringToByteArray(hexString), "wrong value");
	}

	@Test
	public void hexStringToByteArray_withBlanks_success() {
		String hexString = "4 1706e546 f6b656e3132  33343536373839306162636465666724 25262f7b5b5d7d ";
		
		byte[] expected = "ApnToken1234567890abcdefg$%&/{[]}".getBytes();
		Assertions.assertArrayEquals(expected, StringUtils.hexStringToByteArray(hexString), "wrong value");
	}

	@Test
	public void addLeadingZeros_success() {
		int value = 123;

		Assertions.assertEquals("0123", StringUtils.addLeadingZeros(value, 4), "wrong value");
		Assertions.assertEquals("00123", StringUtils.addLeadingZeros(value, 5), "wrong value");
		Assertions.assertEquals("000123", StringUtils.addLeadingZeros(value, 6), "wrong value");
	}

	@Test
	public void addLeadingZeros_success_lenAlreadyReached() {
		int value = 123;

		Assertions.assertEquals("123", StringUtils.addLeadingZeros(value, 0), "wrong value");
		Assertions.assertEquals("123", StringUtils.addLeadingZeros(value, 1), "wrong value");
		Assertions.assertEquals("123", StringUtils.addLeadingZeros(value, 2), "wrong value");
		Assertions.assertEquals("123", StringUtils.addLeadingZeros(value, 3), "wrong value");
	}

	@Test
	public void cutStringBasedOnChars_NullOrEmpty() {
		int maxLength = 4;

		// method returns delivered string, when delivered string is null or empty
        Assertions.assertNull(StringUtils.cutStringBasedOnChars(null, maxLength));
		Assertions.assertTrue(StringUtils.cutStringBasedOnChars("", maxLength).isEmpty());
	}

	@Test
	public void cutStringBasedOnChars_SmallerThanCutComment() {

		// method returns empty string, when requested maximum length is smaller than StringUtils.CUTCOMMENT
		int maxLength = 4;
		Assertions.assertTrue(maxLength < StringUtils.CUTCOMMENT.length());
		String s = "string";

		String r = StringUtils.cutStringBasedOnChars(s, maxLength);
		Assertions.assertEquals("stri", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCutMin() {

		int maxLength = 5;
		String s = "hallo";

		String r = StringUtils.cutStringBasedOnChars(s, maxLength);
		Assertions.assertEquals(s, r);
	}

	@Test
	public void cutStringBasedOnChars_MinimumCut() {

		int maxLength = 4;
		String string = createTestString(7, 'a');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		Assertions.assertEquals("aaaa", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCut_Ascii() {
		int maxLength = 256;
		String string = createTestString(maxLength, 'a');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		Assertions.assertEquals(string, r);
	}

	@Test
	public void cutStringBasedOnChars_Cut_Ascii() {
		int maxLength = 256;
		String string = createTestString(257, 'a');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
		Assertions.assertEquals(string.substring(0, 251) + "[CUT]", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCut_2ByteChars() {
		int maxLength = 256;
		String string = createTestString(maxLength, '\u00FC');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
        Assertions.assertEquals(r.getBytes(StandardCharsets.UTF_8).length, maxLength * 2);
		Assertions.assertEquals(string, r);
	}

	@Test
	public void cutStringBasedOnChars_Cut_2ByteChars() {
		int maxLength = 256;
		String string = createTestString(257, '\u00FC');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
        Assertions.assertEquals(251 * 2 + 5, r.getBytes(StandardCharsets.UTF_8).length);
		Assertions.assertEquals(string.substring(0, 251) + "[CUT]", r);
	}

	@Test
	public void cutStringBasedOnChars_NoCut_3ByteChars() {
		int maxLength = 256;
		String string = createTestString(maxLength, '\u6671');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
        Assertions.assertEquals(r.getBytes(StandardCharsets.UTF_8).length, maxLength * 3);
		Assertions.assertEquals(string, r);
	}

	@Test
	public void cutStringBasedOnChars_Cut_3ByteChars() {
		int maxLength = 256;
		String string = createTestString(257, '\u6671');

		String r = StringUtils.cutStringBasedOnChars(string, maxLength);
        Assertions.assertEquals(251 * 3 + 5, r.getBytes(StandardCharsets.UTF_8).length);
		Assertions.assertEquals(string.substring(0, 251) + "[CUT]", r);
	}

	private String createTestString(int length, char c) {
		StringBuilder builder = new StringBuilder(length);

		int i = 0;
		while (i++ < length) {
			builder.append(c);
		}
		String s = builder.toString();
		Assertions.assertEquals(length, s.length());
		return s;
	}
}
