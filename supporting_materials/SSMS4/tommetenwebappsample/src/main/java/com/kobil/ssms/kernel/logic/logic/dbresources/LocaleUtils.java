package com.kobil.ssms.kernel.logic.logic.dbresources;

import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Locale Utilities. Used for getting mapping tables to convert ISO codes to language names in a specific language and vice versa.
 * The mapping tables are cached. 
 * 
 * @author Roman Trenda
 *
 */
// FIXME: a class with only static utility functions should not be injected
@ApplicationScoped
public class LocaleUtils {

	// Hashtable<LANGUAGECODE, Hashtable<LANGUAGECODES, LANGUAGENAMES_FOR_LANGUAGECODE>>
	static Hashtable<String, Hashtable<String, String>> languageCodes2Names;
	// Hashtable<LANGUAGECODE, Hashtable<LANGUAGENAMES_FOR_LANGUAGECODE, LANGUAGECODES>>
	static Hashtable<String, Hashtable<String, String>> languageNames2Codes;

	static String[] languageCodes;

	private static Set<String> isoCountries = new HashSet<String>(Arrays.asList(Locale.getISOCountries()));
	
	private static Pattern pattern;
	private static Matcher matcher;
 
	public static final String EMAIL_PATTERN = 
		"^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
		+ "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
 
	
	
	/**
	 * Gets a mapping table to convert ISO codes to a language name. 
	 * 
	 * @param language		The language in which the language names are needed.
	 * 
	 * @return	A mapping table which contains the ISO codes and language names in the specific language.
	 */
	public static Hashtable<String, String> getLanguageCodes2Names(final String language) {
		return getLanguageMapping(language, true);
	}

	/**
	 * Gets a mapping table to convert language names to ISO codes. 
	 * 
	 * @param language		The language in which the language names are needed.
	 * 
	 * @return	A mapping table which contains the language names in the specific language and the ISO codes.
	 */
	public static Hashtable<String, String> getLanguageNames2Codes(final String language) {
		return getLanguageMapping(language, false);
	}

	/**
	 * Gets a mapping table for converting ISO codes to language names or vice versa. If a matching mapping table does not exist,
	 * it is created and cached.
	 * 
	 * @param language		The language in which the language names are needed.
	 * @param c2n			If true, a mapping table from ISO codes to language names is returned, if false vice versa.
	 * 
	 * @return	A mapping table which contains the ISO codes and language names in the specific language.
	 */
	private static Hashtable<String, String> getLanguageMapping(final String language, final boolean c2n) {
		if (languageNames2Codes == null || languageCodes2Names == null) {
			languageNames2Codes = new Hashtable<String, Hashtable<String, String>>();
			languageCodes2Names = new Hashtable<String, Hashtable<String, String>>();
		} else {
			// try to get language mapping from cache
			Hashtable<String, String> result = null;

			if (c2n) {
				result = languageCodes2Names.get(language);
			} else {
				result = languageNames2Codes.get(language);
			}

			if (result != null) {
				return result;
			}
		}

		// getting language mapping from cache failed, create the mapping
		if (languageCodes == null) {
			languageCodes = Locale.getISOLanguages();
		}

		Locale localeWanted = new Locale(language);

		Hashtable<String, String> codes2names = new Hashtable<String, String>(languageCodes.length);
		Hashtable<String, String> names2codes = new Hashtable<String, String>(languageCodes.length);

		for (int i = 0; i < languageCodes.length; i++) {
			Locale locale = new Locale(languageCodes[i]);
			codes2names.put(languageCodes[i], locale.getDisplayLanguage(localeWanted));
			names2codes.put(locale.getDisplayLanguage(localeWanted), languageCodes[i]);
		}

		languageCodes2Names.put(language, codes2names);
		languageNames2Codes.put(language, names2codes);

		if (c2n == true) {
			return codes2names;
		} else {
			return names2codes;
		}
	}

	/**
	 * Converts a 2 chars language into a locale, if the languageCode does exist in the ISO table.
	 * 
	 * @param languageCode
	 */
	public static Locale validateIso2CharLanguage(String languageCode) throws InvalidParameterException {

		if ((languageCode != null && languageCode.length() != 2)) {
			throw new InvalidParameterException();
		}

		if (languageCode != null) {
			Locale locale = new Locale(languageCode.trim());
			if (locale != null) {
				try {
					if (locale.getISO3Language() != null && locale.getISO3Language().length() == 3) {
						return locale;
					}
				} catch (MissingResourceException mre) {
					throw new InvalidParameterException();
				}
			}
			throw new InvalidParameterException();
		}

		return null;
	}

	/**
	 * Checks whether the given country code is part of the 2-letter country codes defined in ISO 3166.
	 * Note: Other codes, such as 3-letter numeric UN M.49 area codes are not accepted.
	 *
	 * @param country		2-letter country code
	 *
	 * @return	TRUE		if the country code is contained 
	 *          FALSE		otherwise
	 * 
	 * Returns a list of all 2-letter country codes defined in ISO 3166. Can be used to create Locales. 
	 */
	public static boolean isValidCountryCode(String country) {
		return isoCountries.contains(country);
	}
	
	/** Checks whether the given email contains correct pattern or not.
	 * 
	 * @param email
	 * 
	 * @return TRUE   if the email is valid
	 *         FALSE  otherwise 
	 */
	
	public static boolean validateEmail(final String email) {
		pattern = Pattern.compile(EMAIL_PATTERN);
		matcher = pattern.matcher(email);
		return matcher.matches();
	}
}
