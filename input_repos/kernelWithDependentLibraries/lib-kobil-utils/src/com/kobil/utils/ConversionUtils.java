package com.kobil.utils;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * This class contains methods to calculate the {@link String} representation of SSMS properties.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public class ConversionUtils {

	public static final String DATE_FORMAT_WITHOUT_TIME = "yyyy-MM-dd";
	public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

	/**
	 * Calculates the {@link String} representation of a binary value, according to the given type.
	 * 
	 * @param ksType
	 * 			Supported types:
	 * 			<li> 0: binary </li>
	 * 			<li> 1: integer </li>
	 * 			<li> 2: boolean </li>
	 * 			<li> 3: String </li>
	 * 			<li> 4: Date </li>
	 * @param binaryValue
	 * 			The binary value.
	 * 
	 * @return The {@link String} representation of a binary value, according to the given type.
	 * 
	 * @throws ParseException if a binaryValue of ksType 4 (date) doesn't match to the expected date format.
	 */
	public static final String calculateStringValue(short ksType, byte[] binaryValue) throws ParseException {

		ValidationUtils.validateNotNull(binaryValue, "binaryValue must not be null");

		switch (ksType) {
		case 0:
			// binary value
			return null;
		case 1:
			// integer value
			return convertBinaryToIntegerString(binaryValue);
		case 2:
			// boolean value
			return convertBinaryToBooleanString(binaryValue);
		case 3:
			// string value
			return new String(binaryValue, StandardCharsets.UTF_8);
		case 4:
			// date value
			 return convertBinaryToDateString(binaryValue);
		default:
			throw new IllegalArgumentException("ksType: " + ksType + " is not supported");
		}
	}

	private static final String convertBinaryToIntegerString(final byte[] binaryValue) {
		int i = ((binaryValue[0] & 0xFF) << 24) | ((binaryValue[1] & 0xFF) << 16) | ((binaryValue[2] & 0xFF) << 8)
				| ((binaryValue[3] & 0xFF));
		return Integer.toString(i);
	}

	private static final String convertBinaryToBooleanString(final byte[] binaryValue) {
		boolean b = (binaryValue[0] & 0xFF) != 0x00;
		return Boolean.toString(b);
	}

	private static final String convertBinaryToDateString(final byte[] binaryValue) throws ParseException {
		String dateString = new String(binaryValue, StandardCharsets.UTF_8);
		validatePatternMatches(dateString);
		return dateString;
	}

	/**
	 * Validates if the the given dateString match any of the both allowed formats. <br>
	 * The only allowed formats are "yyyy-MM-dd HH:mm:ss" and "yyyy-MM-dd".
	 * 
	 * @param dateString
	 * 			The date to be validated. 
	 * 
	 * @throws ParseException if dateString does not match any of the both allowed formats.
	 */
	private static void validatePatternMatches(final String dateString) throws ParseException {
		String format = DATE_FORMAT;
		if (dateString.length() == 10) {
			format = DATE_FORMAT_WITHOUT_TIME;
		}
		SimpleDateFormat dateFormat = new SimpleDateFormat(format);
		dateFormat.setLenient(false);
		dateFormat.parse(dateString);
	}
}
