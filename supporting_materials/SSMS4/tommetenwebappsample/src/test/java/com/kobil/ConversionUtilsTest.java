package com.kobil;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.kobil.utils.ConversionUtils;

/**
 * This class contains test cases for {@link ConversionUtils}. 
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
class ConversionUtilsTest {

	@Test
    void calculateStringValue_ksTypeOutOfRange() throws ParseException {
		byte[] binaryValue = { 1 };

		try {
			ConversionUtils.calculateStringValue((short) -1, binaryValue);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("ksType: -1 is not supported", e.getMessage(), "wrong message");
		}

		try {
			ConversionUtils.calculateStringValue((short) 5, binaryValue);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("ksType: 5 is not supported", e.getMessage(), "wrong message");
		}
	}

	@Test
    void calculateStringValue_ksTypeUnknown() throws ParseException {
		short ksType = 99;
		byte[] binaryValue = { 1 };

		try {
			ConversionUtils.calculateStringValue(ksType, binaryValue);
			Assertions.fail("Exception expected");
		} catch (IllegalArgumentException e) {
			Assertions.assertEquals("ksType: 99 is not supported", e.getMessage(), "wrong message");
		}
	}

	@Test
    void calculateStringValue_fromBinaryValue() throws ParseException {
		short ksType = 0;
		byte[] binaryValue = { 1 };

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNull(result);
	}

	@Test
    void calculateStringValue_fromIntegerAsBinaryValue() throws ParseException {
		short ksType = 1;
		byte[] binaryValue = { 0x10, 0x20, 0x30, 0x40 };
		String expectedResult = "270544960";

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(expectedResult, result);

		// --------------------------------------------
		// Cases: Negative values and values in the surrounding of the border negative/positive
		binaryValue = new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
		expectedResult = "-1";
		result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(expectedResult, result);

		binaryValue = new byte[] { (byte) 0x80, (byte) 0x00, (byte) 0x00, (byte) 0x00 };
		expectedResult = "-2147483648";
		result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(expectedResult, result);

		binaryValue = new byte[] { (byte) 0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
		expectedResult = "2147483647";
		result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(expectedResult, result);
	}

	@Test
    void calculateStringValue_fromBooleanAsBinaryValue() throws ParseException {
		short ksType = 2;

		byte[] binaryValueFalse = { 0x00, 0x00, 0x00, 0x00 };
		String result = ConversionUtils.calculateStringValue(ksType, binaryValueFalse);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(Boolean.FALSE.toString(), result);

		byte[] binaryValueTrue = { 0x01, 0x00, 0x00, 0x00 };
		result = ConversionUtils.calculateStringValue(ksType, binaryValueTrue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(Boolean.TRUE.toString(), result);

		byte[] binaryValueAlsoTrue = { 0x02, 0x00, 0x00, 0x00 };
		result = ConversionUtils.calculateStringValue(ksType, binaryValueAlsoTrue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(Boolean.TRUE.toString(), result);
	}

	@Test
    void calculateStringValue_fromStringAsBinaryValue() throws ParseException {
		short ksType = 3;
		byte[] binaryValue = { 0x31, 0x32, 0x33, 0x34, 0x35, 0x36 }; // 123456
		String expectedResult = "123456";

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(expectedResult, result);
	}

	@Test
    void calculateStringValue_fromDateTimeAsBinaryValue_success() throws ParseException {
		short ksType = 4;
		String date = "2001-07-04 12:08:57";
		byte[] binaryValue = date.getBytes(StandardCharsets.UTF_8);

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(date, result);
	}

	@Test
    void calculateStringValue_fromDateAsBinaryValue_success() throws ParseException {
		short ksType = 4;
		String date = "2001-07-04";
		byte[] binaryValue = date.getBytes(StandardCharsets.UTF_8);

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(date, result);
	}

	@Test
    void calculateStringValue_fromDateTimeAsBinaryValue_invalidDate() {
		short ksType = 4;
		String invalidDate = "2001-07-99 12:08:57";
		byte[] invalidDateBinaryValue = invalidDate.getBytes(StandardCharsets.UTF_8);

		try {
			ConversionUtils.calculateStringValue(ksType, invalidDateBinaryValue);
			Assertions.fail("Exception expected");
		} catch (ParseException e) {
			Assertions.assertEquals("Unparseable date: \"2001-07-99 12:08:57\"", e.getMessage(), "wrong message");
		}
	}

	@Test
    void calculateStringValue_fromDateTimeAsBinaryValue_invalidDateFormat() {
		short ksType = 4;
		String invalidDateFormat = "2001 07 04 12:08:57";
		byte[] invalidDateFormatBinaryValue = invalidDateFormat.getBytes(StandardCharsets.UTF_8);

		try {
			ConversionUtils.calculateStringValue(ksType, invalidDateFormatBinaryValue);
			Assertions.fail("Exception expected");
		} catch (ParseException e) {
			Assertions.assertEquals("Unparseable date: \"2001 07 04 12:08:57\"", e.getMessage(), "wrong message");
		}

		invalidDateFormat = "2001-07-04 12:08";
		invalidDateFormatBinaryValue = invalidDateFormat.getBytes(StandardCharsets.UTF_8);

		try {
			ConversionUtils.calculateStringValue(ksType, invalidDateFormatBinaryValue);
			Assertions.fail("Exception expected");
		} catch (ParseException e) {
			Assertions.assertEquals("Unparseable date: \"2001-07-04 12:08\"", e.getMessage(), "wrong message");
		}
	}
}
