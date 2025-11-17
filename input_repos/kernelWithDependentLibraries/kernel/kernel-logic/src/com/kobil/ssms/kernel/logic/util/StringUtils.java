package com.kobil.ssms.kernel.logic.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 
 * @author Jens Zoerkler
 * @author Volker Roth
 * @author Simon Kulessa
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Tommaso Nuccio [FlexSecure GmbH]
 * @author Markus Alberstadt / Kobil Systems GmbH
 * 
 */
public class StringUtils {

	static final String INPUT_MUST_NOT_BE_NULL = "input must not be null";
	static final String ALLOWED_CHARS_MUST_NOT_BE_NULL = "allowedChars must not be null";
	static final String STRING_MUST_NOT_BE_NULL = "string must not be null";
	static final String REGEXS_MUST_NOT_BE_NULL = "regexs must not be null";
	static final String REPLACEMENT_MUST_NOT_BE_NULL = "replacement must not be null";
	static final String DELIMITERS_REGEXP = "[_ ]";

	/**
	 * Convert a path to a class file to a class name. ripped from
	 * Weld/URLScanner
	 * 
	 * @param filename
	 *            the file name
	 * @return classname
	 */
	public static String filenameToClassname(String filename) {
		return filename.substring(0, filename.lastIndexOf(".class")).replace('/', '.').replace('\\', '.');
	}

	/**
	 * Used to transform bytes into a hexadecimal string representation -
	 * basically a convenience method which facilitates debugging and
	 * verification.
	 */
	private static final String HEX = "0123456789abcdef";
	
	private static final String HEX_CHARACTERS = "0123456789abcdefABCDEF";

	/**
	 * Encodes a byte array into a hexadecimal string representation. Only
	 * <code>len</code> bytes are encoded.
	 * 
	 * @param b
	 *            The input byte array.
	 * @param len
	 *            Number of bytes to encode
	 * @return The string with the hexadecimal representation.
	 */
	static public String toHex(byte[] b, int len) {
		StringBuilder builder;
		int i;

		builder = new StringBuilder(len * 2);

		for (i = 0; i < len; i++) {
			builder.append(HEX.charAt((b[i] >> 4) & 15));
			builder.append(HEX.charAt(b[i] & 15));
		}
		return builder.toString();
	}

	/**
	 * Encodes a byte array into a hexadecimal string representation.
	 * 
	 * @param b
	 *            The input byte array.
	 * @return The string with the hexadecimal representation, if the input was
	 *         null, the function returns null
	 */
	static public String toHex(byte[] b) {
		if (b != null) {
			return toHex(b, b.length);
		} else {
			return null;
		}
	}

	private static String clearWhiteSpace(String s) {
		StringBuffer result = new StringBuffer();
		char buf;
		for (int i = 0; i < s.length(); i++) {
			buf = s.charAt(i);
			if (buf != ' ') {
				result.append(buf);
			}
		}
		return result.toString();
	}

	/**
	 * convert a String with hex numbers to a byte array. white spaces will be
	 * filtered
	 * 
	 * @param String
	 *            with even length of Hexadezimal digits
	 * @return byte array of this digits (2 digits -> 1 byte) or null, if
	 *         conversion is not possible
	 */
	public static byte[] hexStringToByteArray(String s) {
		if (s == null) {
			return null;
		}
		// String str=new String(s).trim();
		String str = clearWhiteSpace(s);
		if (str.length() % 2 != 0) {
			throw new RuntimeException("string has not an even length");
		}
		byte[] ret = null;
		ret = new byte[str.length() / 2];
		for (int i = 0; i < str.length(); i = i + 2) {
			String onebyte = str.substring(i, i + 2);
			int onebyteasint = Integer.parseInt(onebyte, 16);
			ret[i / 2] = (byte) onebyteasint;
		}
		return ret;
	}

	/**
	 * Checks whether the input string contains illegal characters.
	 * 
	 * Illegal characters are '+', ',' and '"'.
	 * 
	 * @param input
	 *            input string
	 * @param optional
	 *            can be null
	 * 
	 * @return TRUE | FALSE
	 */
	static public boolean checkInput(final String input) {
		return StringUtils.checkInput(input, false);
	}

