package com.kobil.ssms.kernel.logic.logic.jmx;

import java.lang.annotation.*;
import static java.lang.annotation.ElementType.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ PARAMETER })
public @interface NameJmx {
	String value();
}
