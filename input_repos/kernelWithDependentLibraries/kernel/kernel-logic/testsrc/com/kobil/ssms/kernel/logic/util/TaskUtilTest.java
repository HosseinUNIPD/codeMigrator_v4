package com.kobil.ssms.kernel.logic.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.concurrent.TimeUnit;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.util.TaskUtil;

/**
 * This class contains test cases for {@link TaskUtil}.
 *
 * @author Tommaso Nuccio [FlexSecure GmbH]
 * @author Markus Alberstadt / KOBIL
 *
 */
public class TaskUtilTest {

	@Test
	public void calculateInitialDelay_unitHours_startHourIsOnSameDay() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10); // ignored at time unit hour
		currentTime.set(Calendar.SECOND, 20); // ignored at time unit hour

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 20);
		cal.set(Calendar.MINUTE, 30); // ignored at time unit hour
		cal.set(Calendar.SECOND, 40); // ignored at time unit hour
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.HOURS);
		assertEquals("Wrong delay", 8, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitHours_startHourIsOnSameDay_FullHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10); // ignored at time unit hour
		currentTime.set(Calendar.SECOND, 20); // ignored at time unit hour

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 20);
		cal.set(Calendar.MINUTE, 00); // ignored at time unit hour
		cal.set(Calendar.SECOND, 00); // ignored at time unit hour
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.HOURS);
		assertEquals("Wrong delay", 8, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitHours_startHourNextDay() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10); // ignored at time unit hour
		currentTime.set(Calendar.SECOND, 20); // ignored at time unit hour

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 6);
		cal.set(Calendar.MINUTE, 30); // ignored at time unit hour
		cal.set(Calendar.SECOND, 40); // ignored at time unit hour
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.HOURS);
		assertEquals("Wrong delay", 18, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitHours_startHourNextDay_FullHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10); // ignored at time unit hour
		currentTime.set(Calendar.SECOND, 20); // ignored at time unit hour

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 6);
		cal.set(Calendar.MINUTE, 00); // ignored at time unit hour
		cal.set(Calendar.SECOND, 00); // ignored at time unit hour
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.HOURS);
		assertEquals("Wrong delay", 18, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitHours_startHourEqualCurrentHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10); // ignored at time unit hour
		currentTime.set(Calendar.SECOND, 20); // ignored at time unit hour

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 12);
		cal.set(Calendar.MINUTE, 30); // ignored at time unit hour
		cal.set(Calendar.SECOND, 40); // ignored at time unit hour
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.HOURS);
		assertEquals("Wrong delay", 24, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startWithinSameHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 12);
		cal.set(Calendar.MINUTE, 30);
		cal.set(Calendar.SECOND, 40); // ignored at time TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay.", 20, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startMinuteIsNextFullHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 13);
		cal.set(Calendar.MINUTE, 00);
		cal.set(Calendar.SECOND, 00); // ignored at time TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay", 50, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startIsOnSameDay() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 22);
		cal.set(Calendar.MINUTE, 30);
		cal.set(Calendar.SECOND, 40); // ignored at time TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay", 620, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startIsOnSameDay_FullHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 22);
		cal.set(Calendar.MINUTE, 00);
		cal.set(Calendar.SECOND, 00); // ignored at time TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay", 590, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startNextDay() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 30);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 6);
		cal.set(Calendar.MINUTE, 20);
		cal.set(Calendar.SECOND, 40); // ignored at TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay", 1070, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startNextDay_FullHour() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 30);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 6);
		cal.set(Calendar.MINUTE, 00);
		cal.set(Calendar.SECOND, 00); // ignored at TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay", 1050, initialDelay);
	}

	@Test
	public void calculateInitialDelay_unitMinutes_startMinuteEqualCurrentMinute() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 30);
		currentTime.set(Calendar.SECOND, 20); // ignored at TimeUnit.MINUTES

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 12);
		cal.set(Calendar.MINUTE, 30);
		cal.set(Calendar.SECOND, 40); // ignored at TimeUnit.MINUTES
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.MINUTES);
		assertEquals("Wrong delay", 1440, initialDelay);
	}

	@Test
	public void calculateInitialDelay_timeUnitNotSupported() {
		Calendar currentTime = (Calendar) GregorianCalendar.getInstance().clone();
		currentTime.set(Calendar.HOUR_OF_DAY, 12);
		currentTime.set(Calendar.MINUTE, 10);
		currentTime.set(Calendar.SECOND, 20);

		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 6);
		cal.set(Calendar.MINUTE, 30);
		cal.set(Calendar.SECOND, 40);
		Date jobStartTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(currentTime, jobStartTime, TimeUnit.DAYS);
		assertEquals("Wrong delay. Delay must be 0 (not supported).", 0, initialDelay);
	}

	@Test
	public void test_initial_delay_calculation() {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 2);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		Date recurringTime = cal.getTime();

		int initialDelay = TaskUtil.calculateInitialDelay(recurringTime, TimeUnit.HOURS);
		assertTrue(initialDelay > 0);

		Calendar now = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY) + 5);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		recurringTime = cal.getTime();

		initialDelay = TaskUtil.calculateInitialDelay(recurringTime, TimeUnit.HOURS);
		assertTrue(initialDelay == 5);

		cal.set(Calendar.DAY_OF_MONTH, 2);
		recurringTime = cal.getTime();
		initialDelay = TaskUtil.calculateInitialDelay(recurringTime, TimeUnit.DAYS);
		assertTrue(initialDelay == 0);
	}
}