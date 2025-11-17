package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * This class contains test cases for {@link DateUtils}.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class DateUtilsTest {

	private static final int ONE_HOUR = 60 * 60;
	private static final int ONE_DAY = 24 * ONE_HOUR;
	private static final int ONE_MONTH = 31 * ONE_DAY;
	private static final int ONE_YEAR = 12 * ONE_MONTH;

	@Test
	public void formatPeriod_success() {
		assertEquals("1 second", DateUtils.formatPeriod(1));
		assertEquals("30 seconds", DateUtils.formatPeriod(30));
		assertEquals("1 minute", DateUtils.formatPeriod(60));
		assertEquals("1 minute 1 second", DateUtils.formatPeriod(60 + 1));
		assertEquals("1 minute 30 seconds", DateUtils.formatPeriod(60 + 30));
		assertEquals("30 minutes", DateUtils.formatPeriod(30 * 60));
		assertEquals("30 minutes 1 second", DateUtils.formatPeriod((30 * 60) + 1));
		assertEquals("30 minutes 30 seconds", DateUtils.formatPeriod((30 * 60) + 30));
		assertEquals("1 hour", DateUtils.formatPeriod(ONE_HOUR));
		assertEquals("1 hour 1 minute 1 second", DateUtils.formatPeriod(ONE_HOUR + 60 + 1));
		assertEquals("1 hour 30 minutes 30 seconds", DateUtils.formatPeriod(ONE_HOUR + (30 * 60) + 30));
		assertEquals("12 hours", DateUtils.formatPeriod(12 * ONE_HOUR));
		assertEquals("12 hours 1 minute 1 second", DateUtils.formatPeriod((12 * ONE_HOUR) + 60 + 1));
		assertEquals("12 hours 30 minutes 30 seconds", DateUtils.formatPeriod((12 * ONE_HOUR) + (30 * 60) + 30));
		assertEquals("1 day", DateUtils.formatPeriod(ONE_DAY));
		assertEquals("1 day 1 hour 1 minute 1 second", DateUtils.formatPeriod(ONE_DAY + ONE_HOUR + 60 + 1));
		assertEquals("1 day 12 hours 30 minutes 30 seconds",
				DateUtils.formatPeriod(ONE_DAY + (12 * ONE_HOUR) + (30 * 60) + 30));
		assertEquals("15 days", DateUtils.formatPeriod(15 * ONE_DAY));
		assertEquals("15 days 1 hour 1 minute 1 second", DateUtils.formatPeriod((15 * ONE_DAY) + ONE_HOUR + 60 + 1));
		assertEquals("15 days 12 hours 30 minutes 30 seconds",
				DateUtils.formatPeriod((15 * ONE_DAY) + (12 * ONE_HOUR) + (30 * 60) + 30));
		assertEquals("1 month", DateUtils.formatPeriod(ONE_MONTH));
		assertEquals("1 month 1 day 1 hour 1 minute 1 second",
				DateUtils.formatPeriod(ONE_MONTH + ONE_DAY + ONE_HOUR + 60 + 1));
		assertEquals("1 month 15 days 12 hours 30 minutes 30 seconds",
				DateUtils.formatPeriod(ONE_MONTH + (15 * ONE_DAY) + (12 * ONE_HOUR) + (30 * 60) + 30));
		assertEquals("6 months", DateUtils.formatPeriod(6 * ONE_MONTH));
		assertEquals("6 months 1 day 1 hour 1 minute 1 second",
				DateUtils.formatPeriod((6 * ONE_MONTH) + ONE_DAY + ONE_HOUR + 60 + 1));
		assertEquals("6 months 15 days 12 hours 30 minutes 30 seconds",
				DateUtils.formatPeriod((6 * ONE_MONTH) + (15 * ONE_DAY) + (12 * ONE_HOUR) + (30 * 60) + 30));
		assertEquals("1 year", DateUtils.formatPeriod(ONE_YEAR));
		assertEquals("1 year 1 month 1 day 1 hour 1 minute 1 second",
				DateUtils.formatPeriod(ONE_YEAR + ONE_MONTH + ONE_DAY + ONE_HOUR + 60 + 1));
		assertEquals("1 year 6 months 15 days 12 hours 30 minutes 30 seconds",
				DateUtils.formatPeriod(ONE_YEAR + (6 * ONE_MONTH) + (15 * ONE_DAY) + (12 * ONE_HOUR) + (30 * 60) + 30));
		assertEquals("50 years", DateUtils.formatPeriod((50 * ONE_YEAR)));
		assertEquals("50 years 1 month 1 day 1 hour 1 minute 1 second",
				DateUtils.formatPeriod((50 * ONE_YEAR) + ONE_MONTH + ONE_DAY + ONE_HOUR + 60 + 1));
		assertEquals("50 years 6 months 15 days 12 hours 30 minutes 30 seconds", DateUtils
				.formatPeriod((50 * ONE_YEAR) + (6 * ONE_MONTH) + (15 * ONE_DAY) + (12 * ONE_HOUR) + (30 * 60) + 30));
	}
}
