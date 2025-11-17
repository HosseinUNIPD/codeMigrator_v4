package com.kobil.utils;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.kobil.utils.string.StringUtils;

/**
 * Class contains helper functions to check parameters for being null/empty etc.
 *  
 * @author Simon Kulessa
 * @author Christian Valentin, FlexSecure GmbH (Kobil Group)
 * @author Roman Trenda
 *
 */
public class ValidationUtils {
	
	private static final String HOSTNAME_OR_FQDN_PATTERN = "^([a-zA-Z0-9]+(-[a-zA-Z0-9]+)*\\.)*([a-zA-Z0-9]+(-[a-zA-Z0-9]+)*)$";

	private static final String IPv4_ADDRESS_PATTERN = "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\."
			+ "([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\." + "([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\."
			+ "([01]?\\d\\d?|2[0-4]\\d|25[0-5])$";

	private ValidationUtils() {
		// dont use this constructor
	}

	/**
	 * Checks a string for being null or (trimmed) empty. 
	 *  
	 * @param parameter to check
	 * @return <code>true</code>, if the parameter is null or empty when trimmed,
	 *         <code>false</code> otherwise.
	 */
	public static final boolean checkNullOrEmpty(final String parameter) {
		return parameter == null || parameter.trim().isEmpty();
	}

	/**
	 * Checks a string (not trimmed) for being null or empty. 
	 *  
	 * @param parameter to check
	 * @return <code>true</code>, if the parameter is null or empty (no trimming),
	 *         <code>false</code> otherwise.
	 */
	public static final boolean checkNullOrEmpty_NoTrim(final String parameter) {
		return parameter == null || parameter.isEmpty();
	}
	
	/**
	 * Case sensitive checking of equality of Strings with null/empty check.
	 * 
	 * @return <code>true</code>, if both strings are not {@link ValidationUtils#checkNullOrEmpty(String)} AND (trimmed) equal,
	 * 			<code>false</code> otherwise.
	 */
	public static final boolean isEqual(final String amI, final String you) {
		return !checkNullOrEmpty(amI) && !checkNullOrEmpty(you) && amI.trim().equals(you.trim());
	}

	/**
	 * Checks that given file is not null, exists and is a file (i.e. not a
	 * directory).
	 * 
	 * @param file
	 * @return <code>true</code>, if <code>file</code> is not null, exists and
	 *         is a file.
	 */
	public static final boolean checkFileExists(final File file) {
		return file != null && file.exists() && file.isFile();
	}
	
	/**
	 * Checks that given file is not null, exists and is a directory (i.e. not a
	 * file).
	 * 
	 * @param directory
	 * @return <code>true</code>, if <code>directory</code> is not null, exists
	 *         and is a directory.
	 */
	public static final boolean checkDirectoryExists(final File directory) {
		return (directory != null && directory.exists() && directory.isDirectory());
	}

	/**
	 * @param parameter
	 * @return <code>true</code>, if parameter matches regular expression "<code>^[0-9]+$</code>",
	 *         <code>false</code>, if parameter is <code>null</code> or does not match regular expression.
	 */
	public static final boolean checkNumbersOnly(final String parameter) {
		if (parameter == null) {
			return false;
		}
		return parameter.matches("^[0-9]+$");
	}

	/**
	 * 
	 * @param obj
	 * @param message
	 * @throws IllegalArgumentException
	 */
	public static final void validateNotNull(final Object obj, final String message) {
		if (obj == null) {
			throw new IllegalArgumentException(message);
		}
	}

	/**Checks, whether a string is null or empty. The string will not be trimmed before checking.
	 * @param parameter the string to be checked
	 * @param message if the string is null or empty an IllegalArgumentException will be thrown with this message.
	 * @throws IllegalArgumentException
	 */
	public static void validateNonEmptyString_NoTrim(String parameter, String message) {
		if (checkNullOrEmpty_NoTrim(parameter)) {
			throw new IllegalArgumentException(message);
		}
	}

	/**
	 * 
	 * @param parameter
	 * @param message
	 * @throws IllegalArgumentException
	 */
	public static void validateNonEmptyString(String parameter, String message) {
		if (checkNullOrEmpty(parameter)) {
			throw new IllegalArgumentException(message);
		}
	}

	public static boolean containsIsoControllCharacters(String parameter) {

		for (char c : parameter.toCharArray()) {
			if (Character.isISOControl(c)) {
				return true;
			}
		}

		return false;
	}

	/**
	 * 
	 * @param number
	 * @param min
	 * @param max
	 * @param message
	 * @throws IllegalArgumentException
	 */
	public static void validateRange(int number, int min, int max, String message) {
		if (number < min || number > max) {
			throw new IllegalArgumentException(message);
		}
	}

