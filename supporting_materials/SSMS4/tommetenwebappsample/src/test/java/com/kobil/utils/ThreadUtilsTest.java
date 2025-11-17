package com.kobil.utils;

import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ThreadUtilsTest {

	@Test
    void sleep() {

		long duration = 1000;
		long start = System.currentTimeMillis();
		ThreadUtils.sleep(duration);

		long now = System.currentTimeMillis();
		Assertions.assertTrue(now >= (start + duration), "At least 1000ms must be elapsed");
		Assertions.assertTrue(now <= (start + duration + duration/10), "At most 1100ms must be elapsed");
	}
}
