package com.kobil.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.regex.PatternSyntaxException;

import org.junit.Test;

public class ValidationUtilsTest {

	private static final File NOT_EXISTING_FILE = new File("FileDoesNotExist");

	private static final File DIRECTORY = new File("testdata/validationUtils");

	private static final File FILE = new File("testdata/validationUtils/testfile.txt");

	private static final String EMPTY_MESSAGE = "Empty Message";

	private static final String REGEX_PATTERN_ALLOWED_CHARS = "^[a-zA-Z0-9.-]+$";

	@Test
	public void containsIsoControllCharacters() {

		String test = "";
		assertFalse(ValidationUtils.containsIsoControllCharacters(test));

		test = "abc";
		assertFalse(ValidationUtils.containsIsoControllCharacters(test));

		test = "\n";
		assertTrue(ValidationUtils.containsIsoControllCharacters(test));

		test = "\t";
		assertTrue(ValidationUtils.containsIsoControllCharacters(test));
		
		byte[] b = {0x01, 0x02, 0x32, 0x33};
		test = new String(b);
		assertTrue(ValidationUtils.containsIsoControllCharacters(test));
		
		assertFalse(ValidationUtils.containsIsoControllCharacters("Contains no control characters")); 
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_StringIsNull() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters(null, REGEX_PATTERN_ALLOWED_CHARS);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong message", "Input string must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_StringIsEmpty() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("", REGEX_PATTERN_ALLOWED_CHARS);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong message", "Input string must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_StringIsBlank() {
		assertFalse("wrong return value", ValidationUtils.containsOnlyAllowedCharacters(" ", REGEX_PATTERN_ALLOWED_CHARS));
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_PatternIsNull() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("Test", (String)null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong message", "regexPattern of allowed characters must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_PatternIsEmpty() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("Test", "");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong message", "regexPattern of allowed characters must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_PatternIsBlank() {
		try {
			ValidationUtils.containsOnlyAllowedCharacters("Test", " ");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Wrong message", "regexPattern of allowed characters must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_success() {
		String testString = createAlphanumericString();
		boolean out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		assertTrue("Wrong return value for testString=" + testString, out);

		testString = testString + "-" + ".";
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		assertTrue("Wrong return value for testString=" + testString, out); 
	}

	@Test
	public void containsOnlyAllowedCharacters_RegexPattern_wrongChars() {
		String testString = "a\n";
		boolean out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		assertFalse("Wrong return value for testString=" + testString, out);

		testString = "b\t";
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		assertFalse("Wrong return value for testString=" + testString, out);

		testString = " ";
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		assertFalse("Wrong return value for testString=" + testString, out);

		byte[] b = {0x01, 0x02, 0x32};
		testString = new String(b, StandardCharsets.UTF_8);
		out = ValidationUtils.containsOnlyAllowedCharacters(testString, REGEX_PATTERN_ALLOWED_CHARS);
		assertFalse("Wrong return value for testString=" + testString, out);
	}

	@Test
	public void isEqual_Param1IsNull() {
		assertFalse(ValidationUtils.isEqual(null, "test"));
	}

	@Test
	public void isEqual_Param2IsNull() {
		assertFalse(ValidationUtils.isEqual("test", null));
	}

	@Test
	public void isEqual_BothParamNull() {
		assertFalse(ValidationUtils.isEqual(null, null));
	}

	@Test
	public void isEqual_Param1IsEmpty() {
		assertFalse(ValidationUtils.isEqual("", "test"));
	}

	@Test
	public void isEqual_Param2IsEmpty() {
		assertFalse(ValidationUtils.isEqual("test", ""));
	}

	@Test
	public void isEqual_BothParamEmpty() {
		assertFalse(ValidationUtils.isEqual("", ""));
	}

	@Test
	public void isEqual_ParamsDiffer() {
		assertFalse(ValidationUtils.isEqual("abc", "def"));
	}

	@Test
	public void isEqual_ParamsDifferWhileNotCaseSensitive() {
		assertFalse(ValidationUtils.isEqual("abc", "ABC"));
	}

	@Test
	public void isEqual_success() {
		assertTrue(ValidationUtils.isEqual("abc", "abc"));
	}

	@Test
	public void isEqual_successByTrimming() {
		assertTrue(ValidationUtils.isEqual("abc", " abc  "));
	}

	@Test
	public void checkFileExists_FileIsNull() {
		assertFalse(ValidationUtils.checkFileExists(null));
	}

	@Test
	public void checkFileExists_FileDoesNotExist() {
		assertFalse(ValidationUtils.checkFileExists(NOT_EXISTING_FILE));
	}

	@Test
	public void checkFileExists_FileIsDirectory() {
		assertFalse(ValidationUtils.checkFileExists(DIRECTORY));
	}

	@Test
	public void checkFileExists_success() {
		assertTrue(ValidationUtils.checkFileExists(FILE));
	}

	@Test
	public void checkDirectoryExists_FileIsNull() {
		assertFalse(ValidationUtils.checkDirectoryExists(null));
	}

	@Test
	public void checkDirectoryExists_FileDoesNotExist() {
		assertFalse(ValidationUtils.checkDirectoryExists(NOT_EXISTING_FILE));
	}

	@Test
	public void checkDirectoryExists_FileIsNoDirectory() {
		assertFalse(ValidationUtils.checkDirectoryExists(FILE));
	}

	@Test
	public void checkDirectoryExists_success() {
		assertTrue(ValidationUtils.checkDirectoryExists(DIRECTORY));
	}
	
	@Test
	public void validateRange_success() {
		ValidationUtils.validateRange(3, 2, 4, "msg");
		ValidationUtils.validateRange(3, -2, 4, "msg");
		ValidationUtils.validateRange(-3, -4, 4, "msg");
		ValidationUtils.validateRange(3, 3, 3, "msg");
		ValidationUtils.validateRange(3, 2, 3, "msg");
		ValidationUtils.validateRange(3, 3, 4, "msg");
	}

	@Test
	public void validateRange_Exception() {
		try {
			ValidationUtils.validateRange(1, 2, 4, "outside");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "outside", e.getMessage());
		}

		try {
			ValidationUtils.validateRange(5, 2, 4, "outside");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "outside", e.getMessage());
		}

		try {
			ValidationUtils.validateRange(-1, 0, 4, "outside");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "outside", e.getMessage());
		}

		try {
			ValidationUtils.validateRange(-1, -4, -2, "outside");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "outside", e.getMessage());
		}

		try {
			ValidationUtils.validateRange(4, 3, 3, "outside");
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "outside", e.getMessage());
		}
	}