	/**
	 * 
	 * @param charArray
	 * @param message
	 * @throws IllegalArgumentException
	 */
	public static void validateNonEmptyArray(char[] charArray, String message) {
		validateNotNull(charArray, message);

		if (charArray.length == 0) {
			throw new IllegalArgumentException(message);
		}
	}

	/**
	 * validates that the given empty is neither {@code null} or empty.
	 * Throws {@codeIllegalArgumentException}, if validation fails.
	 *   
	 * @param byte array to validate
	 * @param message to put to exception
	 */
	public static void validateNonEmptyArray(byte[] byteArray, String message) {
		validateNotNull(byteArray, message);

		if (byteArray.length == 0) {
			throw new IllegalArgumentException(message);
		}
	}

	/**
	 * validates that the given string is not {@code null} and contains an integer.
	 * Throws {@codeIllegalArgumentException}, if validation fails.
	 *   
	 * @param byte array to validate
	 * @param message to put to exception
	 */
	public static void validateNumbersOnly(String parameter, String message) {
		validateNotNull(parameter, message);

		if (!checkNumbersOnly(parameter)) {
			throw new IllegalArgumentException(message);
		}
	}

	/**Validate that the given String matches the given regex pattern.
	 * @param s
	 * @param regexPattern
	 * @return true, if all characters are allowed, else false.
	 */
	public static boolean containsOnlyAllowedCharacters(String s, String regexPattern) {
		validateNonEmptyString_NoTrim(s, "Input string must not be null or empty.");
		validateNonEmptyString(regexPattern, "regexPattern of allowed characters must not be null or empty.");
		
		return s.matches(regexPattern);
	}

	/**Check whether the delivered string is either a valid IPv4 address or a valid hostname or a valid FullQualifiedDomainName.
	 * <br>Note: "1.2.3.256" will give a return value 'false', even if it is a valid FullQualifiedDomainName! We assume when parameter contains 4 blocks of integers (separated by dots), that an IPv4 address is meant.
	 * @param parameter the string to be validated
	 * @param patternIPv4 if null, the default pattern IPv4_ADDRESS_PATTERN (^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$) is used.
	 * @param patternHostnameOrFqdn if null, the default pattern HOSTNAME_OR_FQDN_PATTERN (^([a-zA-Z0-9]+(-[a-zA-Z0-9]+)*\\.)*([a-zA-Z0-9]+(-[a-zA-Z0-9]+)*)$) is used.
	 * @return true if the delivered string is either a valid IPv4 address or a valid hostname or a valid FullQualifiedDomainName
	 */
	public static boolean isValidHostnameOrFqdnOrIPv4(final String parameter, String patternIPv4, String patternHostnameOrFqdn) {
		boolean addressIsIPv4 = isValidIPv4Address(parameter, patternIPv4);
		if (addressIsIPv4) {
			return true;
		}

		if (isValidHostnameOrFqdn(parameter, patternHostnameOrFqdn) == false) {
			return false;
		}

		// parameter is a valid hostname.
		// Check, whether an IPv4 was intended, and validate if so.
		// We assume: when parameter contains 4 blocks of integers (separated by dots), that an IPv4 address is meant.
		String[] blocks = parameter.split("\\.");
		if (blocks.length != 4) {
			return true;
		}
		for (int i = 0; i < blocks.length; i++) {
			String block = blocks[i];
			if (StringUtils.containsOnlyDigits(block) == false) {
				return true;
			}
		}
		return false;
	}

	/**Check whether the delivered string is a valid IPv4 address.
	 * @param ipAddress the string to be validated
	 * @param regexPattern if null, the default pattern IPv4_ADDRESS_PATTERN (^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$) is used.
	 * @return true if ipAddress matches the regex
	 */
	public static boolean isValidIPv4Address(final String ipAddress, final String regexPattern) {
		validateNonEmptyString(ipAddress, "ipAddress must not be null or empty.");

		Pattern pattern = Pattern.compile(regexPattern == null ? IPv4_ADDRESS_PATTERN : regexPattern);
		Matcher matcher = pattern.matcher(ipAddress);
		return matcher.matches();
	}

	/**Check whether the delivered string is a valid hostname or a valid FullQualifiedDomainName.
	 * @param name the string to be validated
	 * @param regexPattern if null, the default pattern HOSTNAME_OR_FQDN_PATTERN (^([a-zA-Z0-9]+(-[a-zA-Z0-9]+)*\\.)*([a-zA-Z0-9]+(-[a-zA-Z0-9]+)*)$) is used.
	 * @return true if name matches the regex
	 */
	public static boolean isValidHostnameOrFqdn(final String name, final String regexPattern) {
		validateNonEmptyString(name, "hostname/FQDN must not be null or empty.");

		Pattern pattern = Pattern.compile(regexPattern == null ? HOSTNAME_OR_FQDN_PATTERN : regexPattern);
		Matcher matcher = pattern.matcher(name);
		return matcher.matches();
	}
}
