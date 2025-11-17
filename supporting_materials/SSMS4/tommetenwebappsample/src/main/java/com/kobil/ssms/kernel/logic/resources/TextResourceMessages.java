package com.kobil.ssms.kernel.logic.resources;

import java.util.Locale;

/**
 * 
 * This class allows to get an localized string using the key.
 * Resource keys for module-level messages should be contained in this class.
 *
 * @author Peter Sammer
 */
public class TextResourceMessages {

	protected TextResourceMessages() {
	}

	public static final String MESSAGE_LICENCE_CHECK_FAIL = "message.licence.check.error";

	/**
	 * @see SSMSMessages
	 */
	public static String getMessage(final String key, final Locale locale, final Object... params) {
		return SSMSMessages.getMessage(TextResourceMessages.class.getName(), key, locale, params);
	}
}
