package com.kobil.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.regex.PatternSyntaxException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ValidationUtilsTest {

	private static final File NOT_EXISTING_FILE = new File("FileDoesNotExist");

	private static final File DIRECTORY = new File("testdata/validationUtils");

	private static final File FILE = new File("testdata/validationUtils/testfile.txt");

	private static final String EMPTY_MESSAGE = "Empty Message";

	private static final String REGEX_PATTERN_ALLOWED_CHARS = "^[a-zA-Z0-9.-]+$";

	@Test
    void containsIsoControllCharacters() {

		String test = "";
		Assertions.assertFalse(ValidationUtils.containsIsoControllCharacters(test));

		test = "abc";
		Assertions.assertFalse(ValidationUtils.containsIsoControllCharacters(test));

		test = "\n";
		Assertions.assertTrue(ValidationUtils.containsIsoControllCharacters(test));

		test = "\t";
		Assertions.assertTrue(ValidationUtils.containsIsoControllCharacters(test));
		
		byte[] b = {0x01, 0x02, 0x32, 0x33};
		test = new String(b);
		Assertions.assertTrue(ValidationUtils.containsIsoControllCharacters(test));
		
		Assertions.assertFalse(ValidationUtils.containsIsoControllCharacters("Contains no control characters"));
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_StringIsNull() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters(null, REGEX_PATTERN_ALLOWED_CHARS);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Input string must not be null or empty.", e.getMessage(), "Wrong message");
		}
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_StringIsEmpty() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("", REGEX_PATTERN_ALLOWED_CHARS);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("Input string must not be null or empty.", e.getMessage(), "Wrong message");
		}
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_StringIsBlank() {
		Assertions.assertFalse(ValidationUtils.containsOnlyAllowedCharacters(" ", REGEX_PATTERN_ALLOWED_CHARS), "wrong return value");
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_PatternIsNull() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("Test", (String)null);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("regexPattern of allowed characters must not be null or empty.", e.getMessage(), "Wrong message");
		}
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_PatternIsEmpty() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("Test", "");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("regexPattern of allowed characters must not be null or empty.", e.getMessage(), "Wrong message");
		}
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_PatternIsBlank() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("Test", " ");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("regexPattern of allowed characters must not be null or empty.", e.getMessage(), "Wrong message");
		}
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_success() {
		String testString = createAlphanumericString();
		boolean out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		Assertions.assertTrue(out, "Wrong return value for testString=" + testString);

		testString = testString + "-" + ".";
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		Assertions.assertTrue(out, "Wrong return value for testString=" + testString);
	}

	@Test
    void containsOnlyAllowedCharacters_RegexPattern_wrongChars() {
		String testString = "a\n";
		boolean out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		Assertions.assertFalse(out, "Wrong return value for testString=" + testString);

		testString = "b\t";
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		Assertions.assertFalse(out, "Wrong return value for testString=" + testString);

		testString = " ";
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		Assertions.assertFalse(out, "Wrong return value for testString=" + testString);

		byte[] b = {0x01, 0x02, 0x32};
		testString = new String(b, StandardCharsets.UTF_8);
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		Assertions.assertFalse(out, "Wrong return value for testString=" + testString);
	}

	@Test
    void isEqual_Param1IsNull() {
		Assertions.assertFalse(ValidationUtils.isEqual(null, "test"));
	}

	@Test
    void isEqual_Param2IsNull() {
		Assertions.assertFalse(ValidationUtils.isEqual("test", null));
	}

	@Test
    void isEqual_BothParamNull() {
		Assertions.assertFalse(ValidationUtils.isEqual(null, null));
	}

	@Test
    void isEqual_Param1IsEmpty() {
		Assertions.assertFalse(ValidationUtils.isEqual("", "test"));
	}

	@Test
    void isEqual_Param2IsEmpty() {
		Assertions.assertFalse(ValidationUtils.isEqual("test", ""));
	}

	@Test
    void isEqual_BothParamEmpty() {
		Assertions.assertFalse(ValidationUtils.isEqual("", ""));
	}

	@Test
    void isEqual_ParamsDiffer() {
		Assertions.assertFalse(ValidationUtils.isEqual("abc", "def"));
	}

	@Test
    void isEqual_ParamsDifferWhileNotCaseSensitive() {
		Assertions.assertFalse(ValidationUtils.isEqual("abc", "ABC"));
	}

	@Test
    void isEqual_success() {
		Assertions.assertTrue(ValidationUtils.isEqual("abc", "abc"));
	}

	@Test
    void isEqual_successByTrimming() {
		Assertions.assertTrue(ValidationUtils.isEqual("abc", " abc  "));
	}

	@Test
    void checkFileExists_FileIsNull() {
		Assertions.assertFalse(ValidationUtils.checkFileExists(null));
	}

	@Test
    void checkFileExists_FileDoesNotExist() {
		Assertions.assertFalse(ValidationUtils.checkFileExists(NOT_EXISTING_FILE));
	}

	@Test
    void checkFileExists_FileIsDirectory() {
		Assertions.assertFalse(ValidationUtils.checkFileExists(DIRECTORY));
	}

	@Test
    void checkFileExists_success() {
		Assertions.assertTrue(ValidationUtils.checkFileExists(FILE));
	}

	@Test
    void checkDirectoryExists_FileIsNull() {
		Assertions.assertFalse(ValidationUtils.checkDirectoryExists(null));
	}

	@Test
    void checkDirectoryExists_FileDoesNotExist() {
		Assertions.assertFalse(ValidationUtils.checkDirectoryExists(NOT_EXISTING_FILE));
	}

	@Test
    void checkDirectoryExists_FileIsNoDirectory() {
		Assertions.assertFalse(ValidationUtils.checkDirectoryExists(FILE));
	}

	@Test
    void checkDirectoryExists_success() {
		Assertions.assertTrue(ValidationUtils.checkDirectoryExists(DIRECTORY));
	}
	
	@Test
    void validateRange_success() {
		ValidationUtils.validateRange(3, 2, 4, "msg");
		ValidationUtils.validateRange(3, -2, 4, "msg");
		ValidationUtils.validateRange(-3, -4, 4, "msg");
		ValidationUtils.validateRange(3, 3, 3, "msg");
		ValidationUtils.validateRange(3, 2, 3, "msg");
		ValidationUtils.validateRange(3, 3, 4, "msg");
	}

	@Test
    void validateRange_Exception() {
		try {
			ValidationUtils.validateRange(1, 2, 4, "outside");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("outside", e.getMessage(), "wrong message");
		}

		try {
			ValidationUtils.validateRange(5, 2, 4, "outside");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("outside", e.getMessage(), "wrong message");
		}

		try {
			ValidationUtils.validateRange(-1, 0, 4, "outside");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("outside", e.getMessage(), "wrong message");
		}

		try {
			ValidationUtils.validateRange(-1, -4, -2, "outside");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("outside", e.getMessage(), "wrong message");
		}

		try {
			ValidationUtils.validateRange(4, 3, 3, "outside");
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("outside", e.getMessage(), "wrong message");
		}
	}

	@Test
    void validateNonEmptyArray_char() {
		try {
			ValidationUtils.validateNonEmptyArray((char[])null, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		char[] test = "".toCharArray();
		try {
			ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = "notEmpty".toCharArray();
		ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
	}

	@Test
    void validateNonEmptyArray_byte() {
		try {
			ValidationUtils.validateNonEmptyArray((byte[])null, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		byte[] test = "".getBytes();
		try {
			ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = "notEmpty".getBytes();
		ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
	}

	@Test
    void validateNumbersOnly() {
		try {
			ValidationUtils.validateNumbersOnly(null, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		String test = "";
		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = " ";
		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = "abc";
		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = " 123 ";
		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = "1.23";
		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals(EMPTY_MESSAGE, e.getMessage(), "wrong message");
		}

		test = "888";
		ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
	}
	
	@Test
    void checkNumbersOnly() {
		Assertions.assertFalse(ValidationUtils.checkNumbersOnly(null), "Must be false for null");
		Assertions.assertFalse(ValidationUtils.checkNumbersOnly(" "), "Must be trimmed empty");
		Assertions.assertFalse(ValidationUtils.checkNumbersOnly("abc"), "Must be false on letters only");
		Assertions.assertFalse(ValidationUtils.checkNumbersOnly(" 123 "), "Must be false if whitespaces are contained");
		Assertions.assertFalse(ValidationUtils.checkNumbersOnly("1.23"), "Must be false, if '.' is contained.");
		Assertions.assertFalse(ValidationUtils.checkNumbersOnly("-123"), "Must be false for negative numbers.");
		Assertions.assertTrue(ValidationUtils.checkNumbersOnly(Long.toString(Long.MAX_VALUE)), "Must be true, if only numbers are contained.");
		Assertions.assertTrue(ValidationUtils.checkNumbersOnly("1"), "Must be true, if only numbers are contained.");
		Assertions.assertTrue(ValidationUtils.checkNumbersOnly("888"), "Must be true, if only numbers are contained.");
	}
	
	@Test
    void checkNullOrEmpty() {
		Assertions.assertTrue(ValidationUtils.checkNullOrEmpty(null));
		Assertions.assertTrue(ValidationUtils.checkNullOrEmpty(""));
		Assertions.assertTrue(ValidationUtils.checkNullOrEmpty("  "));
		Assertions.assertTrue(ValidationUtils.checkNullOrEmpty("\t"));
		Assertions.assertTrue(ValidationUtils.checkNullOrEmpty("\r"));
		Assertions.assertTrue(ValidationUtils.checkNullOrEmpty("\n"));
		Assertions.assertFalse(ValidationUtils.checkNullOrEmpty("not empty string"));
	}
	
	@Test
    void validateNonEmptyString() {
		try {
			ValidationUtils.validateNonEmptyString(null, "null string parameter");
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("null string parameter", e.getMessage());
		}
		
		try {
			ValidationUtils.validateNonEmptyString((""), "empty string parameter");
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("empty string parameter", e.getMessage());
		}
		
		try {
			ValidationUtils.validateNonEmptyString((" "), "blank string parameter");
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("blank string parameter", e.getMessage());
		}
		
		ValidationUtils.validateNonEmptyString("not empty string", "whatever message");
	}
	
	@Test
    void validateNotNull() {
		try {
			ValidationUtils.validateNotNull(null, "empty object parameter");
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("empty object parameter", e.getMessage());
		}
		
		ValidationUtils.validateNotNull(new Object(), "whatever message");
	}

	@Test
    void isValidIPv4Address_null() {
		try {
			ValidationUtils.isValidIPv4Address(null, null);
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("ipAddress must not be null or empty.", e.getMessage());
		}
	}

	@Test
    void isValidIPv4Address_empty() {
		try {
			ValidationUtils.isValidIPv4Address("", null);
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("ipAddress must not be null or empty.", e.getMessage());
		}
	}

	@Test
    void isValidIPv4Address_blank() {
		try {
			ValidationUtils.isValidIPv4Address(" ", null);
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("ipAddress must not be null or empty.", e.getMessage());
		}
	}

	@Test
    void isValidIPv4Address_InvalidRegex() {
		try {
			ValidationUtils.isValidIPv4Address("192.168.256.56", "[");
			Assertions.fail("Exception expected.");
		} catch(PatternSyntaxException e) {
			Assertions.assertTrue(e.getMessage().startsWith("Unclosed character class near index 0"), "wreong message");
		}
	}

	@Test
    void isValidIPv4Address_MissingNumber() {
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address("192.168..56", null), "IP not detected as invalid");
	}

	@Test
    void isValidIPv4Address_NegativNumber() {
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address("192.168.-1.56", null), "IP not detected as invalid");
	}

	@Test
    void isValidIPv4Address_NumberTooHigh() {
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address("192.168.256.56", null), "IP not detected as invalid");
	}

	@Test
    void isValidIPv4Address_TooLessParts() {
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address("1.2.3", null), "IP not detected as invalid");
	}

	@Test
    void isValidIPv4Address_TooManyParts() {
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address("1.2.3.4.5", null), "IP not detected as invalid");
	}

	@Test
    void isValidIPv4Address_IPv6MustBeDenied() {
		String ipv6 = "2001:0db8:85a3:08d3:1319:8a2e:0370:7344";
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address(ipv6, null), "IPv6 is not detected as invalid");
	}

	@Test
    void isValidIPv4Address_TooManyParts_ButRegexAllowsAll() {
		String regexAllowsAll = ".*";
		Assertions.assertTrue(ValidationUtils.isValidIPv4Address("1.2.3.4.5", regexAllowsAll), "IP not detected as valid. Regex should allow all!");
	}

	@Test
    void isValidIPv4Address_WrongNumberBlock() {
		Assertions.assertFalse(ValidationUtils.isValidIPv4Address("256.17.1.1", null), "IP not detected as invalid");
	}

	@Test
    void isValidIPv4Address_GoodCases() {
		Assertions.assertTrue(ValidationUtils.isValidIPv4Address("3.2.1.0", null), "IP not detected as valid");
		Assertions.assertTrue(ValidationUtils.isValidIPv4Address("192.168.103.254", null), "IP not detected as valid");
		Assertions.assertTrue(ValidationUtils.isValidIPv4Address("23.200.159.3", null), "IP not detected as valid");
		Assertions.assertTrue(ValidationUtils.isValidIPv4Address("192.168.178.32", null), "IP not detected as valid");
	}

	@Test
    void isValidHostnameOrFqdn_null() {
		try {
			ValidationUtils.isValidHostnameOrFqdn(null, null);
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("hostname/FQDN must not be null or empty.", e.getMessage());
		}
	}

	@Test
    void isValidHostnameOrFqdn_empty() {
		try {
			ValidationUtils.isValidHostnameOrFqdn("", null);
			Assertions.fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("hostname/FQDN must not be null or empty.", e.getMessage());
		}
	}

	@Test
    void isValidHostnameOrFqdn_blank() {
		try {
			ValidationUtils.isValidHostnameOrFqdn(" ", null);
			Assertions.fail("isValidHostnameOrFqdn expected.");
		} catch(IllegalArgumentException e) {
			Assertions.assertEquals("hostname/FQDN must not be null or empty.", e.getMessage());
		}
	}

	@Test
    void isValidHostnameOrFqdn_InvalidRegex() {
		try {
			ValidationUtils.isValidHostnameOrFqdn("myHostname", "[");
			Assertions.fail("Exception expected.");
		} catch(PatternSyntaxException e) {
			Assertions.assertTrue(e.getMessage().startsWith("Unclosed character class near index 0"), "wreong message");
		}
	}

	@Test
    void isValidHostnameOrFqdn_DotBlank() {
		Assertions.assertFalse(ValidationUtils.isValidHostnameOrFqdn(". ", null), "Hostname or FQDN not detected as invalid");
	}

	@Test
    void isValidHostnameOrFqdn_LeadingHyphen() {
		Assertions.assertFalse(ValidationUtils.isValidHostnameOrFqdn("-a.com", null), "Hostname or FQDN not detected as invalid");
	}

	@Test
    void isValidHostnameOrFqdn_TrailingHyphen() {
		Assertions.assertFalse(ValidationUtils.isValidHostnameOrFqdn("a-.com", null), "Hostname or FQDN not detected as invalid");
	}

	@Test
    void isValidHostnameOrFqdn_TrailingHyphen_ButRegexAllows() {
		String regexAllowsAll = ".*";
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("a-.com", regexAllowsAll), "Hostname or FQDN not detected as valid. Regex should allow all!");
	}

	@Test
    void isValidHostnameOrFqdn_GoodCases_UpperCase() {
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("COM", null), "Hostname or FQDN not detected as valid");
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("GOOGLE.com", null), "Hostname or FQDN not detected as valid");
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("WWW.GOOGLE.COM", null), "Hostname or FQDN not detected as valid");
	}

	@Test
    void isValidHostnameOrFqdn_GoodCases_SeveralLevels() {
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("com", null), "Hostname or FQDN not detected as valid"); // 1 level domain
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("google.com", null), "Hostname or FQDN not detected as valid"); // 2 level domain
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("www.google.com", null), "Hostname or FQDN not detected as valid"); // 3 level domain
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6", null), "Hostname or FQDN not detected as valid"); // 127 level domain
	}

	@Test
    void isValidHostnameOrFqdn_GoodCases() {
		// leading digit
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("0.com", null), "Hostname or FQDN not detected as valid");
		// trailing digit
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("google.com1", null), "Hostname or FQDN not detected as valid");
		// all digit
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdn("123.com", null), "Hostname or FQDN not detected as valid");
	}

	/**This is the original issue of https://documentation.kobil.com/jira/browse/SSMSMAINT-232.
	 * 
	 */
	@Test
    void isValidHostnameOrFqdnOrIPv4_InvalidDns_https() {
		Assertions.assertFalse(ValidationUtils.isValidHostnameOrFqdnOrIPv4("http://a.b.com", null, null), "Parameter not detected as invalid");
	}

	@Test
    void isValidHostnameOrFqdnOrIPv4_InvalidDns() {
		Assertions.assertFalse(ValidationUtils.isValidHostnameOrFqdnOrIPv4("a-.com", null, null), "Parameter not detected as invalid");
	}

	@Test
    void isValidHostnameOrFqdnOrIPv4_ValidDns() {
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdnOrIPv4("www.google.com", null, null), "Parameter not detected as valid");
	}

	@Test
    void isValidHostnameOrFqdnOrIPv4_ValidIPv4() {
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdnOrIPv4("172.125.79.85", null, null), "Parameter not detected as valid");
	}

	/**The string "256.125.79.85" would be a valid FQDN, but we assume that it was intended an IPv4.
	 * <br>Therefore we deny!
	 * 
	 */
	@Test
    void isValidHostnameOrFqdnOrIPv4_InvalidIPv4_NotAcceptedBecauseIPv4Assumed() {
		Assertions.assertFalse(ValidationUtils.isValidHostnameOrFqdnOrIPv4("256.125.79.85", null, null), "Parameter should be assumed as invalid IPv4");
	}

	/**The string "a12.125.79.85" must be detected as valid FQDN, even it is nearly an IPv4.
	 * 
	 */
	@Test
    void isValidHostnameOrFqdnOrIPv4_InvalidIPv4_AcceptedBecauseHostnameAssumed() {
		Assertions.assertTrue(ValidationUtils.isValidHostnameOrFqdnOrIPv4("a12.125.79.85", null, null), "Parameter must be detected as valid FQDN");
	}

	private String createAlphanumericString() {
		StringBuilder sb = new StringBuilder();

		// numbers 0 - 9
		for (char c = '0'; c <= '9'; c++) {
			sb.append(c);
		}

		// capital letters A - Z
		for (char c = 'A'; c <= 'Z'; c++) {
			sb.append(c);
		}

		// lower case letters a - z
		for (char c = 'a'; c <= 'z'; c++) {
			sb.append(c);
		}
		return sb.toString();
	}
}
