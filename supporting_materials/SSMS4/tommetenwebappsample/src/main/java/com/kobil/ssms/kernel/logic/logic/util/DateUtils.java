package com.kobil.ssms.kernel.logic.logic.util;

import com.kobil.utils.ConversionUtils;

import java.text.DateFormat;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
public class DateUtils {

	private static int DEFAULT_TIMESTYLE = DateFormat.MEDIUM;
	private static int DEFAULT_DATESTYLE = DateFormat.MEDIUM;
	public static final DateTimeFormatter UTC_FORMATTER = DateTimeFormatter.ofPattern(ConversionUtils.DATE_FORMAT).withZone(ZoneOffset.UTC);

	private static class TimePeriod {
		int duration;
		String singular;
		String plural;

		public TimePeriod(int duration, String singular, String plural) {
			this.duration = duration;
			this.singular = singular;
			this.plural = plural;
		}
	}

	private static List<TimePeriod> timePeriods = Arrays
			.asList(new TimePeriod(60, "second", "seconds"),
					new TimePeriod(60, "minute", "minutes"),
					new TimePeriod(24, "hour", "hours"),
					new TimePeriod(31, "day", "days"),
					new TimePeriod(12, "month", "months"),
					new TimePeriod(1, "year", "years"));

	/**
	 * formats the given date with default: TimeZone (ServerTimeZone), default Locale (GERMAN), default dateStyle (DateFormat MEDIUM), default timeStyle (TimeFormat MEDIUM)
	 * @param date
	 * @return - null if no date is given, else the formatted string representation
	 */
	public static String formatDateTime(Date date) {
		return formatDateTime(date, null, null, null, null);
	}
	
	
	/**
	 * 
	 * @param date
	 * @param defTimeZone - default is server timezone, nullable
	 * @param locale - default is GERMAN, nullable
	 * @param dateStyle - a DateFormat style definition (it is currently not checked whether the value is a valid DateFormat), default is MEDIUM, nullable 
	 * @param timeStyle - a TimeFormat style definition (it is currently not checked whether the value is a valid TimeFormat), default is MEDIUM, nullable
	 * @return - null if no date is given, else the formatted string representation
	 */
	public static String formatDateTime(Date date, TimeZone defTimeZone, Locale locale, Integer dateStyle, Integer timeStyle) {
		if(date == null) {
			return null;
		}
		if (defTimeZone == null){
			defTimeZone = TimeZone.getDefault();
		}
		if (locale == null){
			locale = Locale.GERMAN;
		}
		if(dateStyle == null){
			dateStyle = DEFAULT_DATESTYLE;
		}
		if(timeStyle == null){
			timeStyle = DEFAULT_TIMESTYLE;
		}
		
		DateFormat df = DateFormat.getDateTimeInstance(dateStyle, timeStyle, locale);
		df.setTimeZone(defTimeZone);
		return df.format(date);
	}

	/**
	 * Format number of seconds to string period like "4 months 1 day 10 hours 1 minute, 11 seconds"
	 * The return value is approximated after the appearance of months because used numbers of days in month is 31 day.
	 *
	 * @param seconds - time duration in seconds
	 *
	 * @return - string representation of period in seconds
	 */
	public static String formatPeriod(int seconds) {
		return formatPeriod(seconds*1000L);
	}

	/**
	 * Format number of seconds to string period like "4 months 1 day 10 hours 1 minute, 11 seconds"
	 * The return value is approximated after the appearance of months because used numbers of days in month is 31 day.
	 *
	 * @param milliseconds - time duration in milliseconds
	 *
	 * @return - string representation of period in seconds
	 */
	public static String formatPeriod(long milliseconds) {
		StringBuilder result = new StringBuilder();
		long restTime = milliseconds/1000;
		if (restTime > 0) {
			for (TimePeriod timePeriod : timePeriods) {
				long mod = timePeriod.duration > 1 ? restTime % timePeriod.duration : restTime;
				if (mod > 0) {
					result.insert(0,
							mod + " " + (mod == 1 ? timePeriod.singular : timePeriod.plural) + (result.length() > 0 ?
									" " :
									""));
				}
				restTime /= timePeriod.duration;
				if (restTime == 0) {
					break;
				}
			}
		} else {
			result.append(0).append(" ").append(timePeriods.get(0).plural);
		}
		return result.toString();
	}
}
