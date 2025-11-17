package com.kobil.ssms.kernel.logic.jgroups.tracing;

import javax.enterprise.util.Nonbinding;
import javax.interceptor.InterceptorBinding;
import java.lang.annotation.Documented;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Retention(RUNTIME)
@Target({METHOD, TYPE})
@Inherited
@Documented
@InterceptorBinding
public @interface JGroupTrace {

    // denotes the span name
    // consider renaming this default attribute if you add more
    @Nonbinding String value() default "";
}
