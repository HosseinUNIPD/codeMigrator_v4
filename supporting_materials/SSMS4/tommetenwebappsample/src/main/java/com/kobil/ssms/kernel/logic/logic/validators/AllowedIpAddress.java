package com.kobil.ssms.kernel.logic.logic.validators;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Constraints for AllowedIpAddressValidator.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
@Constraint(validatedBy = AllowedIpAddressValidator.class)
@Target({ ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface AllowedIpAddress {
	String message() default "Invalid Ip address found.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
