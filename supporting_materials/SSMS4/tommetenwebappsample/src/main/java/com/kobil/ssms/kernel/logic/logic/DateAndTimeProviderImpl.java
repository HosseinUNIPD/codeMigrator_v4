package com.kobil.ssms.kernel.logic.logic;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class DateAndTimeProviderImpl implements DateAndTimeProvider {

	public ZonedDateTime currentLocalDateTime() {
		return LocalDateTime.now().atZone(ZoneId.systemDefault());
	}
	
}
