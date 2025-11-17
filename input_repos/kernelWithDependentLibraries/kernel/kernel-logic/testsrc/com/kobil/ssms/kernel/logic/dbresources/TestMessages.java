package com.kobil.ssms.kernel.logic.dbresources;

import java.util.Locale;

import com.kobil.ssms.kernel.resources.SSMSMessages;

public class TestMessages {

	protected TestMessages() {
	}

	public static String getMessage(final String key, final Locale locale, final Object... params) {
		return SSMSMessages.getMessage(TestMessages.class.getName(), key, locale, params);
	}
}
