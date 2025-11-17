package com.kobil.ssms.kernel.logic.logic.settings;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import com.kobil.ssms.NeedsToBeReviewed;

/**
 * @author Emanuel Galea
 */
@NeedsToBeReviewed
@Retention(RetentionPolicy.RUNTIME)
public @interface Kgui {
	
	public boolean password() default false;  // Field is a password field
	public boolean ignore() default false;	  // Do not Guify this field	
	public String [] choose () default {};	  //This is String should be converted into a Choose-Box 	
	public String help () default "";		  // This is the Help for the field in english.	
	public String style () default "";		  // Additional JSF styles for this field
	public String name () default "";		  // the displayed name of the field.

}
