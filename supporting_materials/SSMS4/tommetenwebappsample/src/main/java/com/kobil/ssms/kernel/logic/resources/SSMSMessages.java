package com.kobil.ssms.kernel.logic.resources;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * 
 * This class allows to get an localized string using the key
 * 
 * @author Lucas Satabin
 * 
 */
public class SSMSMessages {

	private static Logger logger = LogManager.getLogger(SSMSMessages.class);

	public static final String MESSAGE_NO_PERMISSION = "message.no.permission";
	public static final String MESSAGE_LICENCE_CHECK_FAILED = "message.licence.check.error";
	public static final String MESSAGE_APPLICATION_TEXT_ERROR = "application.text.error";

	
	/**
     * Returns a localised string for the given locale, or the default string if
     * no localisation found.
     *
     * @param key			the key
     * @param locale		the locale
     * @param params		arguments (optional)
     * @param bundle		ResourceBundle
     *
     * @return				the localised string
     */
    private static String _getMessage(
    		final String key, final Locale locale, final ResourceBundle bundle, final String messageClass, final Object... params) {

    	String result;

        try {
            result = bundle.getString(key);
        } catch (MissingResourceException e) {

        	// only print these warnings if the debug mode is enabled
        	if (logger.isDebugEnabled()) {
        		logger.warn("Resource Key not found - key <" + key + ">, messageClass: " + messageClass);
        	}

        	result = key;
        }

        if (params != null && params.length != 0) { 	
            MessageFormat format = new MessageFormat(result, locale);
            result = format.format(params, new StringBuffer(), null).toString();
        }

        return result;
    }

    public static String getMessage(final String key, final Locale locale, final Object... params) {
        return getMessage(SSMSMessages.class.getName(), key, locale, params);
    }

    public static String getMessage(final String messageClass, final String key, final Locale locale, final Object... params) {
        ResourceBundle bundle = ResourceBundle.getBundle(messageClass, locale);
        return _getMessage(key, locale, bundle, messageClass, params);
    } 
}
