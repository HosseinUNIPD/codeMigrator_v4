package com.kobil.ssms.kernel.logic.validators;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

/**
 * Constraints for DnsNameValidator.
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
@Constraint(validatedBy = DnsNameValidator.class)
@Target({ ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface DnsName {
	
	String message() default "Invalid DNS name.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
