package com.kobil.ssms.kernel.logic.logic.util;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.concurrent.TimeUnit;

/**
 * This utility class holds utility methods to manage tasks.
 *
 * @author Tommaso Nuccio [FlexSecure GmbH]
 * @author Markus Alberstadt / KOBIL
 *
 */
public class TaskUtil {
	
	/**
	 * This method calculates the initialDelay value from now.
	 * Supported TimeUnits are:
	 * <li> HOURS
	 * <br>
	 * Example: <br>
	 * A job shall run every night at 3 a.m. and when the method is called, it is 7 p.m with {@link TimeUnit}.Hours . 
	 * Then the returned value is 9. The job will run the first time in 9 hours from now, i.e. at 3 a.m. next morning.
	 * 
	 * @param recurringTime
	 * @param desiredTimeUnit
	 * @return calculated delay, else 0;
	 */
	public static int calculateInitialDelay(final Date recurringTime, final TimeUnit desiredTimeUnit) {
		Calendar now = Calendar.getInstance();
		Calendar recurringTimeCal = Calendar.getInstance();
		recurringTimeCal.setTime(recurringTime);

		int delay = 0;

		if (desiredTimeUnit == TimeUnit.HOURS) {
			int desiredHour = recurringTimeCal.get(Calendar.HOUR_OF_DAY);
			int todayHour = now.get(Calendar.HOUR_OF_DAY);

			if (desiredHour > todayHour) {
				delay = (todayHour - desiredHour);
			} else {
				delay = 24 - (todayHour - desiredHour);
			}
		} else {
			return 0;
		}

		return delay > 0 ? delay : (-1) * delay;
	}

	/**
	 * This method calculates the initialDelay of a task. <br>
	 * Supported TimeUnits are:
	 * <li> HOURS
	 * <li> MINUTES
	 * <br>
	 * Example: <br>
	 * A job shall run every night at 3 a.m. and when the method is called, it is 7 p.m with {@link TimeUnit} Hours.
	 * Then the returned value is 8. The job will run the first time in 8 hours from now, i.e. at 3 a.m. next morning.
	 *
	 * @param currentTime
	 * 			The current time.
	 * @param recurringTime
	 * 			Start time of the job.
	 * @param desiredTimeUnit
	 * 			The time unit.
	 *
	 * @return Calculated delay or 0 in case the time unit is not supported.
	 * Note: When start-minute is the current minute, the method returns 1440 minutes (one day).
	 * Note: When start-hour is the current hour, the method returns 24 hours (one day).
	 */
	public static int calculateInitialDelay(final Calendar currentTime, final Date recurringTime,
											final TimeUnit desiredTimeUnit) {
		Calendar recurringTimeCal = (Calendar) GregorianCalendar.getInstance().clone();
		recurringTimeCal.setTime(recurringTime);

		int desiredHour = recurringTimeCal.get(Calendar.HOUR_OF_DAY);
		int currentHour = currentTime.get(Calendar.HOUR_OF_DAY);
		int delay = 0;
		if (TimeUnit.HOURS == desiredTimeUnit) {
			if (desiredHour > currentHour) {
				delay = desiredHour - currentHour;
			} else {
				delay = 24 + (desiredHour - currentHour);
			}
		} else if (TimeUnit.MINUTES == desiredTimeUnit) {
			int desiredMinute = recurringTimeCal.get(Calendar.MINUTE);
			int currentMinute = currentTime.get(Calendar.MINUTE);
			int desiredTotalMinutes = (desiredHour * 60) + desiredMinute;
			int currentTotalMinutes = (currentHour * 60) + currentMinute;
			if (desiredTotalMinutes > currentTotalMinutes) {
				delay = desiredTotalMinutes - currentTotalMinutes;
			} else {
				delay = (24 * 60) + (desiredTotalMinutes - currentTotalMinutes);
			}
		} else {
			return 0;
		}
		return delay;
	}
}