	/**
	 * Checks whether the input string contains illegal characters.
	 * 
	 * Illegal characters are '+', ',' and '"'.
	 * 
	 * @param input
	 *            input string
	 * @param optional
	 *            can be null
	 * 
	 * @return TRUE | FALSE
	 */
	static public boolean checkInput(final String input, final boolean optional) {

		if (input == null) {
			return optional;
		}

		List<String> illegalCharacters = new ArrayList<String>();
		illegalCharacters.add("+");
		illegalCharacters.add(",");
		illegalCharacters.add("\"");

		for (String c : illegalCharacters) {
			if (input.contains(c)) {
				return false;
			}
		}

		return true;
	}

	public static char toBit(boolean value) {
		if (value == false) {
			return '0';
		} else {
			return '1';
		}
	}

	public static String replacePathSlashes(String currentPath) {

		String path = currentPath;
		path = path.replace('\\', '/');
		path = path.replaceAll("[/]+", "/");
		if (!path.endsWith("/")) {
			path = path + "/";
		}

		return path;
	}

	public static final boolean containsOnlyDigits(String s) {
		for (int i = 0; i < s.length(); i++) {
			if (!Character.isDigit(s.charAt(i))) {
				return false;
			}
		}
		return true;
	}

	public static String generateNumericRandomString(int length, SecureRandom random) {

		if (random == null) {
			random = new SecureRandom();
		}
		StringBuilder res = new StringBuilder();

		for (int i = 0; i < 5; i++) {
			res.append(random.nextInt(10));
		}
		return res.toString();
	}

	/**
	 * Replace all occurrences of str1 in StringBuffer str with str2.
	 * 
	 * @param str
	 * @param str1
	 * @param str2
	 */
	public static void stringReplace(StringBuffer str, String str1, String str2) {
		int found = str.indexOf(str1);
		final int str1Length = str1.length();
		final int str2Length = str2.length();
		while (found >= 0) {
			str.replace(found, found + str1Length, str2);
			found = str.indexOf(str1, found + str2Length);
		}
	}

	/**
	 * Adds leading zeros to the given value until the result has the specified
	 * length.
	 * 
	 * @param value
	 *            integer
	 * @param length
	 *            length of the return string
	 * @return result
	 */
	public static String addLeadingZeros(final int value, final int length) {

		StringBuilder builder = new StringBuilder();
		builder.append(Integer.toString(value));
		while (builder.length() < length) {
			builder.insert(0, '0');
		}
		return builder.toString();
	}

