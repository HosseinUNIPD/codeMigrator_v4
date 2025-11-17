package com.kobil.utils;

import static org.junit.Assert.assertTrue;

import java.text.ParseException;

import org.junit.Test;

public class ThreadUtilsTest {

	@Test
	public void sleep() throws ParseException {

		long duration = 1000;
		long start = System.currentTimeMillis();
		ThreadUtils.sleep(duration);

		long now = System.currentTimeMillis();
		assertTrue("At least 1000ms must be elapsed", now >= (start + duration));
		assertTrue("At most 1100ms must be elapsed", now <= (start + duration + duration/10));
	}
}