	@Test
	public void validateNonEmptyArray_char() {

		char[] test = null;

		try {
			ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "".toCharArray();

		try {
			ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "notEmpty".toCharArray();

		ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);

	}

	@Test
	public void validateNonEmptyArray_byte() {

		byte[] test = null;

		try {
			ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "".getBytes();

		try {
			ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "notEmpty".getBytes();

		ValidationUtils.validateNonEmptyArray(test, EMPTY_MESSAGE);

	}

	@Test
	public void validateNumbersOnly() {

		String test = null;

		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = " ";

		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "abc";

		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = " 123 ";

		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "1.23";

		try {
			ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
		}

		test = "888";

		ValidationUtils.validateNumbersOnly(test, EMPTY_MESSAGE);

	}
	
	@Test
	public void checkNumbersOnly() {
		assertFalse("Must be false for null", ValidationUtils.checkNumbersOnly(null));
		assertFalse("Must be trimmed empty", ValidationUtils.checkNumbersOnly(" "));
		assertFalse("Must be false on letters only", ValidationUtils.checkNumbersOnly("abc"));
		assertFalse("Must be false if whitespaces are contained", ValidationUtils.checkNumbersOnly(" 123 "));
		assertFalse("Must be false, if '.' is contained.", ValidationUtils.checkNumbersOnly("1.23"));
		assertFalse("Must be false for negative numbers.", ValidationUtils.checkNumbersOnly("-123"));
		assertTrue("Must be true, if only numbers are contained.", ValidationUtils.checkNumbersOnly(Long.toString(Long.MAX_VALUE)));
		assertTrue("Must be true, if only numbers are contained.", ValidationUtils.checkNumbersOnly("1"));
		assertTrue("Must be true, if only numbers are contained.", ValidationUtils.checkNumbersOnly("888"));
	}
	
	@Test
	public void checkNullOrEmpty() {
		assertTrue(ValidationUtils.checkNullOrEmpty(null));
		assertTrue(ValidationUtils.checkNullOrEmpty(""));
		assertTrue(ValidationUtils.checkNullOrEmpty("  "));
		assertTrue(ValidationUtils.checkNullOrEmpty("\t"));
		assertTrue(ValidationUtils.checkNullOrEmpty("\r"));
		assertTrue(ValidationUtils.checkNullOrEmpty("\n"));
		assertFalse(ValidationUtils.checkNullOrEmpty("not empty string"));
	}
	
	@Test
	public void validateNonEmptyString() {
		try {
			ValidationUtils.validateNonEmptyString(null, "null string parameter");
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			//expected case
			assertEquals("null string parameter", e.getMessage());
		}
		
		try {
			ValidationUtils.validateNonEmptyString((""), "empty string parameter");
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			//expected case
			assertEquals("empty string parameter", e.getMessage());
		}
		
		try {
			ValidationUtils.validateNonEmptyString((" "), "blank string parameter");
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			//expected case
			assertEquals("blank string parameter", e.getMessage());
		}
		
		try {
			ValidationUtils.validateNonEmptyString("not empty string", "whatever message");
		} catch (Exception e) {
			fail("Unexpected exception");
		}
	}
	
	@Test
	public void validateNotNull() {
		
		try {
			ValidationUtils.validateNotNull(null, "empty object parameter");
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			//expected case
			assertEquals("empty object parameter", e.getMessage());
		}
		
		try {
			ValidationUtils.validateNotNull(new Object(), "whatever message");
		} catch (Exception e) {
			fail("Unexpected exception");
		}
	}

	@Test
	public void isValidIPv4Address_null() {
		try {
			ValidationUtils.isValidIPv4Address(null, null);
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("ipAddress must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isValidIPv4Address_empty() {
		try {
			ValidationUtils.isValidIPv4Address("", null);
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("ipAddress must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isValidIPv4Address_blank() {
		try {
			ValidationUtils.isValidIPv4Address(" ", null);
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("ipAddress must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isValidIPv4Address_InvalidRegex() {
		try {
			ValidationUtils.isValidIPv4Address("192.168.256.56", "[");
			fail("Exception expected.");
		} catch(PatternSyntaxException e) {
			assertTrue("wreong message", e.getMessage().startsWith("Unclosed character class near index 0"));
		}
	}

	@Test
	public void isValidIPv4Address_MissingNumber() {
		assertFalse("IP not detected as invalid", ValidationUtils.isValidIPv4Address("192.168..56", null));
	}

	@Test
	public void isValidIPv4Address_NegativNumber() {
		assertFalse("IP not detected as invalid", ValidationUtils.isValidIPv4Address("192.168.-1.56", null));
	}

	@Test
	public void isValidIPv4Address_NumberTooHigh() {
		assertFalse("IP not detected as invalid", ValidationUtils.isValidIPv4Address("192.168.256.56", null));
	}

	@Test
	public void isValidIPv4Address_TooLessParts() {
		assertFalse("IP not detected as invalid", ValidationUtils.isValidIPv4Address("1.2.3", null));
	}

	@Test
	public void isValidIPv4Address_TooManyParts() {
		assertFalse("IP not detected as invalid", ValidationUtils.isValidIPv4Address("1.2.3.4.5", null));
	}

	@Test
	public void isValidIPv4Address_IPv6MustBeDenied() {
		String ipv6 = "2001:0db8:85a3:08d3:1319:8a2e:0370:7344";
		assertFalse("IPv6 is not detected as invalid", ValidationUtils.isValidIPv4Address(ipv6, null));
	}

	@Test
	public void isValidIPv4Address_TooManyParts_ButRegexAllowsAll() {
		String regexAllowsAll = ".*";
		assertTrue("IP not detected as valid. Regex should allow all!", ValidationUtils.isValidIPv4Address("1.2.3.4.5", regexAllowsAll));
	}

	@Test
	public void isValidIPv4Address_WrongNumberBlock() {
		assertFalse("IP not detected as invalid", ValidationUtils.isValidIPv4Address("256.17.1.1", null));
	}

	@Test
	public void isValidIPv4Address_GoodCases() {
		assertTrue("IP not detected as valid", ValidationUtils.isValidIPv4Address("3.2.1.0", null));
		assertTrue("IP not detected as valid", ValidationUtils.isValidIPv4Address("192.168.103.254", null));
		assertTrue("IP not detected as valid", ValidationUtils.isValidIPv4Address("23.200.159.3", null));
		assertTrue("IP not detected as valid", ValidationUtils.isValidIPv4Address("192.168.178.32", null));
	}

	@Test
	public void isValidHostnameOrFqdn_null() {
		try {
			ValidationUtils.isValidHostnameOrFqdn(null, null);
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("hostname/FQDN must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isValidHostnameOrFqdn_empty() {
		try {
			ValidationUtils.isValidHostnameOrFqdn("", null);
			fail("IllegalArgumentException expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("hostname/FQDN must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isValidHostnameOrFqdn_blank() {
		try {
			ValidationUtils.isValidHostnameOrFqdn(" ", null);
			fail("isValidHostnameOrFqdn expected.");
		} catch(IllegalArgumentException e) {
			assertEquals("hostname/FQDN must not be null or empty.", e.getMessage());
		}
	}

	@Test
	public void isValidHostnameOrFqdn_InvalidRegex() {
		try {
			ValidationUtils.isValidHostnameOrFqdn("myHostname", "[");
			fail("Exception expected.");
		} catch(PatternSyntaxException e) {
			assertTrue("wreong message", e.getMessage().startsWith("Unclosed character class near index 0"));
		}
	}

	@Test
	public void isValidHostnameOrFqdn_DotBlank() {
		assertFalse("Hostname or FQDN not detected as invalid", ValidationUtils.isValidHostnameOrFqdn(". ", null));
	}

	@Test
	public void isValidHostnameOrFqdn_LeadingHyphen() {
		assertFalse("Hostname or FQDN not detected as invalid", ValidationUtils.isValidHostnameOrFqdn("-a.com", null));
	}

	@Test
	public void isValidHostnameOrFqdn_TrailingHyphen() {
		assertFalse("Hostname or FQDN not detected as invalid", ValidationUtils.isValidHostnameOrFqdn("a-.com", null));
	}

	@Test
	public void isValidHostnameOrFqdn_TrailingHyphen_ButRegexAllows() {
		String regexAllowsAll = ".*";
		assertTrue("Hostname or FQDN not detected as valid. Regex should allow all!", ValidationUtils.isValidHostnameOrFqdn("a-.com", regexAllowsAll));
	}

	@Test
	public void isValidHostnameOrFqdn_GoodCases_UpperCase() {
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("COM", null));
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("GOOGLE.com", null));
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("WWW.GOOGLE.COM", null));
	}

	@Test
	public void isValidHostnameOrFqdn_GoodCases_SeveralLevels() {
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("com", null)); // 1 level domain
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("google.com", null)); // 2 level domain
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("www.google.com", null)); // 3 level domain
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6.7.8.9.0.1.2.3.4.5.6", null)); // 127 level domain
	}

	@Test
	public void isValidHostnameOrFqdn_GoodCases() {
		// leading digit
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("0.com", null));
		// trailing digit
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("google.com1", null));
		// all digit
		assertTrue("Hostname or FQDN not detected as valid", ValidationUtils.isValidHostnameOrFqdn("123.com", null));
	}

	/**This is the original issue of https://documentation.kobil.com/jira/browse/SSMSMAINT-232.
	 * 
	 */
	@Test
	public void isValidHostnameOrFqdnOrIPv4_InvalidDns_https() {
		assertFalse("Parameter not detected as invalid", ValidationUtils.isValidHostnameOrFqdnOrIPv4("http://a.b.com", null, null));
	}

	@Test
	public void isValidHostnameOrFqdnOrIPv4_InvalidDns() {
		assertFalse("Parameter not detected as invalid", ValidationUtils.isValidHostnameOrFqdnOrIPv4("a-.com", null, null));
	}

	@Test
	public void isValidHostnameOrFqdnOrIPv4_ValidDns() {
		assertTrue("Parameter not detected as valid", ValidationUtils.isValidHostnameOrFqdnOrIPv4("www.google.com", null, null));
	}

	@Test
	public void isValidHostnameOrFqdnOrIPv4_ValidIPv4() {
		assertTrue("Parameter not detected as valid", ValidationUtils.isValidHostnameOrFqdnOrIPv4("172.125.79.85", null, null));
	}

	/**The string "256.125.79.85" would be a valid FQDN, but we assume that it was intended an IPv4.
	 * <br>Therefore we deny!
	 * 
	 */
	@Test
	public void isValidHostnameOrFqdnOrIPv4_InvalidIPv4_NotAcceptedBecauseIPv4Assumed() {
		assertFalse("Parameter should be assumed as invalid IPv4", ValidationUtils.isValidHostnameOrFqdnOrIPv4("256.125.79.85", null, null));
	}

	/**The string "a12.125.79.85" must be detected as valid FQDN, even it is nearly an IPv4.
	 * 
	 */
	@Test
	public void isValidHostnameOrFqdnOrIPv4_InvalidIPv4_AcceptedBecauseHostnameAssumed() {
		assertTrue("Parameter must be detected as valid FQDN", ValidationUtils.isValidHostnameOrFqdnOrIPv4("a12.125.79.85", null, null));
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
