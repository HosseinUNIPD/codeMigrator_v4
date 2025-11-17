package com.kobil.ssms.kernel.logic.dbresources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.security.InvalidParameterException;
import java.util.Locale;

import org.junit.Test;


public class LocaleUtilsTest {

	@Test
	public void testGetLanguageCodes2Names() {
		// get the German languages
		assertEquals("Got wrong language mapping table", "Deutsch", LocaleUtils.getLanguageCodes2Names("de").get("de"));

		// get the English languages
		assertEquals("Got wrong language mapping table", "German", LocaleUtils.getLanguageCodes2Names("en").get("de"));

		// now get something from cache (to get more code coverage)
		assertEquals("Got wrong language mapping table", "German", LocaleUtils.getLanguageCodes2Names("en").get("de"));
	}

	@Test
	public void testGetLanguageNames2Codes() {
		// get the German languages
		assertEquals("Got wrong language mapping table", "de", LocaleUtils.getLanguageNames2Codes("de").get("Deutsch"));

		// get the English languages
		assertEquals("Got wrong language mapping table", "de", LocaleUtils.getLanguageNames2Codes("en").get("German"));

		// now get something from cache (to get more code coverage)
		assertEquals("Got wrong language mapping table", "de", LocaleUtils.getLanguageNames2Codes("en").get("German"));
	}

	@Test
	public void validate_local_success() {
		String language = "ja";

		Locale validateIso2CharLanguage = LocaleUtils.validateIso2CharLanguage(language);

		assertNotNull(validateIso2CharLanguage);
	}

	@Test
	public void validate_local_non_existent_language_code_success() {
		String language = "jp";

		try {
			LocaleUtils.validateIso2CharLanguage(language);
			fail("The language[" + language + "] should be not converted...");

		} catch (final InvalidParameterException ipe) {
			assertTrue(true);
		}
	}
}
