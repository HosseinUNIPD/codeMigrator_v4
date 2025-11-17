package com.kobil.ssms.kernel.presentation.rest;

import java.util.ArrayList;
import java.util.List;

/**
 * Has to be used to register REST services of various modules.
 * 
 * @author Roman Trenda
 */
public class RestServiceRegistrationHandler {
	private static List<Class<?>> classesToRegister = new ArrayList<Class<?>>();
	
	public static List<Class<?>> getClassesToRegister() {
		return classesToRegister;
	}

	public static void registerClass(Class<?> clazz) {
		RestServicesResourceConfig restServicesRegister = RestServicesResourceConfig.getRestServicesRegister();
		
		if (restServicesRegister == null) {		
			classesToRegister.add(clazz);
			
			return;
		}
		
		restServicesRegister.registerClass(clazz);
	}
}
