package com.kobil.ssms.kernel.logic.validators;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

/**
 * This class contains test cases for AdditionalSystemPropertiesValidator.
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class AdditionalSystemPropertiesValidatorTest {

	private AdditionalSystemPropertiesValidator additionalSystemPropertiesValidator = new AdditionalSystemPropertiesValidator();

	@Test
	public void validateSystemProperties_additionalSystemPropertiesIsNull() {
		try {
			additionalSystemPropertiesValidator.validateSystemProperties(null);
			fail("Assertion expected");
		} catch (AssertionError e) {
			assertEquals(AdditionalSystemPropertiesValidator.ADDITIONAL_SYSTEM_PROPERTIES_MUST_NOT_BE_NULL,
					e.getMessage());
		}
	}

	@Test
	public void validateSystemProperties_additionalSystemPropertiesIsEmpty() {
		try {
			additionalSystemPropertiesValidator.validateSystemProperties("");
			fail("Assertion expected");
		} catch (AssertionError e) {
			assertEquals(AdditionalSystemPropertiesValidator.ADDITIONAL_SYSTEM_PROPERTIES_MUST_NOT_BE_EMPTY,
					e.getMessage());
		}
	}

	@Test
	public void validateSystemProperties_additionalSystemPropertiesContainsOnlyBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties(" "));
	}

	@Test
	public void validateSystemProperties_singlePropertyPrefixIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("key=value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyPrefixIsWrong() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-dkey=value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyEqualSignIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkeyvalue"));
	}

	@Test
	public void validateSystemProperties_singlePropertyKeyIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-D=value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyKeyContainsOnlyBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-D =value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyKeyContainsBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dk ey=value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyKeyStartWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-D key=value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyKeyEndWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey =value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyKeyForbidden() {
		assertFalse(additionalSystemPropertiesValidator
				.validateSystemProperties("-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\\""));
	}

	@Test
	public void validateSystemProperties_singlePropertyValueIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey="));
	}

	@Test
	public void validateSystemProperties_singlePropertyValueContainsOnlyBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey= "));
	}

	@Test
	public void validateSystemProperties_singlePropertyValueStartWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey= value"));
	}

	@Test
	public void validateSystemProperties_singlePropertyValueEndWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value "));
	}

	@Test
	public void validateSystemProperties_singlePropertyValueContainsBlankWithoutStartingQuotationMark() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value value\""));
	}

	@Test
	public void validateSystemProperties_singlePropertyValueContainsBlankWithoutEndingQuotationMark() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=\"value value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesPrefixIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,key2=value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesPrefixIsWrong() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-dkey2=value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesEqualSignIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-D=value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyContainsOnlyBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-D =value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyContainsBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dk ey2=value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyStartWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-D key2=value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyEndWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2 =value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyDuplicated() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey=value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesKeyForbidden() {
		assertFalse(additionalSystemPropertiesValidator
				.validateSystemProperties("-Dkey=value,-DSSMS_INSTALL=\"C:\\KOBIL Systems\\SSMS\\\""));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesValueIsMissing() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2="));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesValueContainsOnlyBlanks() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2= "));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesValueStartWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2= value"));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesValueEndWithBlank() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2=value "));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesValueContainsBlankWithoutStartingQuotationMark() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dkey2=value value\""));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesValueContainsBlankWithoutEndingQuotationMark() {
		assertFalse(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,-Dke2y=\"value value"));
	}

	@Test
	public void validateSystemProperties_singlePropertySuccess() {
		assertTrue(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value"));
		assertTrue(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=\"val ue\""));
		assertTrue(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=value,"));
		assertTrue(additionalSystemPropertiesValidator.validateSystemProperties("-Dkey=\"val ue\","));
	}

	@Test
	public void validateSystemProperties_multiplePropertiesSuccess() {
		assertTrue(additionalSystemPropertiesValidator
				.validateSystemProperties("-Dkey1=value1,-Dkey2=value2,-Dkey3=value3"));
		assertTrue(additionalSystemPropertiesValidator
				.validateSystemProperties("-Dkey1=\"val ue1\",-Dkey2=\"val ue2\",-Dkey3=\"val ue3\""));
		assertTrue(additionalSystemPropertiesValidator
				.validateSystemProperties("-Dkey1=value1,-Dkey2=value2,-Dkey3=value3,"));
		assertTrue(additionalSystemPropertiesValidator
				.validateSystemProperties("-Dkey1=\"val ue1\",-Dkey2=\"val ue2\",-Dkey3=\"val ue3\","));
	}
}