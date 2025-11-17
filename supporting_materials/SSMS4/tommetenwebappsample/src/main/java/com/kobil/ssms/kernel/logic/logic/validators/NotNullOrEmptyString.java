package com.kobil.ssms.kernel.logic.logic.validators;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Constraints for {@link NotNullOrEmptyStringValidator}.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
@Constraint(validatedBy = NotNullOrEmptyStringValidator.class)
@Target({ ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface NotNullOrEmptyString {

	String message() default "Invalid String. String must not be null or empty.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
