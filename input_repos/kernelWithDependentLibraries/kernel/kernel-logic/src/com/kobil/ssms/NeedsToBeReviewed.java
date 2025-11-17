package com.kobil.ssms;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ TYPE, METHOD, PARAMETER, FIELD })
@Retention(RetentionPolicy.SOURCE)
@Documented
/**
 * @author Simon Kulessa
 *
 */
public @interface NeedsToBeReviewed {
	
	String comment() default "";

}
