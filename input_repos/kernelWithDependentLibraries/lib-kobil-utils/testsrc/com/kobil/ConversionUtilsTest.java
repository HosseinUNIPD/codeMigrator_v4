package com.kobil;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;

import org.junit.Test;

import com.kobil.utils.ConversionUtils;

/**
 * This class contains test cases for {@link ConversionUtils}. 
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class ConversionUtilsTest {

	@Test
	public void calculateStringValue_ksTypeOutOfRange() throws ParseException {

		byte[] binaryValue = { 1 };

		try {
			ConversionUtils.calculateStringValue((short) -1, binaryValue);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "ksType: -1 is not supported", e.getMessage());
		}

		try {
			ConversionUtils.calculateStringValue((short) 5, binaryValue);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "ksType: 5 is not supported", e.getMessage());
		}
	}

	@Test
	public void calculateStringValue_ksTypeUnknown() throws ParseException {

		short ksType = 99;
		byte[] binaryValue = { 1 };

		try {
			ConversionUtils.calculateStringValue(ksType, binaryValue);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "ksType: 99 is not supported", e.getMessage());
		}
	}

	@Test
	public void calculateStringValue_fromBinaryValue() throws ParseException {

		short ksType = 0;
		byte[] binaryValue = { 1 };

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNull(result);
	}

	@Test
	public void calculateStringValue_fromIntegerAsBinaryValue() throws ParseException {

		short ksType = 1;
		byte[] binaryValue = { 0x10, 0x20, 0x30, 0x40 };
		String expectedResult = "270544960";

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(expectedResult, result);

		// --------------------------------------------
		// Cases: Negative values and values in the surrounding of the border negative/positive
		binaryValue = new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
		expectedResult = "-1";
		result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(expectedResult, result);

		binaryValue = new byte[] { (byte) 0x80, (byte) 0x00, (byte) 0x00, (byte) 0x00 };
		expectedResult = "-2147483648";
		result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(expectedResult, result);

		binaryValue = new byte[] { (byte) 0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
		expectedResult = "2147483647";
		result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(expectedResult, result);
	}

	@Test
	public void calculateStringValue_fromBooleanAsBinaryValue() throws ParseException {

		short ksType = 2;

		byte[] binaryValueFalse = { 0x00, 0x00, 0x00, 0x00 };
		String result = ConversionUtils.calculateStringValue(ksType, binaryValueFalse);
		assertNotNull(result);
		assertEquals(Boolean.FALSE.toString(), result);

		byte[] binaryValueTrue = { 0x01, 0x00, 0x00, 0x00 };
		result = ConversionUtils.calculateStringValue(ksType, binaryValueTrue);
		assertNotNull(result);
		assertEquals(Boolean.TRUE.toString(), result);

		byte[] binaryValueAlsoTrue = { 0x02, 0x00, 0x00, 0x00 };
		result = ConversionUtils.calculateStringValue(ksType, binaryValueAlsoTrue);
		assertNotNull(result);
		assertEquals(Boolean.TRUE.toString(), result);
	}

	@Test
	public void calculateStringValue_fromStringAsBinaryValue() throws ParseException {

		short ksType = 3;
		byte[] binaryValue = { 0x31, 0x32, 0x33, 0x34, 0x35, 0x36 }; // 123456
		String expectedResult = "123456";

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(expectedResult, result);
	}

	@Test
	public void calculateStringValue_fromDateTimeAsBinaryValue_success() throws ParseException {

		short ksType = 4;
		String date = "2001-07-04 12:08:57";
		byte[] binaryValue = date.getBytes(StandardCharsets.UTF_8);

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(date, result);
	}

	@Test
	public void calculateStringValue_fromDateAsBinaryValue_success() throws ParseException {

		short ksType = 4;
		String date = "2001-07-04";
		byte[] binaryValue = date.getBytes(StandardCharsets.UTF_8);

		String result = ConversionUtils.calculateStringValue(ksType, binaryValue);
		assertNotNull(result);
		assertEquals(date, result);
	}

	@Test
	public void calculateStringValue_fromDateTimeAsBinaryValue_invalidDate() throws ParseException {

		short ksType = 4;
		String invalidDate = "2001-07-99 12:08:57";
		byte[] invalidDateBinaryValue = invalidDate.getBytes(StandardCharsets.UTF_8);

		try {
			ConversionUtils.calculateStringValue(ksType, invalidDateBinaryValue);
			fail("Exception expected");
		} catch (ParseException e) {
			assertEquals("wrong message", "Unparseable date: \"2001-07-99 12:08:57\"", e.getMessage());
		}
	}

	@Test
	public void calculateStringValue_fromDateTimeAsBinaryValue_invalidDateFormat() throws ParseException {

		short ksType = 4;
		String invalidDateFormat = "2001 07 04 12:08:57";
		byte[] invalidDateFormatBinaryValue = invalidDateFormat.getBytes(StandardCharsets.UTF_8);

		try {
			ConversionUtils.calculateStringValue(ksType, invalidDateFormatBinaryValue);
			fail("Exception expected");
		} catch (ParseException e) {
			assertEquals("wrong message", "Unparseable date: \"2001 07 04 12:08:57\"", e.getMessage());
		}

		invalidDateFormat = "2001-07-04 12:08";
		invalidDateFormatBinaryValue = invalidDateFormat.getBytes(StandardCharsets.UTF_8);

		try {
			ConversionUtils.calculateStringValue(ksType, invalidDateFormatBinaryValue);
			fail("Exception expected");
		} catch (ParseException e) {
			assertEquals("wrong message", "Unparseable date: \"2001-07-04 12:08\"", e.getMessage());
		}
	}
}
