package com.kobil.ssms.kernel.logic.logic.validators;

import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * This validator check for proper IP addresses. Valid IP address format is
 * "0-255.0-255.0-255.0-255". It is possible to validate only one IP address or
 * a comma separated list with IP addresses.
 * 
 * ATTENTION: If the input is null or empty the validation is also successful.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
public class AllowedIpAddressValidator implements ConstraintValidator<AllowedIpAddress, String> {

	private static final String IPADDRESS_PATTERN = "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\."
			+ "([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\." + "([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\."
			+ "([01]?\\d\\d?|2[0-4]\\d|25[0-5])$";

	@Override
	public void initialize(AllowedIpAddress allowedIpAddress) {
	}

	@Override
	public boolean isValid(String allowedIpAddress, ConstraintValidatorContext ctx) {

		if (allowedIpAddress != null) {
			if (allowedIpAddress.isEmpty()) {
				return true;
			}

			if (containsInvalidCharacter(allowedIpAddress)) {
				return false;
			}

			StringTokenizer st = new StringTokenizer(allowedIpAddress, ",");
			while (st.hasMoreTokens()) {
				if (!validateIpAddress(st.nextToken().trim())) {
					return false;
				}
			}
		}

		return true;
	}

	public static boolean containsInvalidCharacter(final String input) {

		assert (input != null) : "Error, input is null.";

		String allowedChars = "0123456789., ";
		char[] characters = input.toCharArray();

		for (char character : characters) {
			if (allowedChars.indexOf(character) == -1) {
				return true;
			}
		}

		return false;
	}

	public static boolean validateIpAddress(final String ipAddress) {

		assert (ipAddress != null && !ipAddress.isEmpty()) : "Error, ipAddress is null or empty.";

		Pattern pattern = Pattern.compile(IPADDRESS_PATTERN);
		Matcher matcher = pattern.matcher(ipAddress);
		return matcher.matches();
	}
}
