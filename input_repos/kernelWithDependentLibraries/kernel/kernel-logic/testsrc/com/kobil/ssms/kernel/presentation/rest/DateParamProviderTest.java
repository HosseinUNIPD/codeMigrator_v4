package com.kobil.ssms.kernel.presentation.rest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import javax.ws.rs.ext.ParamConverter;

import org.junit.Test;

/**
 * 
 * @author Joachim Frank
 *
 */
public class DateParamProviderTest {

	private DateParamProvider dateParamProvider = new DateParamProvider();

	/**when the passed class is not a Date, then null shall be returned.
	 * 
	 */
	@Test
	public void getConverter_NotDate() {

		assertNull("null should be returned", dateParamProvider.getConverter(String.class, null, null));

	}

	@SuppressWarnings("unchecked")
	@Test
	public <T> void getConverter_CallMethodWithNull_fromString() {

		ParamConverter<T> paramConverter = (ParamConverter<T>) dateParamProvider.getConverter(Date.class, null, null);

		try {
			paramConverter.fromString(null);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong messaeg", "Parsing a null value.", e.getMessage());
		}
	}

	@SuppressWarnings("unchecked")
	@Test
	public <T> void getConverter_CallMethodWithNull_toString() {

		ParamConverter<T> paramConverter = (ParamConverter<T>) dateParamProvider.getConverter(Date.class, null, null);

		try {
			paramConverter.toString(null);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "Printing a null value.", e.getMessage());
		}
	}

	@SuppressWarnings("unchecked")
	@Test
	public <T> void getConverter_CallMethod_fromString() throws Exception {

		ParamConverter<T> paramConverter = (ParamConverter<T>) dateParamProvider.getConverter(Date.class, null, null);

		String strDate = "2018-05-11T14:32:04.491+02:00";
		Date date = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX").parse(strDate); // Notice the X on the end. It will handle timezones in ISO 8601 standard, and ISO 8601 is exactly what produces this statement in Javascript new Date().toJSON()

		Date converted = (Date) paramConverter.fromString(strDate);
		assertEquals("wrong date", date, converted);
	}

	@SuppressWarnings("unchecked")
	@Test
	public <T> void getConverter_CallMethod_toString() throws Exception {

		ParamConverter<T> paramConverter = (ParamConverter<T>) dateParamProvider.getConverter(Date.class, null, null);
		String strDate = "2018-05-11T14:32:04.491+02:00";
		Date date = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.GERMANY).parse(strDate); // Notice the X on the end. It will handle timezones in ISO 8601 standard, and ISO 8601 is exactly what produces this statement in Javascript new Date().toJSON()

		String converted = paramConverter.toString((T) date);
		assertEquals("wrong stringdate", strDate.substring(0, strDate.length()-5), converted.substring(0, strDate.length()-5));
	}
}
