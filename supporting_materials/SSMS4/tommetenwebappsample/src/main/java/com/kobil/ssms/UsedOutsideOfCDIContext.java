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
 * this should mark code places, where we don't have a CDI context right now and need to implement workarounds (like an unmanaged entity manager)

 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public @interface UsedOutsideOfCDIContext {

}
