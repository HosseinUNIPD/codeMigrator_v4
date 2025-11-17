/*
 *  Licensed to the Apache Software Foundation (ASF) under one
 *  or more contributor license agreements.  See the NOTICE file
 *  distributed with this work for additional information
 *  regarding copyright ownership.  The ASF licenses this file
 *  to you under the Apache License, Version 2.0 (the
 *  "License"); you may not use this file except in compliance
 *  with the License.  You may obtain a copy of the License at
 * 
 *  http://www.apache.org/licenses/LICENSE-2.0
 * 
 *  Unless required by applicable law or agreed to in writing,
 *  software distributed under the License is distributed on an
 *  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 *  KIND, either express or implied.  See the License for the
 *  specific language governing permissions and limitations
 *  under the License.
 */
package de.flexsecure.myfaces.trinidad.taglib.resources;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Access to the localization resources
 * 
 * @author Simon Kulessa
 */
public class TaglibMessages {

    private TaglibMessages() {
    }

    /**
     * Returns a localized string for the given locale, or the default string if
     * no localization found.
     *
     * @param key			the key
     * @param locale		the locale
     * @param params		arguments (optional)
     * @param bundle		ResourceBundle
     *
     * @return				the localized string
     */
    private static String getMessage(
    		final String key, final Locale locale, final Object[] params, final ResourceBundle bundle) {

    	String result;

        try {
            result = bundle.getString(key);
        } catch (MissingResourceException e) {
            result = "???" + key + "???";
        }

        if (params != null) {
            MessageFormat format = new MessageFormat(result, locale);
            result = format.format(params, new StringBuffer(), null).toString();
        }

        return result;
    }

    /**
     * Returns a localised string for the given locale, or the default string if
     * no localisation found.
     * 
     * @param key			the key
     * @param locale		the locale
     * @param params		arguments (optional)
     * @return 				the localised string
     */
    public static String getMessage(
    		final String key, final Locale locale, final Object[] params) {

        ResourceBundle bundle = ResourceBundle.getBundle(TaglibMessages.class.getName(), locale);
        return getMessage(key, locale, params, bundle);
    }

    /** Returns a localised string for the given locale, or the default string if
      * no localisation found.
      *
      * @param messageClass	message class
      * @param key			the key
      * @param locale		the locale
      * @param params		arguments (optional)
      *
      * @return 			the localised string
      */
    public static String getMessage(
    		 final String messageClass, final String key, final Locale locale, final Object[] params) {

        ResourceBundle bundle = ResourceBundle.getBundle(messageClass, locale);
        return getMessage(key, locale, params, bundle);
    }
}