	public static boolean isOneOf(char c, char[] allowedChars) {
		for (char ch : allowedChars) {
			if (ch == c) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @author galea
	 * @param key
	 * @return
	 */
	public static String convertKeyToName(String key) {
		StringBuilder sb = new StringBuilder(key.length() + 4);
		boolean preLowercase = false;
		sb.append(Character.toUpperCase(key.charAt(0)));
		for (int i = 1; i < key.length(); i++) {
			if (Character.isUpperCase(key.charAt(i))) {
				if (preLowercase) {
					sb.append(' ');
				}
				sb.append(key.charAt(i));
				preLowercase = false;
			} else {
				preLowercase = true;
				if (key.charAt(i) == '_') {
					sb.append(' ');
				} else {
					sb.append(key.charAt(i));
				}
			}
		}
		return sb.toString();
	}
	
	/**
	 * Compares {@code firstValue} param to {@code secondValue} excluding delimiters " ", "_" and ignoring case
	 * considerations.
	 *
	 * @param firstValue - first value to compare
	 * @param secondValue - second value to compare
	 * @return true if parameters is equal and false if not
	 */

	public static boolean equalIgnoreCaseAndDelimiters(String firstValue, String secondValue) {
		return firstValue == secondValue || (firstValue != null && secondValue != null && firstValue
				.replaceAll(DELIMITERS_REGEXP, "").equalsIgnoreCase(secondValue.replaceAll(DELIMITERS_REGEXP, "")));
	}

	/**
	 * This method behaves like the java.util.String.substring but it works starting at the end of the string and reverses then.
	 * It will also maintain the order, unlike a simple reverse function.
	 * Thus, e.g.
	 * <li> invertedSubstring(ABCD123456, 0, 6) -> 654321 -> 123456
	 * <li> invertedSubstring(ABCD123456, 0, 8) -> 654321DC -> CD123456
	 *   
	 * 
	 * @param string
	 * @param start
	 * @param end
	 * @return
	 */
	public static String invertedSubstring(final String string, final int start, final int end, boolean doInvert) {
		if(!doInvert) {
			return string.substring(start, end);
		}		
		if (start > string.length() || end > string.length()) {
			return null;
		}
		return string.substring(string.length()-end, string.length()-start);
	}

	/**
	 * This method behaves like the java.util.String.substring but it works starting at the end of the string and reverses then.
	 * It will also maintain the order, unlike a simple reverse function.
	 * Thus, e.g.
	 * <li> invertedSubstring(ABCD123456, 0) -> 654321DCBA -> 123456
	 * <li> invertedSubstring(ABCD123456, 2) -> 654321DC -> CD123456
	 *   
	 * 
	 * @param string
	 * @param start
	 * @param doInvert - according to ticket #33030 it is configurable if it will be inverted or not
	 * @return
	 */
	public static String invertedSubstring(final String string, final int start, boolean doInvert) {
		if(!doInvert) {
			return string.substring(start);
		}
		if (start > string.length()) {
			return null;
		}

		String revertedString = new StringBuilder(string).reverse().toString();
		String cutRevertedSubstring = revertedString.substring(start);

		return cutRevertedSubstring != null ? new StringBuilder(cutRevertedSubstring).reverse().toString().trim()
				: null;
	}
	
	/**
	 * This method validates if all input characters are part of the allowed characters.
	 * @param allowedChars
	 * 			Specify the allowed characters as a string (e.g. 0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-_).
	 * @param input
	 * 			The input characters to be validated.
	 * @return <code>true</code> if all input characters are valid.
	 * 		   <code>false</code> otherwise.
	 */
	public static boolean inputValid(final String allowedChars, final String input) {

		assert allowedChars != null : ALLOWED_CHARS_MUST_NOT_BE_NULL;
		assert input != null : INPUT_MUST_NOT_BE_NULL;

		for (int i = 0; i < input.length(); i++) {
			if (allowedChars.indexOf(input.charAt(i)) == -1) {
				return false;
			}
		}

		return true;

	}
	
	/**
	 * cleans a String with comma separated values:
	 * * trims the string as well as each single list item
	 * * remove duplicates
	 * * remove empty elements
	 * * sort it alphabetically
	 * 
	 * @param strList
	 * @return cleaned String as comma separated value (no leading/trailing blanks, no duplicates, no empty elements, sorted
	 */
	public static String cleanupCommaSeparatedString(String strList){
		// Will split on commas, trim each result, remove empty strings, remove duplicates, and return an array of the strings in (natural) sort order. source: https://blog.oio.de/2012/08/23/split-comma-separated-strings-in-java/
		String[] result = Arrays.stream(strList.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct().sorted().toArray(String[]::new);
		return String.join(",", result);
	}

	/**
	 * Returns a string value after applying all regex replacements.
	 * 
	 * @param string - incoming string value
	 * @param regexs - {@link List} of regex expressions to search for
	 * @param replacement - replacement
	 * @return {@link String}
	 */
	public static String replaceMultipleRegexs(String string, final List<String> regexs, String replacement) {
		assert string != null : STRING_MUST_NOT_BE_NULL;
		assert regexs != null : REGEXS_MUST_NOT_BE_NULL;
		assert replacement != null : REPLACEMENT_MUST_NOT_BE_NULL;
		
		for (String regex : regexs) {
			string = string.replaceAll(regex, replacement);
		}
		return string;
	}
	/**
	 * Verify if the input is a HEX String.
	 * 
	 * @param input
	 * 			Input to be verified.
	 * 
	 * @return <code>true</code> if the input is a HEX String. <br>
	 *         <code>false</code> otherwise.
	 */
	public static boolean isHexString(final String input) {
		if (input == null || input.isEmpty()) {
			return false;
		}

		if (input.length() % 2 != 0) {
			return false;
		}

		char character;
		for (int i = 0; i < input.length(); i++) {
			character = input.charAt(i);
			if (isOneOf(character, HEX_CHARACTERS.toCharArray()) == false) {
				return false;
			}
		}

		return true;
	}

	public static <T> void append(StringBuilder builder, T obj) {
		builder.append(',');
		if (obj != null) {
			builder.append(obj.toString());
		}
	}

	public static void appendWithQuotes(StringBuilder builder, String text) {
		builder.append(',');
		if (text != null) {
			builder.append("\"");
			builder.append(text.replace("\"", "\"\""));
			builder.append("\"");
		}
	}
}
