package com.kobil.utils.string;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilities for {@link String} usage.
 *  
 * @author Simon Kulessa / Joachim Frank
 *
 */
public class StringUtils {

	/**
	 * String encoding UTF-8, see {@link String#getBytes(String)} 
	 */
	public static final String ENCODING_UTF8 = "UTF-8";

	/**
	 * String encoding ISO-8859-1, see {@link String#getBytes(String)} 
	 */
	public static final String ENCODING_ISO_8859_1 = "ISO-8859-1";

	/**
	 * This is a part of the encryption key, used by {@link}DatabaseEncryption.java.
	 * This key is distributed and hidden in some non related classes for security reasons. 
	 */
	public static final String CODE_KEY_PART4 = "5724B65795724B65";

	private static int REQUIRED_MINIMUM_OF_MAX_LENGTH = 10;
	
	static final String CUTCOMMENT = "[CUT]";

	/**
	 * Convert a path to a class file to a class name. ripped from
	 * Weld/URLScanner
	 * 
	 * @param filename
	 *            the file name
	 * @return classname
	 */
	public static final String filenameToClassname(final String filename) {
		assert filename != null;
		
		return filename.substring(0, filename.lastIndexOf(".class")).replace('/', '.').replace('\\', '.');
	}

	/**
	 * Used to transform bytes into a hexadecimal string representation -
	 * basically a convenience method which facilitates debugging and
	 * verification.
	 */
	private static final String HEX = "0123456789abcdef";

	/** Encodes a byte array into a hexadecimal string representation.
	 * @param b
	 * @param len Only <code>len</code> bytes are encoded. If negative, then all bytes of this array starting at offset are encoded.
	 * @param offset Start encoding at this offset.
	 * @return
	 */
	static public String toHex(byte[] b, int len, int offset) {
		if (b == null) {
			return null;
		}

		int length = b.length;

		if (offset < 0 || offset >= length) {
			throw new IndexOutOfBoundsException("Invalid offset: " + offset);
		}

		if (len < 0) {
			len = length - offset;
		}

		StringBuilder builder = new StringBuilder(len * 2);

		for (int i = offset; i < len + offset; i++) {
			if (i >= length) {
				throw new IndexOutOfBoundsException("Index " + i + " is greater than length " + length);
			}
			builder.append(HEX.charAt((b[i] >> 4) & 15));
			builder.append(HEX.charAt(b[i] & 15));
		}
		return builder.toString();
	}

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
		if (b == null) {
			return null;
		}
		if (len < 0 || len > b.length) {
			throw new IndexOutOfBoundsException("Invalid length parameter: " + len);
		}

		StringBuilder builder = new StringBuilder(len * 2);

		for (int i = 0; i < len; i++) {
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
		if (b == null) {
			return null;
		}
		return toHex(b, b.length);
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
			throw new RuntimeException("string has not an even length: " + str);
		}
		byte[] ret = new byte[str.length() / 2];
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
	
	/**
	 * Check if a string is null or empty.
	 * @param s
	 * @return true, if s is null or has a length less than 1, false else.
	 */
	public static boolean isStringEmpty(String s) {
		if(s == null || s.length() < 1) {
			return true;
		}
		return false;
	}
	
	public static boolean isNonEmptyAsciiString(String s) {
		if (isStringEmpty(s)) {
			return false;
		}
		return s.matches("^\\p{ASCII}*$");
	}

	public static final boolean containsOnlyDigits(String s) {
		if (s != null && s.length() > 0) {
			for (int i = 0; i < s.length(); i++) {
				if (!Character.isDigit(s.charAt(i))) {
					return false;
				}
			}
			return true;
		}
		return false;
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
	 * If string contains more characters than are allowed by maximumReturnedLength, the string will be truncated
	 * and the string "[CUT]" will be added at the end of the truncated string. <br>
	 * 
	 * Otherwise the original string will be returned. <br>
	 * 
	 * <br>
	 * ATTENTION:
	 * If the input is null or empty the original string will be returned. <br>
	 * If the maximumReturnedLength is less than one an empty string is returned. <br>
	 * If the maximumReturnedLength is less than REQUIRED_MINIMUM_OF_MAX_LENGTH (10) the string will be truncated without adding the string "[CUT]". <br>
	 * 
	 * @param input
	 * 			Original string.
	 * @param maximumReturnedLength 
	 * 			Returned string will have this length at most.
	 * @return If string contains more characters than are allowed by maximumReturnedLength, the string will be truncated
	 * 		   and the string "[CUT]" will be added at the end of the truncated string. <br>
	 *  	   Otherwise the original string will be returned. <br>
	 */
	public static String cutStringBasedOnChars(final String input, final int maximumReturnedLength) {
		// nothing to do if we got no content
		if (input == null || input.isEmpty()) {
			return input;
		}

		if (maximumReturnedLength < 1) {
			return "";
		}

		if (maximumReturnedLength < REQUIRED_MINIMUM_OF_MAX_LENGTH) {
			return input.substring(0, maximumReturnedLength);
		}

		if (input.length() <= maximumReturnedLength) {
			return input;
		}

		return input.substring(0, maximumReturnedLength - CUTCOMMENT.length()) + CUTCOMMENT;
	}

	/**Replace the characters of the first half of a string with stars.
	 * <br>If the input string has an odd length, there will be halfLenght+1 stars.
	 * @param str
	 * @return
	 */
	public static String writeHalfStars(String str) {
		if (str == null || str.length() < 2) {
			return str;
		}
		int length = str.length();
		int halfSize = length / 2;
		StringBuilder sb = new StringBuilder(length);
		for (int i = 0; i < halfSize; i++) {
			sb.append("*");
		}
		sb.append(str.substring(halfSize));
		return sb.toString();
	}
}
