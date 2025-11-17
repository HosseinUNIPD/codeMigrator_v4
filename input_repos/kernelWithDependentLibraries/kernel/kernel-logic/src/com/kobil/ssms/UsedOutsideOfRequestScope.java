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
 * This should mark code places, where we do not have a request scope and need to use an unmanaged entity manager
 * if we want to write or read something form the database.
 *
 * @author Simon Kulessa / FlexSecure GmbH
 *
 */
public @interface UsedOutsideOfRequestScope {

}
