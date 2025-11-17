package com.kobil.ssms.kernel.logic.logic.validators;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.StringTokenizer;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import com.kobil.ssms.kernel.logic.logic.settings.config.LaxFileProvider;

/**
 * This validator checks for proper system properties. Valid system property format is: -D[key]=[value] <br>
 * It is possible to validate a single system property or a list of system properties, separated by a comma. <br>
 * 
 * ATTENTION: If the input is null or empty the validation is also successful.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class AdditionalSystemPropertiesValidator implements ConstraintValidator<AdditionalSystemProperties, String> {

	static final String ADDITIONAL_SYSTEM_PROPERTIES_MUST_NOT_BE_NULL = "additionalSystemProperties must not be null";
	static final String ADDITIONAL_SYSTEM_PROPERTIES_MUST_NOT_BE_EMPTY = "additionalSystemProperties must not be empty";
	private static final String COMMA_DELIMITER = ",";
	private static final String BLANK = " ";
	private static final String SYSTEM_PROPERTY_PREFIX = "-D";
	private static final String EQUAL_SIGN = "=";
	private static final String QUOTATION_MARK = "\"";

	@Override
	public void initialize(AdditionalSystemProperties additionalSystemProperties) {
	}

	@Override
	public boolean isValid(String additionalSystemProperties, ConstraintValidatorContext ctx) {

		if (additionalSystemProperties != null && additionalSystemProperties.isEmpty() == false) {
			return validateSystemProperties(additionalSystemProperties);
		}

		return true;
	}

	boolean validateSystemProperties(final String additionalSystemProperties) {
		assert additionalSystemProperties != null : ADDITIONAL_SYSTEM_PROPERTIES_MUST_NOT_BE_NULL;
		assert additionalSystemProperties.isEmpty() == false : ADDITIONAL_SYSTEM_PROPERTIES_MUST_NOT_BE_EMPTY;

		StringTokenizer tokenizer = new StringTokenizer(additionalSystemProperties, COMMA_DELIMITER);
		Set<String> propperKeys = new HashSet<>();
		Set<String> forbiddenSystemKeys = new HashSet<>();
		Collections.addAll(forbiddenSystemKeys, LaxFileProvider.fixSystemProperties);
		while (tokenizer.hasMoreTokens()) {
			try {
				String systemProperty = tokenizer.nextToken();
				if (systemProperty.startsWith(SYSTEM_PROPERTY_PREFIX) == false) {
					return false;
				}

				int equalSignPos = systemProperty.indexOf(EQUAL_SIGN);
				if (equalSignPos == -1) {
					return false;
				}

				String key = systemProperty.substring(2, equalSignPos);
				if (validateKey(key, propperKeys, forbiddenSystemKeys) == false) {
					return false;
				}

				String value = systemProperty.substring(equalSignPos + 1);
				if (validateValue(value) == false) {
					return false;
				}
			} catch (RuntimeException e) {
				return false;
			}
		}

		return true;
	}

	private static boolean validateKey(final String key, Set<String> propperKeys,
			final Set<String> forbiddenSystemKeys) {

		if (key == null || key.isEmpty()) {
			return false;
		}

		if (key.contains(BLANK)) {
			return false;
		}

		if (propperKeys.contains(key)) {
			return false;
		}

		if (forbiddenSystemKeys.contains(SYSTEM_PROPERTY_PREFIX + key)) {
			return false;
		}

		propperKeys.add(key);

		return true;
	}

	private static boolean validateValue(final String value) {
		if (value == null || value.isEmpty()) {
			return false;
		}

		if (value.startsWith(BLANK) || value.endsWith(BLANK)) {
			return false;
		}

		if (value.contains(BLANK)) {
			if (value.startsWith(QUOTATION_MARK) == false) {
				return false;
			}

			if (value.endsWith(QUOTATION_MARK) == false) {
				return false;
			}
		}

		return true;
	}
}