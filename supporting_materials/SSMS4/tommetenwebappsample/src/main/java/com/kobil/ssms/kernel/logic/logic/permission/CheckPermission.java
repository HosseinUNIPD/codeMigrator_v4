package com.kobil.ssms.kernel.logic.logic.permission;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.enterprise.util.Nonbinding;
import jakarta.interceptor.InterceptorBinding;

@InterceptorBinding
@Target({METHOD, TYPE})
@Retention(RUNTIME)
public @interface CheckPermission {

	public enum MessagingStrategy {SILENT, FACES_MESSAGE, EXCEPTION};

	/** 
	 * 
	 * @return permission to be checked
	 */
	@Nonbinding
	public String value();
	
	/**
	 * If set to <code>true</code>, a faces message is created and sent to the context in cases a permission
	 * was not granted.
	 * 
	 * @return whether faces messages will be sent
	 */
	@Nonbinding
	public MessagingStrategy messageFaces() default MessagingStrategy.SILENT;
	
}

 