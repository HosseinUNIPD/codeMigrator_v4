package com.kobil.ssms.test;

import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

import com.kobil.ssms.MoveTo;

public class LogJunitTestRule extends TestWatcher {

	static final Logger logger = LogManager.getLogger(LogJunitTestRule.class);

	long startingTime;

	@Override
	protected void starting(Description description) {
		logger.info(() -> String.format("STARTED TEST '%s'", description.getDisplayName()));
		startingTime = System.nanoTime();
	}

	@Override
	protected void finished(Description description) {

		logger.info(() -> String.format("STOPPED TEST '%s' took '%s'", description.getDisplayName(),
				formatDuration(Duration.ofNanos(System.nanoTime() - startingTime))));
	}

	public static String formatDuration(Duration duration) {
		int absNanos = Math.abs(duration.getNano());
		int seconds = (int)Math.abs(duration.getSeconds());
		long millis = ((absNanos % (1000l * 1000 * 1000))/ (1000*1000));
		long nanos = (absNanos % (1000l * 1000));
 
		return String.format("%d.%03d.%06d Seconds", seconds, millis, nanos);	}
}
